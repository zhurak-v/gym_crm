package com.zhurakv.gym_crm.controllers.openapi;

import com.zhurakv.gym_crm.controllers.AuthController;
import com.zhurakv.gym_crm.controllers.TraineeController;
import com.zhurakv.gym_crm.controllers.TrainerController;
import com.zhurakv.gym_crm.controllers.TrainingController;
import com.zhurakv.gym_crm.controllers.UserController;
import org.junit.jupiter.api.Test;
import org.springframework.context.support.GenericApplicationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

class OpenApiControllerTest {

    private final JsonMapper jsonMapper = JsonMapper.builder().build();

    @Test
    void apiDocsDescribesAllControllersWithoutTrainingTypeEndpoint() throws Exception {
        // Arrange
        final GenericApplicationContext context = new GenericApplicationContext();
        context.registerBean(AuthController.class, () -> mock(AuthController.class));
        context.registerBean(UserController.class, () -> mock(UserController.class));
        context.registerBean(TraineeController.class, () -> mock(TraineeController.class));
        context.registerBean(TrainerController.class, () -> mock(TrainerController.class));
        context.registerBean(TrainingController.class, () -> mock(TrainingController.class));
        context.refresh();

        final OpenApiController controller = new OpenApiController(context);

        // Act
        final JsonNode json = this.jsonMapper.readTree(controller.apiDocs());

        // Assert
        assertEquals("Gym CRM API", json.at("/info/title").asString());
        final JsonNode paths = json.at("/paths");
        assertFalse(paths.has("/training-types"));
        assertTrue(paths.has("/v1/trainings"));
        assertFalse(paths.has("/v1/trainings/create"));
        assertFalse(paths.has("/v1/trainings/by-ids"));
        assertTrue(paths.has("/v1/trainings/types"));
        assertTrue(paths.has("/v1/trainings/{id}"));
        assertTrue(paths.has("/v1/trainers"));
        assertTrue(paths.has("/v1/trainers/free"));
        assertTrue(paths.has("/v1/trainers/{id}"));
        assertTrue(paths.has("/v1/trainers/{username}/trainees"));
        assertTrue(paths.has("/v1/trainees/id/{id}"));
        assertTrue(paths.has("/v1/users/me"));
        assertTrue(paths.has("/v1/users/{username}"));
        assertTrue(paths.has("/v1/users/{id}"));
        assertTrue(json.at("/components/securitySchemes").has("bearerAuth"));

        // Cleanup
        context.close();
    }

    @Test
    void apiDocsContainsExamples() throws Exception {
        // Arrange
        final GenericApplicationContext context = new GenericApplicationContext();
        context.registerBean(AuthController.class, () -> mock(AuthController.class));
        context.registerBean(TraineeController.class, () -> mock(TraineeController.class));
        context.registerBean(TrainingController.class, () -> mock(TrainingController.class));
        context.refresh();
        final OpenApiController controller = new OpenApiController(context);

        // Act
        final JsonNode json = this.jsonMapper.readTree(controller.apiDocs());

        // Assert
        final JsonNode schemas = json.at("/components/schemas");
        assertEquals("1995-04-12", schemas.at("/TraineeRegistrationRequest/properties/dateOfBirth/example").asString());
        assertEquals("John", schemas.at("/TraineeRegistrationRequest/properties/firstName/example").asString());
        assertEquals("John.Smith", schemas.at("/CreateTrainingRequest/properties/traineeUsername/example").asString());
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
