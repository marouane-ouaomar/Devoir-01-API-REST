package devops.devoir01.controller;

import io.swagger.v3.oas.models.headers.Header;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.parameters.Parameter;
import io.swagger.v3.oas.models.responses.ApiResponse;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import devops.devoir01.model.*;
import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.media.MapSchema;

import java.util.List;
import java.util.Map;

@Configuration
public class SwaggerConfig {
    record ApiError(String error, String message) {}

    record DeletedId(String id) {}

    record ApiLink(String href, String method) {}

    record UserPage(
            List<UserPreview> data,
            long total,
            int page,
            int limit,
            Map<String, ApiLink> _links) {}

    record ModelPage(
            List<ModelPreview> data,
            long total,
            int page,
            int limit,
            Map<String, ApiLink> _links) {}

    record EvaluationPage(
            List<EvaluationResponse> data,
            long total,
            int page,
            int limit,
            Map<String, ApiLink> _links) {}

    record TagPage(
            List<String> data,
            long total,
            int page,
            int limit,
            Map<String, ApiLink> _links) {}

    @Bean
    public OpenApiCustomizer customHeaders() {

        return openApi -> openApi.getPaths().values().forEach(path -> {

            path.addParametersItem(header(
                    "X-API-Version",
                    "Version de l'API",
                    "1"));

            path.addParametersItem(header(
                    "Accept-Language",
                    "Langue de la réponse (fr ou en)",
                    "fr"));

            if (path.getGet() != null) {

                var get = path.getGet();

                get.addParametersItem(header(
                        "Accept-Encoding",
                        "Algorithmes de compression avec coefficients de préférence",
                        "gzip;q=0.9, deflate;q=0.5"));

                get.addParametersItem(header(
                        "If-None-Match",
                        "ETag obtenu lors d'une requête précédente",
                        null));

                ApiResponse success = get.getResponses().get("200");

                if (success != null) {

                    success.addHeaderObject("ETag",
                            responseHeader("Identifiant de la réponse"));

                    success.addHeaderObject("Cache-Control",
                            responseHeader("Politique de mise en cache"));

                    success.addHeaderObject("Content-Encoding",
                            responseHeader("Algorithme de compression utilisé"));

                    success.addHeaderObject("Vary",
                            responseHeader("En-têtes influençant la réponse"));
                }

                get.getResponses().addApiResponse("304",
                        new ApiResponse()
                                .description("Ressource non modifiée"));
            }
        });
    }

    private Parameter header(String name, String description, String example) {

        return new Parameter()
                .in("header")
                .name(name)
                .description(description)
                .required(false)
                .schema(new StringSchema())
                .example(example);
    }

    private Header responseHeader(String description) {

        return new Header()
                .description(description)
                .schema(new StringSchema());
    }
    @Bean
    public OpenApiCustomizer responseSchemas() {

        return openApi -> {

            var components = openApi.getComponents();

            List<Class<?>> classes = List.of(
                    UserFull.class,
                    UserPreview.class,
                    ModelResponse.class,
                    ModelPreview.class,
                    EvaluationResponse.class,
                    UserPage.class,
                    ModelPage.class,
                    EvaluationPage.class,
                    TagPage.class,
                    ApiError.class,
                    DeletedId.class,
                    ApiLink.class
            );

            for (Class<?> type : classes) {
                ModelConverters.getInstance()
                        .readAll(type)
                        .forEach(components::addSchemas);
            }

            for (String name : List.of(
                    "UserFull", "UserPreview", "ModelResponse",
                    "ModelPreview", "EvaluationResponse")) {

                var schema = components.getSchemas().get(name);

                if (schema != null) {
                    schema.addProperty("_links",
                            new MapSchema().additionalProperties(ref("ApiLink")));

                    for (String field : List.of(
                            "dateOfBirth", "registerDate", "publishDate")) {

                        if (schema.getProperties().containsKey(field)) {
                            schema.addProperty(field, new StringSchema()
                                    .description("Format de date selon Accept-Language"));
                        }
                    }
                }
            }

            openApi.getPaths().forEach((path, item) -> {

                String route = path.replaceFirst("^/v1/", "/");

                item.readOperationsMap().forEach((method, operation) -> {

                    String type = switch (method + " " + route) {

                        case "GET /user" -> "UserPage";

                        case "GET /model",
                             "GET /user/{id}/model",
                             "GET /tag/{tag}/model" -> "ModelPage";

                        case "GET /evaluation",
                             "GET /user/{id}/evaluation",
                             "GET /model/{id}/evaluation" -> "EvaluationPage";

                        case "GET /tag" -> "TagPage";

                        case "GET /user/{id}",
                             "POST /user",
                             "PATCH /user/{id}" -> "UserFull";

                        case "GET /model/{id}",
                             "POST /model",
                             "PATCH /model/{id}" -> "ModelResponse";

                        case "POST /evaluation" -> "EvaluationResponse";

                        case "DELETE /user/{id}",
                             "DELETE /model/{id}",
                             "DELETE /evaluation/{id}" -> "DeletedId";

                        default -> null;
                    };

                    operation.getResponses().forEach((code, response) -> {

                        if (type != null &&
                                (code.equals("200") || code.equals("201"))) {
                            response.setContent(formats(type));
                        }

                        if (code.equals("400") || code.equals("404")
                                || code.equals("415") || code.equals("500")) {
                            response.setContent(formats("ApiError"));
                        }
                    });
                });
            });
        };
    }
    private Schema<?> ref(String name) {
        return new Schema<>().$ref("#/components/schemas/" + name);
    }

    private Content formats(String name) {

        return new Content()
                .addMediaType("application/json",
                        new MediaType().schema(ref(name)))
                .addMediaType("application/xml",
                        new MediaType().schema(ref(name)));
    }
}