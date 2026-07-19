package com.cognizant.cms.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import springfox.documentation.builders.ApiInfoBuilder;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.service.ApiInfo;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

/**
 * @Configuration -> marks this class as a source of Spring bean definitions.
 * @EnableSwagger2 -> activates Springfox's Swagger 2 support; it scans the app
 *                    and auto-generates the OpenAPI/Swagger 2.0 spec + UI.
 *
 * After the app starts, the interactive docs are available at:
 *   http://localhost:8080/swagger-ui.html
 */
@Configuration
@EnableSwagger2
public class SwaggerConfig {

    @Value("${app.name}")
    private String appName;

    @Value("${app.version}")
    private String appVersion;

    /**
     * A Docket is Springfox's main builder object describing WHICH endpoints
     * to document and what metadata (title/description/version) to show.
     */
    @Bean
    public Docket api() {
        return new Docket(DocumentationType.SWAGGER_2)
                .apiInfo(apiInfo())
                .select()
                // Only document endpoints inside our controller package
                .apis(RequestHandlerSelectors.basePackage("com.cognizant.cms.controller"))
                .paths(PathSelectors.any())
                .build();
    }

    private ApiInfo apiInfo() {
        return new ApiInfoBuilder()
                .title(appName)
                .description("REST APIs for managing Colleges, Departments and Faculties")
                .version(appVersion)
                .contact(new springfox.documentation.service.Contact("Sanjay", "", ""))
                .build();
    }
}
