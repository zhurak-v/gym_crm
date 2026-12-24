
package com.zhurakv.gym_crm.controllers.openapi;

import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import com.zhurakv.gym_crm.controllers.security.Authorize;
import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.core.converter.ResolvedSchema;
import io.swagger.v3.core.util.Json;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.parameters.Parameter;
import io.swagger.v3.oas.models.parameters.RequestBody;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.aop.support.AopUtils;
import org.springframework.context.ApplicationContext;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Hidden
@RestController
public class OpenApiController {

    private static final String JSON = "application/json";

    private final ApplicationContext context;

    private volatile String document;

    public OpenApiController(final ApplicationContext context) {
        this.context = context;
    }

    @GetMapping(value = "/v3/api-docs", produces = JSON)
    public String apiDocs() {
        if (this.document == null) {
            synchronized (this) {
                if (this.document == null) {
                    this.document = Json.pretty(this.build());
                }
            }
        }

        return this.document;
    }

    @GetMapping(value = "/swagger-ui.html", produces = "text/html")
    public String swaggerUi() {
        return """
                <!DOCTYPE html>
                <html>
                <head>
                    <meta charset="UTF-8"/>
                    <title>Gym CRM API</title>
                    <link rel="stylesheet"
                          href="https://unpkg.com/swagger-ui-dist@5/swagger-ui.css"/>
                </head>
                <body>
                    <div id="swagger-ui"></div>

                    <script src="https://unpkg.com/swagger-ui-dist@5/swagger-ui-bundle.js"></script>
                    <script>
                        window.onload = function () {
                            SwaggerUIBundle({
                                url: "/v3/api-docs",
                                dom_id: "#swagger-ui",
                                deepLinking: true,
                                tryItOutEnabled: true,
                                persistAuthorization: true,
                                displayRequestDuration: true,
                                withCredentials: true
                            });
                        };
                    </script>
                </body>
                </html>
                """;
    }

    private OpenAPI build() {
        final OpenAPI api = new OpenAPI()
                .info(new Info()
                        .title("Gym CRM API")
                        .version("1.0")
                        .description("Register or call POST /auth/login, copy accessToken from the "
                                + "response, press Authorize and paste it. The refresh token is kept "
                                + "in an HttpOnly cookie."));

        api.components(new io.swagger.v3.oas.models.Components()
                .addSecuritySchemes("bearerAuth", new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")));

        this.context.getBeansWithAnnotation(RestController.class)
                .values()
                .forEach(bean -> {
                    final Class<?> type = AopUtils.getTargetClass(bean);

                    if (AnnotatedElementUtils.hasAnnotation(type, Hidden.class)) {
                        return;
                    }

                    for (final Method method : type.getDeclaredMethods()) {
                        this.addOperation(api, type, method);
                    }
                });

        OpenApiExamples.apply(api);

        return api;
    }

    private void addOperation(
            final OpenAPI api,
            final Class<?> type,
            final Method method
    ) {
        final PathItem.HttpMethod httpMethod = httpMethod(method);

        if (httpMethod == null) {
            return;
        }

        final String path = normalizePath(basePath(type) + methodPath(method));

        final io.swagger.v3.oas.models.Operation operation =
                new io.swagger.v3.oas.models.Operation();

        operation.setOperationId(type.getSimpleName() + "." + method.getName());

        final io.swagger.v3.oas.annotations.tags.Tag tag =
                AnnotatedElementUtils.findMergedAnnotation(
                        type,
                        io.swagger.v3.oas.annotations.tags.Tag.class
                );

        operation.addTagsItem(tag != null ? tag.name() : type.getSimpleName());

        final Operation annotation =
                AnnotatedElementUtils.findMergedAnnotation(method, Operation.class);

        final ApiResponses responses = new ApiResponses();

        if (annotation != null) {
            operation.setSummary(annotation.summary());

            if (!annotation.description().isEmpty()) {
                operation.setDescription(annotation.description());
            }

            Arrays.stream(annotation.responses()).forEach(response ->
                    responses.addApiResponse(
                            response.responseCode(),
                            new ApiResponse().description(response.description())
                    )
            );
        }

        final Schema<?> success = this.schemaOf(api, unwrap(method.getGenericReturnType()));

        final String code = responses.containsKey("201") ? "201" : "200";

        final ApiResponse ok = responses.getOrDefault(
                code,
                new ApiResponse().description("OK")
        );

        if (success != null) {
            ok.content(new Content().addMediaType(
                    JSON,
                    new MediaType().schema(success)
            ));
        }

        responses.addApiResponse(code, ok);
        operation.setResponses(responses);

        for (final java.lang.reflect.Parameter parameter : method.getParameters()) {
            final PathVariable pathVariable =
                    parameter.getAnnotation(PathVariable.class);

            final RequestParam requestParam =
                    parameter.getAnnotation(RequestParam.class);

            if (pathVariable != null) {
                operation.addParametersItem(new Parameter()
                        .in("path")
                        .name(parameterName(pathVariable.name(), pathVariable.value(),
                                parameter.getName()))
                        .required(true)
                        .schema(this.schemaOf(api, parameter.getParameterizedType())));

            } else if (requestParam != null) {
                operation.addParametersItem(new Parameter()
                        .in("query")
                        .name(parameterName(requestParam.name(), requestParam.value(),
                                parameter.getName()))
                        .required(requestParam.required())
                        .schema(this.schemaOf(api, parameter.getParameterizedType())));

            } else if (parameter.isAnnotationPresent(
                    org.springframework.web.bind.annotation.RequestBody.class
            )) {
                operation.setRequestBody(new RequestBody()
                        .required(true)
                        .content(new Content().addMediaType(
                                JSON,
                                new MediaType().schema(
                                        this.schemaOf(api, parameter.getParameterizedType())
                                )
                        )));
            }
        }

        if (operation.getParameters() != null) {
            operation.getParameters().forEach(OpenApiExamples::parameter);
        }

        if (AnnotatedElementUtils.hasAnnotation(method, Authorize.class)) {
            operation.addSecurityItem(
                    new io.swagger.v3.oas.models.security.SecurityRequirement()
                            .addList("bearerAuth")
            );
        }

        final PathItem pathItem = api.getPaths() != null
                ? api.getPaths().getOrDefault(path, new PathItem())
                : new PathItem();

        pathItem.operation(httpMethod, operation);
        api.path(path, pathItem);
    }

    private static String parameterName(
            final String name,
            final String value,
            final String fallback
    ) {
        if (!name.isEmpty()) {
            return name;
        }

        if (!value.isEmpty()) {
            return value;
        }

        return fallback;
    }

    private static Type unwrap(final Type type) {
        if (type instanceof ParameterizedType parameterized
                && parameterized.getRawType() == ResponseEntity.class) {
            return parameterized.getActualTypeArguments()[0];
        }

        return type;
    }

    private Schema<?> schemaOf(final OpenAPI api, final Type type) {
        if (type == void.class || type == Void.class) {
            return null;
        }

        final ResolvedSchema resolved = ModelConverters.getInstance()
                .resolveAsResolvedSchema(
                        new io.swagger.v3.core.converter.AnnotatedType(type)
                                .resolveAsRef(true)
                );

        if (resolved == null) {
            return null;
        }

        if (resolved.referencedSchemas != null) {
            resolved.referencedSchemas.forEach((name, schema) -> {
                final Map<String, Schema> schemas = api.getComponents().getSchemas();

                if (schemas == null || !schemas.containsKey(name)) {
                    api.getComponents().addSchemas(name, schema);
                }
            });
        }

        return resolved.schema;
    }

    private static PathItem.HttpMethod httpMethod(final Method method) {
        if (method.isAnnotationPresent(GetMapping.class)) {
            return PathItem.HttpMethod.GET;
        }

        if (method.isAnnotationPresent(PostMapping.class)) {
            return PathItem.HttpMethod.POST;
        }

        if (method.isAnnotationPresent(PutMapping.class)) {
            return PathItem.HttpMethod.PUT;
        }

        if (method.isAnnotationPresent(PatchMapping.class)) {
            return PathItem.HttpMethod.PATCH;
        }

        if (method.isAnnotationPresent(DeleteMapping.class)) {
            return PathItem.HttpMethod.DELETE;
        }

        final RequestMapping mapping =
                AnnotatedElementUtils.findMergedAnnotation(method, RequestMapping.class);

        if (mapping == null || mapping.method().length == 0) {
            return null;
        }

        return PathItem.HttpMethod.valueOf(mapping.method()[0].name());
    }

    private static String basePath(final Class<?> type) {
        final RequestMapping mapping =
                AnnotatedElementUtils.findMergedAnnotation(type, RequestMapping.class);

        if (mapping == null) {
            return "";
        }

        if (mapping.path().length > 0) {
            return mapping.path()[0];
        }

        return mapping.value().length > 0 ? mapping.value()[0] : "";
    }

    private static String methodPath(final Method method) {
        final RequestMapping mapping =
                AnnotatedElementUtils.findMergedAnnotation(method, RequestMapping.class);

        if (mapping == null) {
            return "";
        }

        if (mapping.path().length > 0) {
            return mapping.path()[0];
        }

        return mapping.value().length > 0 ? mapping.value()[0] : "";
    }

    private static String normalizePath(final String path) {
        if (path.isEmpty()) {
            return "/";
        }

        return path.startsWith("/") ? path : "/" + path;
    }
}
