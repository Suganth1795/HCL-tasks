package com.hcl.books;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class BookControllerPart2Test {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void contentNegotiationSupportsJsonAndXml() throws Exception {
        mockMvc.perform(get("/api/v1/books/1").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.title").value("Effective Java"));

        mockMvc.perform(get("/api/v1/books/1").accept(MediaType.APPLICATION_XML))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML))
                .andExpect(content().string(containsString("<BookResponse>")))
                .andExpect(content().string(containsString("<title>Effective Java</title>")));
    }

    @Test
    void patchUpdatesOnlyProvidedFields() throws Exception {
        String patchPayload = """
                {
                  "price": 59.99
                }
                """;

        mockMvc.perform(patch("/api/v1/books/3")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(patchPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.price").value(59.99))
                .andExpect(jsonPath("$.title").value("Designing Data-Intensive Applications"))
                .andExpect(jsonPath("$.publishedYear").value(2017));
    }

    @Test
    void nestedAuthorBooksEndpointReturnsBooksOr404() throws Exception {
        mockMvc.perform(get("/api/v1/authors/1/books").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].authorName").value("Joshua Bloch"));

        mockMvc.perform(get("/api/v1/authors/999/books").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }
}
