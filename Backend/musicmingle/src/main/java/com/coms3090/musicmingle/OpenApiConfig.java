package com.coms3090.musicmingle;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.tags.Tag;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.function.Predicate;

import static org.springframework.web.servlet.mvc.method.RequestMappingInfo.paths;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("MusicMingle API")
                        .version("1.0")
                        .description("API for the MusicMingle application"))
                .addTagsItem(new Tag()
                        .name("forum-category-entity-controller")
                        .description("API endpoints for managing forum categories"));


    }

    @Bean
    public GroupedOpenApi musicMingleApi() {
        return GroupedOpenApi.builder()
                .group("musicmingle-api")
                .pathsToExclude("/intents/**", "/feeds/**", "/favorites/**", "/notifications/**", "/userInfoes/**", "/api/**", "/profile/**", "/reviews/search/**", "/reviews/{id}/**", "/userLists/**", "/attributedContainers/**", "/recommendations/{id}/**", "/recommendations/search/**", "/userBlocks/**", "/userReports/**")
                // If you want to exclude other auto-generated controllers, add their paths here
                .build();
    }
}