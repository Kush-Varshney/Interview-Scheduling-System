package com.interview.scheduler.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI/Swagger configuration for API documentation.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("Interview Scheduling System API")
                .version("1.0.0")
                .description("""
                    A production-ready API for automatic interview scheduling.
                    
                    ## Features
                    - Interviewer management with weekly availability
                    - Automatic slot generation for the next 2 weeks
                    - Concurrency-safe slot booking (pessimistic and optimistic locking)
                    - Candidate management with single-booking constraint
                    - Cursor-based pagination for efficient data retrieval
                    
                    ## Concurrency Handling
                    The system provides two booking endpoints:
                    - `/slots/{id}/book` - Uses pessimistic locking (SERIALIZABLE isolation)
                    - `/slots/{id}/book-optimistic` - Uses optimistic locking with version checking
                    """)
                .contact(new Contact()
                    .name("Interview Scheduler Team")
                    .email("support@interviewscheduler.com"))
                .license(new License()
                    .name("MIT License")
                    .url("https://opensource.org/licenses/MIT")));
    }
}
