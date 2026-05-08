package com.example.andrei.gushchin.controller;

import static org.hamcrest.Matchers.startsWith;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.andrei.gushchin.IntegrationTestBase;
import com.example.andrei.gushchin.entity.outbox.OutboxEvent;
import com.example.andrei.gushchin.entity.outbox.OutboxStatus;
import com.example.andrei.gushchin.entity.outbox.OutboxTaskType;
import com.example.andrei.gushchin.repository.OutboxEventRepository;
import com.example.andrei.gushchin.repository.UserRepository;
import com.jayway.jsonpath.JsonPath;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

@SuppressWarnings("PMD.UnitTestShouldIncludeAssert")
class UserControllerIntegrationTest extends IntegrationTestBase {
    private static final String BASE_URL = "/api/v1/users";
    private static final String USER_URL = "/api/v1/users/";
    private static final String CREATE_USER_ROSA_JSON = "request-json/create-user-response.json";
    private static final String USER_PATCH_NAME = "request-json/update-user-name.json";
    private static final String USER_PATCH_NAME_AGE = "request-json/update-user-name-age.json";
    private static final String EMPTY_USER_PATCH = "request-json/update-user-empty.json";
    private static final String LOCATION = "Location";

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OutboxEventRepository outboxEventRepository;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
        outboxEventRepository.deleteAll();
    }

    @Test
    void findAllReturnStatusOkAndArrayJson() throws Exception {
        mockMvc.perform(get(BASE_URL))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void createUserReturnCreatedJsonObject() throws Exception {
        String requestBody = readJson(CREATE_USER_ROSA_JSON);
        mockMvc.perform(post(BASE_URL).contentType(MediaType.APPLICATION_JSON).content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json(readJson(CREATE_USER_ROSA_JSON)))
                .andExpect(jsonPath("$.id").exists());
    }

    @Test
    void createUserReturnLocationHeaders() throws Exception {
        String requestBody = readJson(CREATE_USER_ROSA_JSON);
        mockMvc.perform(post(BASE_URL).contentType(MediaType.APPLICATION_JSON).content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(header().exists(LOCATION))
                .andExpect(header().string(LOCATION, startsWith(BASE_URL)));
    }

    @Test
    void getUserReturnCreatedUser() throws Exception {
        String id = createUserAndReturnId();
        mockMvc.perform(get(USER_URL + id))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.name").value("Rosa"))
                .andExpect(jsonPath("$.age").value(20))
                .andExpect(jsonPath("$.id").value(id));
    }

    @Test
    void getUserReturnNotFoundWhenUserDoesNotExist() throws Exception {
        String id = UUID.randomUUID().toString();
        mockMvc.perform(get(USER_URL + id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("USER_NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("User not found: " + id));
    }

    @Test
    void updateUserReturnUpdatedUser() throws Exception {
        // given
        String id = createUserAndReturnId();
        String patchRequest = readJson(USER_PATCH_NAME);

        // when
        mockMvc.perform(patch(USER_URL + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(patchRequest))
                // then
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Mike"))
                .andExpect(jsonPath("$.age").value(20))
                .andExpect(jsonPath("$.id").value(id));

        List<OutboxEvent> events = outboxEventRepository.findAll();
        assertEquals(1, events.size());

        OutboxEvent event = events.getFirst();
        assertEquals(OutboxTaskType.UPDATE_USER_ANALYTICS, event.getType());
        assertEquals(OutboxStatus.PENDING, event.getStatus());
    }

    @Test
    void updateUserReturnBadRequestWhenPatchIsEmpty() throws Exception {
        // given
        String id = createUserAndReturnId();
        String patchRequest = readJson(EMPTY_USER_PATCH);

        // when
        mockMvc.perform(patch(USER_URL + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(patchRequest))
                // then
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.message").value("Name or Age is required"));
    }

    @Test
    void updateUserChangeOnlyTransferFields() throws Exception {
        // given
        String id = createUserAndReturnId();
        String patchRequest = readJson(USER_PATCH_NAME);

        // when
        mockMvc.perform(patch(USER_URL + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(patchRequest))
                .andExpect(status().isOk());
        // then
        mockMvc.perform(get(USER_URL + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Mike"))
                .andExpect(jsonPath("$.age").value(20));
    }

    @Test
    void updateUserChangeNameAndAgeFields() throws Exception {
        // given
        String id = createUserAndReturnId();
        String patchRequest = readJson(USER_PATCH_NAME_AGE);

        // when
        mockMvc.perform(patch(USER_URL + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(patchRequest))
                .andExpect(status().isOk());

        // then
        mockMvc.perform(get(USER_URL + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Mike"))
                .andExpect(jsonPath("$.age").value(30));
    }

    @Test
    void deleteUserReturnNoContent() throws Exception {
        String id = createUserAndReturnId();
        mockMvc.perform(delete(USER_URL + id)).andExpect(status().isNoContent());

        List<OutboxEvent> events = outboxEventRepository.findAll();
        assertEquals(1, events.size());

        OutboxEvent event = events.getFirst();
        assertEquals(OutboxTaskType.DELETE_USER_ANALYTICS, event.getType());
        assertEquals(OutboxStatus.PENDING, event.getStatus());
    }

    @Test
    void deleteUserHideUserFromFindAll() throws Exception {
        // given
        String id = createUserAndReturnId();

        // when
        mockMvc.perform(delete(USER_URL + id)).andExpect(status().isNoContent());

        // then
        mockMvc.perform(get(BASE_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());

        List<OutboxEvent> events = outboxEventRepository.findAll();
        assertEquals(1, events.size());

        OutboxEvent event = events.getFirst();
        assertEquals(OutboxTaskType.DELETE_USER_ANALYTICS, event.getType());
        assertEquals(OutboxStatus.PENDING, event.getStatus());
    }

    private String createUserAndReturnId() throws Exception {
        String requestBody = readJson(CREATE_USER_ROSA_JSON);
        String responseCreatedUser = mockMvc.perform(
                        post(BASE_URL).contentType(MediaType.APPLICATION_JSON).content(requestBody))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return JsonPath.read(responseCreatedUser, "$.id");
    }
}
