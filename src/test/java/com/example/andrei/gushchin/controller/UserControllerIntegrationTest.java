package com.example.andrei.gushchin.controller;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.containing;
import static com.github.tomakehurst.wiremock.client.WireMock.deleteRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.put;
import static com.github.tomakehurst.wiremock.client.WireMock.putRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.andrei.gushchin.IntegrationTestBase;
import com.example.andrei.gushchin.repository.UserRepository;
import com.github.tomakehurst.wiremock.client.WireMock;
import com.jayway.jsonpath.JsonPath;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

@SuppressWarnings("PMD.UnitTestShouldIncludeAssert")
class UserControllerIntegrationTest extends IntegrationTestBase {

    private static final String BASE_URL = "/api/v1/users";
    private static final String FAKE_STORE_BASE_URL = "/users/1";
    private static final String USER_URL = "/api/v1/users/";
    private static final String CREATE_USER_ROSA_JSON = "request-json/create-user-response.json";
    private static final String USER_PATCH_NAME = "request-json/update-user-name.json";
    private static final String USER_PATCH_NAME_AGE = "request-json/update-user-name-age.json";
    private static final String EMPTY_USER_PATCH = "request-json/update-user-empty.json";

    private static final String MIKE = "Mike";
    private static final String ROSA = "Rosa";
    private static final int AGE_20 = 20;
    private static final int AGE_30 = 30;

    private static final String LOCATION = "Location";

    private static final String ID_FIELD = "$.id";
    private static final String NAME_FIELD = "$.name";
    private static final String AGE_FIELD = "$.age";
    private static final String ERROR_CODE = "$.errorCode";
    private static final String ERROR_MESSAGE = "$.message";

    private static final Integer EXTERNAL_API_DELAY = 5_000;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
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
        String id = createUserAndReturnId();
        mockMvc.perform(get(USER_URL + id))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath(NAME_FIELD).value(ROSA))
                .andExpect(jsonPath(AGE_FIELD).value(AGE_20))
                .andExpect(jsonPath(ID_FIELD).value(id));
    }

    @Test
    void getUserReturnNotFoundWhenUserDoesNotExist() throws Exception {
        String id = UUID.randomUUID().toString();
        mockMvc.perform(get(USER_URL + id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath(ERROR_CODE).value("USER_NOT_FOUND"))
                .andExpect(jsonPath(ERROR_MESSAGE).value("User not found: " + id));
    }

    @Test
    void updateUserReturnUpdatedUser() throws Exception {
        // given
        WIRE_MOCK_SERVER.stubFor(put(urlEqualTo(FAKE_STORE_BASE_URL))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody(readJson("wiremock/update-success.json"))));

        String id = createUserAndReturnId();
        String patchRequest = readJson(USER_PATCH_NAME);

        // when
        mockMvc.perform(patch(USER_URL + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(patchRequest))
                // then (verify API response)
                .andExpect(status().isOk())
                .andExpect(jsonPath(NAME_FIELD).value(MIKE))
                .andExpect(jsonPath(AGE_FIELD).value(AGE_20))
                .andExpect(jsonPath(ID_FIELD).value(id));

        // then (verify external API call)
        WIRE_MOCK_SERVER.verify(putRequestedFor(urlEqualTo(FAKE_STORE_BASE_URL)).withRequestBody(containing(MIKE)));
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
                .andExpect(jsonPath(ERROR_CODE).value("BAD_REQUEST"))
                .andExpect(jsonPath(ERROR_MESSAGE).value("Name or Age is required"));
    }

    @Test
    void updateUserChangeOnlyTransferFields() throws Exception {
        // given
        WIRE_MOCK_SERVER.stubFor(
                put(urlEqualTo(FAKE_STORE_BASE_URL)).willReturn(aResponse().withStatus(200)));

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
                .andExpect(jsonPath(NAME_FIELD).value(MIKE))
                .andExpect(jsonPath(AGE_FIELD).value(AGE_20));
    }

    @Test
    void updateUserChangeNameAndAgeFields() throws Exception {
        // given
        WIRE_MOCK_SERVER.stubFor(
                put(urlEqualTo(FAKE_STORE_BASE_URL)).willReturn(aResponse().withStatus(200)));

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
                .andExpect(jsonPath(NAME_FIELD).value(MIKE))
                .andExpect(jsonPath(AGE_FIELD).value(AGE_30));
    }

    @Test
    void updateUserReturnInternalErrorWhenExternalApiFails() throws Exception {
        // given
        WIRE_MOCK_SERVER.stubFor(
                put(urlEqualTo(FAKE_STORE_BASE_URL)).willReturn(aResponse().withStatus(500)));

        String id = createUserAndReturnId();
        String patchRequest = readJson(USER_PATCH_NAME);

        // when
        mockMvc.perform(patch(USER_URL + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(patchRequest))

                // then (verify API response)
                .andExpect(status().isInternalServerError());

        // then (verify external API call)
        WIRE_MOCK_SERVER.verify(putRequestedFor(urlEqualTo(FAKE_STORE_BASE_URL)));
    }

    @Test
    void updateUserReturnInternalErrorWhenExternalApiTimeout() throws Exception {
        // given
        WIRE_MOCK_SERVER.stubFor(put(urlEqualTo(FAKE_STORE_BASE_URL))
                .willReturn(aResponse().withStatus(200).withFixedDelay(EXTERNAL_API_DELAY)));

        String id = createUserAndReturnId();
        String patchRequest = readJson(USER_PATCH_NAME);

        // when
        mockMvc.perform(patch(USER_URL + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(patchRequest))

                // then (verify API response)
                .andExpect(status().isInternalServerError());

        // then (verify external API call)
        WIRE_MOCK_SERVER.verify(putRequestedFor(urlEqualTo(FAKE_STORE_BASE_URL)));
    }

    @Test
    void deleteUserReturnNoContent() throws Exception {
        WIRE_MOCK_SERVER.stubFor(WireMock.delete(urlEqualTo(FAKE_STORE_BASE_URL))
                .willReturn(aResponse().withStatus(200)));

        String id = createUserAndReturnId();

        mockMvc.perform(delete(USER_URL + id)).andExpect(status().isNoContent());
        WIRE_MOCK_SERVER.verify(deleteRequestedFor(urlEqualTo(FAKE_STORE_BASE_URL)));
    }

    @Test
    void deleteUserHideUserFromFindAll() throws Exception {
        // given
        WIRE_MOCK_SERVER.stubFor(WireMock.delete(urlEqualTo(FAKE_STORE_BASE_URL))
                .willReturn(aResponse().withStatus(200)));

        String id = createUserAndReturnId();

        // when
        mockMvc.perform(delete(USER_URL + id)).andExpect(status().isNoContent());

        // then
        mockMvc.perform(get(BASE_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());

        WIRE_MOCK_SERVER.verify(deleteRequestedFor(urlEqualTo(FAKE_STORE_BASE_URL)));
    }

    private String createUserAndReturnId() throws Exception {
        String requestBody = readJson(CREATE_USER_ROSA_JSON);
        String responseCreatedUser = mockMvc.perform(
                        post(BASE_URL).contentType(MediaType.APPLICATION_JSON).content(requestBody))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return JsonPath.read(responseCreatedUser, ID_FIELD);
    }
}
