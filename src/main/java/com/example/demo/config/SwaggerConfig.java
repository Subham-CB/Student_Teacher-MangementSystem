package com.example.demo.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.*;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import io.swagger.v3.oas.models.servers.Server;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI(){

        return  new OpenAPI()
                .info(new Info()
                .title("Student-Teacher ManagementAPI")
                        .version("1.0")
                .description("REST API for Managing Teacher and Students"))
                .components(new Components()
                        .addSchemas("ErrorResponse",new ObjectSchema()
                          .addProperty("status",new IntegerSchema().example(400))
                          .addProperty("message", new StringSchema().example("Resource not found"))))
                .servers(List.of(new Server().url("http://localhost:8080/api").description("local"),
                                new Server().url("http://localhost:8081/api").description("Prod")));

    }

    @Bean
    public OpenApiCustomizer globalResposeController(){

        return openApi -> openApi.getPaths().values().forEach(pathItem ->
                pathItem.readOperations().forEach(operation -> {
                    ApiResponses apiResponses = new ApiResponses();

                    apiResponses.addApiResponse("400",new ApiResponse()
                            .description("Bad Request - Invalid input Data")
                            .content(new Content().addMediaType("application/json",
                                    new MediaType().schema(new Schema<>().$ref("#/components/schemas/ErrorResponse")))));

                    apiResponses.addApiResponse("404", new ApiResponse()
                            .description("Not Found - Resource Missing")
                            .content(new Content().addMediaType("application/json",
                                    new MediaType().schema(new Schema<>().$ref("#/components/schemas/ErrorResponse")))));

                    apiResponses.addApiResponse("500", new ApiResponse()
                            .description("Internal Server Error")
                            .content(new Content().addMediaType("application/json",
                                    new MediaType().schema(new Schema<>().$ref("#/components/schemas/ErrorResponse")))));

                }));

    }

}
