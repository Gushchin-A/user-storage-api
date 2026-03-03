package com.example.andrei.gushchin;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
public class IntegrationTestBase {

    @Autowired
    private MockMvc mockMvc;

    protected MockMvc mvc() {
        return mockMvc;
    }

    protected String readJson(String path) throws IOException {
        try (InputStream inputStream = IntegrationTestBase.class.getResourceAsStream("/" + path)) {
            if (inputStream == null) {
                throw new IOException("Test JSON resource not found: " + path);
            }
            return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
