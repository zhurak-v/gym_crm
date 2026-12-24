package com.zhurakv.gym_crm.controllers;

import com.zhurakv.gym_crm.facades.AuthFacade;
import com.zhurakv.gym_crm.facades.UserFacade;
import com.zhurakv.gym_crm.facades.TraineeFacade;
import com.zhurakv.gym_crm.facades.TrainerFacade;
import com.zhurakv.gym_crm.facades.TrainingFacade;
import com.zhurakv.gym_crm.configurations.jackson.JacksonConfiguration;
import com.zhurakv.gym_crm.controllers.common.AuthSessionHelper;
import com.zhurakv.gym_crm.controllers.dto.TrainingTypeResponse;
import com.zhurakv.gym_crm.controllers.error.GlobalExceptionHandler;
import com.zhurakv.gym_crm.controllers.security.RefreshTokenCookie;
import com.zhurakv.gym_crm.models.dtos.DeleteDto;
import com.zhurakv.gym_crm.models.dtos.EntityResult;
import com.zhurakv.gym_crm.models.dtos.trainee.TraineeResult;
import com.zhurakv.gym_crm.models.dtos.trainer.FindFreeTrainersDto;
import com.zhurakv.gym_crm.models.dtos.trainer.FindTrainersDto;
import com.zhurakv.gym_crm.models.dtos.trainer.TrainerResult;
import com.zhurakv.gym_crm.models.dtos.trainer.UpdateTrainerDto;
import com.zhurakv.gym_crm.models.dtos.training.AddTrainingDto;
import com.zhurakv.gym_crm.models.dtos.training.FindTrainingDto;
import com.zhurakv.gym_crm.models.dtos.training.TrainingResult;
import com.zhurakv.gym_crm.models.dtos.training.UpdateTrainingDto;
import com.zhurakv.gym_crm.models.dtos.user.FindUsersDto;
import com.zhurakv.gym_crm.models.dtos.user.UserResult;
import com.zhurakv.gym_crm.models.entities.trainer.Specialization;
import com.zhurakv.gym_crm.models.entities.user.User;
import com.zhurakv.gym_crm.models.record.RecordState;
import com.zhurakv.gym_crm.services.auth.AuthService;
import com.zhurakv.gym_crm.services.trainee.TraineeService;
import com.zhurakv.gym_crm.services.trainer.TrainerService;
import com.zhurakv.gym_crm.services.training.TrainingService;
import com.zhurakv.gym_crm.services.user.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class ControllerMvcRoutingTest {

    @Mock
    private AuthService authService;
    @Mock
    private UserService userService;
    @Mock
    private TraineeService traineeService;
    @Mock
    private TrainerService trainerService;
    @Mock
    private TrainingService trainingService;

    private final JsonMapper jsonMapper = new JacksonConfiguration().jsonMapper();
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        final AuthSessionHelper helper = new AuthSessionHelper(new RefreshTokenCookie("P7D", false));
        final AuthFacade authFacade = new AuthFacade(this.authService);
        final UserFacade userFacade = new UserFacade(this.userService, this.traineeService, this.trainerService);
        final TraineeFacade traineeFacade =
                new TraineeFacade(this.traineeService, this.trainerService, this.trainingService);
        final TrainerFacade trainerFacade =
                new TrainerFacade(this.trainerService, this.traineeService, this.trainingService);
        final TrainingFacade trainingFacade = new TrainingFacade(this.trainingService);
        this.mockMvc = MockMvcBuilders.standaloneSetup(
                        new AuthController(authFacade, helper),
                        new UserController(userFacade),
                        new TraineeController(helper, authFacade, traineeFacade),
                        new TrainerController(helper, authFacade, trainerFacade),
                        new TrainingController(trainingFacade)
                )
                .setControllerAdvice(new GlobalExceptionHandler())
                .setMessageConverters(new JacksonJsonHttpMessageConverter(this.jsonMapper))
                .build();
    }

    @Test
    void trainingTypesEndpointMovedUnderTrainingsAndLegacyRouteIsGone() throws Exception {
        final MvcResult typesResult = this.mockMvc.perform(get("/v1/trainings/types"))
                .andExpect(status().isOk())
                .andReturn();
        final JsonNode types = this.jsonMapper.readTree(typesResult.getResponse().getContentAsString());
        assertEquals(TrainingTypeResponse.of(Specialization.values()[0]).name(), types.get(0).get("name").asString());

        this.mockMvc.perform(get("/training-types"))
                .andExpect(status().isNotFound());
    }

    @Test
    void trainingRoutesSupportSearchGetCreateUpdateAndDelete() throws Exception {
        final TrainingResult result = training(5L, "Morning Yoga");
        when(this.trainingService.findByCriteria(new FindTrainingDto(1L, null, null, null, null)))
                .thenReturn(List.of(result));
        when(this.trainingService.findById(5L)).thenReturn(result);
        when(this.trainingService.update(new UpdateTrainingDto(5L, "Evening Yoga")))
                .thenReturn(training(5L, "Evening Yoga"));
        when(this.trainingService.add(new AddTrainingDto(
                "John.Smith",
                "Jane.Doe",
                "Morning Yoga",
                LocalDate.of(2026, 12, 20),
                60L
        ))).thenReturn(result);

        final MvcResult searchResult = this.mockMvc.perform(get("/v1/trainings").param("trainerId", "1"))
                .andExpect(status().isOk())
                .andReturn();
        assertEquals(5, this.jsonMapper.readTree(searchResult.getResponse().getContentAsString()).get(0).get("id").asInt());

        final MvcResult getResult = this.mockMvc.perform(get("/v1/trainings/5"))
                .andExpect(status().isOk())
                .andReturn();
        assertEquals("Morning Yoga", this.jsonMapper.readTree(getResult.getResponse().getContentAsString()).get("name").asString());

        final MvcResult createResult = this.mockMvc.perform(post("/v1/trainings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "traineeUsername": "John.Smith",
                                  "trainerUsername": "Jane.Doe",
                                  "name": "Morning Yoga",
                                  "date": "2026-12-20",
                                  "duration": 60
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        assertEquals(5, this.jsonMapper.readTree(createResult.getResponse().getContentAsString()).get("id").asInt());

        final MvcResult updateResult = this.mockMvc.perform(put("/v1/trainings/5")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Evening Yoga\"}"))
                .andExpect(status().isOk())
                .andReturn();
        assertEquals("Evening Yoga", this.jsonMapper.readTree(updateResult.getResponse().getContentAsString()).get("name").asString());

        this.mockMvc.perform(delete("/v1/trainings/5"))
                .andExpect(status().isOk());
        verify(this.trainingService).delete(new DeleteDto(5L));
    }

    @Test
    void trainerRoutesDoNotCollideBetweenFreeUsernameAndIdMappings() throws Exception {
        final TrainerResult trainer = trainer(1L, "Jane.Doe");
        final Instant start = Instant.parse("2026-12-20T10:00:00Z");
        final Instant end = Instant.parse("2026-12-20T11:00:00Z");

        when(this.trainerService.findBySpecializations(
                new FindTrainersDto(Set.of(Specialization.YOGA))
        )).thenReturn(List.of(trainer));
        when(this.trainerService.findFreeTrainers(
                new FindFreeTrainersDto(Specialization.YOGA, start, end)
        )).thenReturn(List.of(trainer));
        when(this.trainerService.findByUsername(new FindUsersDto("Jane.Doe"))).thenReturn(trainer);
        when(this.traineeService.findByTrainerUsername(new FindUsersDto("Jane.Doe"))).thenReturn(List.of());
        when(this.trainerService.update(
                new UpdateTrainerDto(1L, Set.of(Specialization.BOXING))
        )).thenReturn(trainer);

        final MvcResult searchResult = this.mockMvc.perform(get("/v1/trainers").param("specializations", "YOGA"))
                .andExpect(status().isOk())
                .andReturn();
        assertEquals("Jane.Doe", this.jsonMapper.readTree(searchResult.getResponse().getContentAsString()).get(0).get("username").asString());

        final MvcResult freeResult = this.mockMvc.perform(get("/v1/trainers/free")
                        .param("type", "YOGA")
                        .param("startedAt", start.toString())
                        .param("finishedAt", end.toString()))
                .andExpect(status().isOk())
                .andReturn();
        assertEquals(1, this.jsonMapper.readTree(freeResult.getResponse().getContentAsString()).get(0).get("id").asInt());

        final MvcResult getResult = this.mockMvc.perform(get("/v1/trainers/Jane.Doe"))
                .andExpect(status().isOk())
                .andReturn();
        assertEquals(1, this.jsonMapper.readTree(getResult.getResponse().getContentAsString()).get("id").asInt());

        this.mockMvc.perform(get("/v1/trainers/Jane.Doe/trainees"))
                .andExpect(status().isOk());

        final MvcResult updateResult = this.mockMvc.perform(put("/v1/trainers/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"specializations\":[\"BOXING\"]}"))
                .andExpect(status().isOk())
                .andReturn();
        assertEquals(1, this.jsonMapper.readTree(updateResult.getResponse().getContentAsString()).get("id").asInt());

        this.mockMvc.perform(delete("/v1/trainers/1"))
                .andExpect(status().isOk());
        verify(this.trainerService).delete(new DeleteDto(1L));
    }

    @Test
    void userAndTraineeRoutesResolveCorrectly() throws Exception {
        final UserResult user = new UserResult(
                new EntityResult(7L, Instant.now(), null, RecordState.ACTIVE),
                "John", "Smith", "John.Smith", User.UserStatus.ACTIVE, Set.of(User.Role.TRAINEE), null, null
        );
        when(this.userService.findByUsername(new FindUsersDto("John.Smith"))).thenReturn(Optional.of(user));

        final MvcResult userResult = this.mockMvc.perform(get("/v1/users/John.Smith"))
                .andExpect(status().isOk())
                .andReturn();
        assertEquals(7, this.jsonMapper.readTree(userResult.getResponse().getContentAsString()).get("id").asInt());

        this.mockMvc.perform(delete("/v1/trainees/id/10"))
                .andExpect(status().isOk());
        verify(this.traineeService).delete(new DeleteDto(10L));
    }

    private static TrainerResult trainer(final Long id, final String username) {
        return new TrainerResult(
                new EntityResult(id, Instant.now(), null, RecordState.ACTIVE),
                new UserResult(
                        new EntityResult(id, Instant.now(), null, RecordState.ACTIVE),
                        "Jane", "Doe", username, User.UserStatus.ACTIVE, Set.of(User.Role.TRAINER), null, null
                ),
                Set.of(Specialization.YOGA)
        );
    }

    private static TrainingResult training(final Long id, final String name) {
        final Instant start = Instant.parse("2026-12-20T10:00:00Z");
        final TrainerResult trainer = trainer(1L, "Jane.Doe");
        final TraineeResult trainee = new TraineeResult(
                new EntityResult(2L, start, null, RecordState.ACTIVE),
                new UserResult(
                        new EntityResult(2L, start, null, RecordState.ACTIVE),
                        "John", "Smith", "John.Smith", User.UserStatus.ACTIVE, Set.of(User.Role.TRAINEE), null, null
                )
        );
        return new TrainingResult(
                new EntityResult(id, start, null, RecordState.ACTIVE),
                trainer,
                trainee,
                name,
                Specialization.YOGA,
                start,
                start.plusSeconds(3600)
        );
    }

}
