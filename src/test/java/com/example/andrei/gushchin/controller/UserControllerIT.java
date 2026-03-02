package com.example.andrei.gushchin.controller;

import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.andrei.gushchin.repository.UserRepository;
import com.jayway.jsonpath.JsonPath;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SuppressWarnings("PMD.UnitTestShouldIncludeAssert")
@SpringBootTest
@AutoConfigureMockMvc
class UserControllerIT {

    private static final String BASE_URL = "/api/v1/users";
    private static final String USER_URL = "/api/v1/users/";
    private static final String CREATE_USER_ROSA_JSON = "json/create-user-response.json";
    private static final String USER_PATCH_NAME = "json/update-user-name.json";
    private static final String USER_PATCH_NAME_AGE = "json/update-user-name-age.json";

    private static final String MIKE = "Mike";
    private static final String ROSA = "Rosa";
    private static final int AGE_20 = 20;
    private static final int AGE_30 = 30;

    private static final String LOCATION = "Location";

    private static final String ID_FIELD = "$.id";
    public static final String NAME_FIELD = "$.name";
    public static final String AGE_FIELD = "$.age";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        userRepository.clear();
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
                .andExpect(jsonPath(ID_FIELD).exists());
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
        String requestBody = readJson(CREATE_USER_ROSA_JSON);

        String responseCreatedUser = mockMvc.perform(
                        post(BASE_URL).contentType(MediaType.APPLICATION_JSON).content(requestBody))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String id = JsonPath.read(responseCreatedUser, ID_FIELD);

        mockMvc.perform(get(USER_URL + id))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath(NAME_FIELD).value(ROSA))
                .andExpect(jsonPath(AGE_FIELD).value(AGE_20))
                .andExpect(jsonPath(ID_FIELD).value(id));
    }

    @Test
    void updateUserChangeOnlyTransferFields() throws Exception {
        String requestBody = readJson(CREATE_USER_ROSA_JSON);

        String responseCreatedUser = mockMvc.perform(
                        post(BASE_URL).contentType(MediaType.APPLICATION_JSON).content(requestBody))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String id = JsonPath.read(responseCreatedUser, ID_FIELD);
        String patchRequest = readJson(USER_PATCH_NAME);

        mockMvc.perform(patch(USER_URL + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(patchRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath(NAME_FIELD).value(MIKE))
                .andExpect(jsonPath(AGE_FIELD).value(AGE_20))
                .andExpect(jsonPath(ID_FIELD).value(id));

        mockMvc.perform(get(USER_URL + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath(NAME_FIELD).value(MIKE))
                .andExpect(jsonPath(AGE_FIELD).value(AGE_20));
    }

    @Test
    void updateUserChangeNameAndAgeFields() throws Exception {
        String requestBody = readJson(CREATE_USER_ROSA_JSON);

        String responseCreatedUser = mockMvc.perform(
                        post(BASE_URL).contentType(MediaType.APPLICATION_JSON).content(requestBody))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String id = JsonPath.read(responseCreatedUser, ID_FIELD);
        String patchRequest = readJson(USER_PATCH_NAME_AGE);

        mockMvc.perform(patch(USER_URL + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(patchRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath(NAME_FIELD).value(MIKE))
                .andExpect(jsonPath(AGE_FIELD).value(AGE_30))
                .andExpect(jsonPath(ID_FIELD).value(id));

        mockMvc.perform(get(USER_URL + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath(NAME_FIELD).value(MIKE))
                .andExpect(jsonPath(AGE_FIELD).value(AGE_30));
    }

    @Test
    void deleteUserThenUserNotFound() throws Exception {
        String requestBody = readJson(CREATE_USER_ROSA_JSON);

        String responseCreatedUser = mockMvc.perform(
                        post(BASE_URL).contentType(MediaType.APPLICATION_JSON).content(requestBody))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String id = JsonPath.read(responseCreatedUser, ID_FIELD);

        mockMvc.perform(delete(USER_URL + id)).andExpect(status().isNoContent());
    }

    private String readJson(String path) throws IOException {
        try (InputStream inputStream = Objects.requireNonNull(UserControllerIT.class.getResourceAsStream("/" + path))) {
            return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
