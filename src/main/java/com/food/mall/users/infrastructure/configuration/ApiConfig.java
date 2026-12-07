package com.food.mall.users.infrastructure.configuration;

import com.food.mall.users.domain.api.IAuthServicePort;
import com.food.mall.users.domain.api.IRoleServicePort;
import com.food.mall.users.domain.api.IUserServicePort;
import com.food.mall.users.domain.commonutil.DateUtil;
import com.food.mall.users.domain.spi.persistence.IRolePersistencePort;
import com.food.mall.users.domain.spi.persistence.IUserPersistencePort;
import com.food.mall.users.domain.spi.security.IPasswordEncoderPort;
import com.food.mall.users.domain.spi.security.ITokenProviderPort;
import com.food.mall.users.domain.usecase.AuthUseCase;
import com.food.mall.users.domain.usecase.RoleUseCase;
import com.food.mall.users.domain.usecase.UserUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

@Configuration
public class ApiConfig {

    private static final ZoneId ZONE_ID = ZoneId.of("America/Bogota");

    @Bean
    public Clock clock() {
        return Clock.system(ZONE_ID);
    }

    @Bean
    public DateUtil dateUtil(Clock clock) {
        return new DateUtil(clock);
    }

    @Bean
    public IRoleServicePort roleUseCase(IRolePersistencePort rolePersistencePort) {
        return new RoleUseCase(rolePersistencePort);
    }

    @Bean
    public IUserServicePort userServicePort(DateUtil dateUtil,
                                            IUserPersistencePort userPersistencePort,
                                            IRoleServicePort roleServicePort,
                                            IPasswordEncoderPort passwordEncoderPort) {
        return new UserUseCase(dateUtil, userPersistencePort, roleServicePort, passwordEncoderPort);
    }

    @Bean
    public IAuthServicePort authServicePort(IUserPersistencePort userPersistencePort,
                                            IPasswordEncoderPort passwordEncoderPort,
                                            ITokenProviderPort tokenProviderPort) {
        return new AuthUseCase(userPersistencePort, passwordEncoderPort, tokenProviderPort);
    }
}
