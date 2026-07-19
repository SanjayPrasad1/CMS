package com.cognizant.cms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * @SpringBootApplication is a convenience meta-annotation combining:
 *   @Configuration    -> this class can declare Spring beans
 *   @EnableAutoConfiguration -> Spring Boot auto-configures beans based on
 *                               classpath contents (e.g. sees Hibernate + MySQL
 *                               driver => auto-configures a DataSource + EntityManagerFactory)
 *   @ComponentScan    -> scans this package and sub-packages for
 *                        @Component/@Service/@Repository/@Controller beans
 */
@SpringBootApplication
public class CmsApplication {

    public static void main(String[] args) {
        SpringApplication.run(CmsApplication.class, args);
    }
}
