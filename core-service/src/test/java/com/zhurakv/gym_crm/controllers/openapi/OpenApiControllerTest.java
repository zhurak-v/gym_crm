
package com.zhurakv.gym_crm.controllers.openapi;

import com.zhurakv.gym_crm.controllers.auth.AuthController;
import com.zhurakv.gym_crm.controllers.trainee.TraineeController;
import com.zhurakv.gym_crm.controllers.trainingtype.TrainingTypeController;
import org.junit.jupiter.api.Test;
import org.springframework.context.support.GenericApplicationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OpenApiControllerTest {

    private final JsonMapper jsonMapper = JsonMapper.builder().build();

    @Test
    void apiDocsDescribesAnnotatedControllers() throws Exception {
        // Arrange
        final GenericApplicationContext context = new GenericApplicationContext();
        context.registerBean(TrainingTypeController.class);
        context.refresh();

        final OpenApiController controller = new OpenApiController(context);

        // Act
        final JsonNode json = this.jsonMapper.readTree(controller.apiDocs());

        // Assert
        assertEquals("Gym CRM API", json.at("/info/title").asString());
        assertTrue(json.at("/paths").has("/training-types"));
        assertTrue(json.at("/components/securitySchemes").has("bearerAuth"));

        // Cleanup
        context.close();
    }

    @Test
    void apiDocsContainsExamples() throws Exception {
        // Arrange
        final GenericApplicationContext context = new GenericApplicationContext();
        context.registerBean(AuthController.class, () -> org.mockito.Mockito.mock(AuthController.class));
        context.registerBean(TraineeController.class, () -> org.mockito.Mockito.mock(TraineeController.class));
        context.refresh();
        final OpenApiController controller = new OpenApiController(context);

        // Act
        final JsonNode json = this.jsonMapper.readTree(controller.apiDocs());

        // Assert
        final JsonNode schemas = json.at("/components/schemas");
        assertEquals("1995-04-12", schemas.at("/TraineeRegistrationRequest/properties/dateOfBirth/example").asString());
        assertEquals("John", schemas.at("/TraineeRegistrationRequest/properties/firstName/example").asString());
        context.close();
    }

    @Test
    void swaggerUiPageReferencesApiDocs() {
        // Arrange
        final OpenApiController controller = new OpenApiController(new GenericApplicationContext());

        // Act & Assert
        assertTrue(controller.swaggerUi().contains("/v3/api-docs"));
    }
}
