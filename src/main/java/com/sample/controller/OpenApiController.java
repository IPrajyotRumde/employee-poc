package com.sample.controller;

import io.micronaut.http.HttpResponse;
import io.micronaut.http.MediaType;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Get;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;

@Controller
public class OpenApiController {

    private static final String[] OPENAPI_CANDIDATES = {
            "META-INF/swagger/employee-poc-0.0.yml",
            "META-INF/swagger/employee-management-poc-1.0.yml",
            "META-INF/swagger/employee-management-poc-1.0.yaml",
            "META-INF/swagger/openapi.yml",
            "META-INF/swagger/openapi.yaml"
    };

    @Get("/openapi")
    public HttpResponse<String> openapi() {
        return loadSwaggerYaml();
    }

    @Get("/api/openapi")
    public HttpResponse<String> openapiApi() {
        return loadSwaggerYaml();
    }

    private HttpResponse<String> loadSwaggerYaml() {
        for (String candidate : OPENAPI_CANDIDATES) {
            try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(candidate)) {
                if (inputStream != null) {
                    String yaml = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))
                            .lines()
                            .collect(Collectors.joining("\n"));
                    return HttpResponse.ok(yaml).contentType(MediaType.APPLICATION_YAML);
                }
            } catch (Exception ignored) {
            }
        }
        return HttpResponse.notFound();
    }
}
