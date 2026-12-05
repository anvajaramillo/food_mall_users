package com.food.mall.users.infrastructure.out.jpa.adapter;

import com.food.mall.users.domain.model.Role;
import com.food.mall.users.domain.model.RoleModel;
import com.food.mall.users.domain.model.builder.RoleModelTestBuilder;
import com.food.mall.users.domain.spi.persistence.IRolePersistencePort;
import com.food.mall.users.infrastructure.out.jpa.entity.builder.RoleEntityTestBuilder;
import com.food.mall.users.infrastructure.out.jpa.entity.RoleEntity;
import com.food.mall.users.infrastructure.out.jpa.exception.RoleNotFoundException;
import com.food.mall.users.infrastructure.out.jpa.mapper.IRoleEntityMapper;
import com.food.mall.users.infrastructure.out.jpa.repository.IRoleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringJUnitConfig(RoleJpaAdapterCacheTest.CacheTestConfig.class)
class RoleJpaAdapterCacheTest {

    private static final String ROLES_CACHE = "rolesById";
    private static final Long OWNER_ID = Role.OWNER.getKey();
    private static final Long CLIENT_ID = Role.CLIENT.getKey();

    @Configuration
    @EnableCaching
    @Import(RoleJpaAdapter.class)
    static class CacheTestConfig {
        @Bean
        CacheManager cacheManager() {
            return new ConcurrentMapCacheManager(ROLES_CACHE);
        }
    }

    @MockitoBean
    private IRoleRepository roleRepository;
    @MockitoBean
    private IRoleEntityMapper roleMapper;
    @Autowired
    private IRolePersistencePort roleJpaAdapter;
    @Autowired
    private CacheManager cacheManager;

    @BeforeEach
    void clearCache() {
        rolesCache().clear();
    }

    @Test
    void getRoleByIdShouldQueryRepositoryOnlyOnceWhenCalledTwiceWithSameId() {
        RoleModel owner = givenRoleInDatabase(OWNER_ID,
                RoleEntityTestBuilder.anOwner().build(),
                RoleModelTestBuilder.anOwner().build());

        RoleModel firstCall = roleJpaAdapter.getRoleById(OWNER_ID);
        RoleModel secondCall = roleJpaAdapter.getRoleById(OWNER_ID);

        assertThat(firstCall).isSameAs(owner);
        assertThat(secondCall).isSameAs(firstCall);
        verify(roleRepository, times(1)).findById(OWNER_ID);
        verify(roleMapper, times(1)).toModel(org.mockito.ArgumentMatchers.any(RoleEntity.class));
    }

    @Test
    void getRoleByIdShouldStoreResultInCacheUnderTheId() {
        RoleModel owner = givenRoleInDatabase(OWNER_ID,
                RoleEntityTestBuilder.anOwner().build(),
                RoleModelTestBuilder.anOwner().build());

        assertThat(rolesCache().get(OWNER_ID)).isNull();

        roleJpaAdapter.getRoleById(OWNER_ID);

        Cache.ValueWrapper cached = rolesCache().get(OWNER_ID);
        assertThat(cached).isNotNull();
        assertThat(cached.get()).isSameAs(owner);
    }

    @Test
    void getRoleByIdShouldCacheEachIdSeparately() {
        RoleModel owner = givenRoleInDatabase(OWNER_ID,
                RoleEntityTestBuilder.anOwner().build(),
                RoleModelTestBuilder.anOwner().build());
        RoleModel client = givenRoleInDatabase(CLIENT_ID,
                RoleEntityTestBuilder.aClient().build(),
                RoleModelTestBuilder.aClient().build());

        assertThat(roleJpaAdapter.getRoleById(OWNER_ID)).isSameAs(owner);
        assertThat(roleJpaAdapter.getRoleById(CLIENT_ID)).isSameAs(client);
        assertThat(roleJpaAdapter.getRoleById(OWNER_ID)).isSameAs(owner);
        assertThat(roleJpaAdapter.getRoleById(CLIENT_ID)).isSameAs(client);

        verify(roleRepository, times(1)).findById(OWNER_ID);
        verify(roleRepository, times(1)).findById(CLIENT_ID);
    }

    @Test
    void getRoleByIdShouldReturnFromCacheWithoutQueryingRepository() {
        RoleModel cachedOwner = RoleModelTestBuilder.anOwner().build();
        rolesCache().put(OWNER_ID, cachedOwner);

        RoleModel result = roleJpaAdapter.getRoleById(OWNER_ID);

        assertThat(result).isSameAs(cachedOwner);
        verify(roleRepository, never()).findById(OWNER_ID);
    }

    @Test
    void getRoleByIdShouldNotCacheWhenRoleIsNotFound() {
        when(roleRepository.findById(OWNER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> roleJpaAdapter.getRoleById(OWNER_ID))
                .isInstanceOf(RoleNotFoundException.class);
        assertThatThrownBy(() -> roleJpaAdapter.getRoleById(OWNER_ID))
                .isInstanceOf(RoleNotFoundException.class);

        assertThat(rolesCache().get(OWNER_ID)).isNull();
        verify(roleRepository, times(2)).findById(OWNER_ID);
    }

    @Test
    void getRoleByIdShouldQueryRepositoryAgainAfterCacheIsCleared() {
        givenRoleInDatabase(OWNER_ID,
                RoleEntityTestBuilder.anOwner().build(),
                RoleModelTestBuilder.anOwner().build());

        roleJpaAdapter.getRoleById(OWNER_ID);
        rolesCache().clear();
        roleJpaAdapter.getRoleById(OWNER_ID);

        verify(roleRepository, times(2)).findById(OWNER_ID);
    }

    private RoleModel givenRoleInDatabase(Long id, RoleEntity entity, RoleModel model) {
        when(roleRepository.findById(id)).thenReturn(Optional.of(entity));
        when(roleMapper.toModel(entity)).thenReturn(model);
        return model;
    }

    private Cache rolesCache() {
        Cache cache = cacheManager.getCache(ROLES_CACHE);
        assertThat(cache).isNotNull();
        return cache;
    }
}
