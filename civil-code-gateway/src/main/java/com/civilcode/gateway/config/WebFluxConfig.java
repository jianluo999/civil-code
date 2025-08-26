package com.civilcode.gateway.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.config.WebFluxConfigurer;

/**
 * WebFlux配置类
 */
@Configuration
public class WebFluxConfig implements WebFluxConfigurer {
    // Spring Gateway会自动配置所需的Bean，这里只需要空的配置类即可
}
