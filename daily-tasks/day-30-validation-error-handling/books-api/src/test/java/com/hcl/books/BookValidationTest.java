package com.hcl.books;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
class BookValidationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void invalidInputReturns400ProblemDetailWithFieldErrors() throws Exception {
        String invalidPayload = """
                {
                  "isbn": "bad-isbn-123",
                  "title": "",
                  "author": "A",
                  "genre": "",
                  "publishedYear": 1200,
                  "price": -15.00
                }
                """;

        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidPayload))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Validation Error"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors", hasSize(greaterThanOrEqualTo(5))))
                .andExpect(jsonPath("$.errors[*].field", hasItem("isbn")))
                .andExpect(jsonPath("$.errors[*].field", hasItem("price")));
    }

    @Test
    void duplicateIsbnReturns409ConflictProblemDetail() throws Exception {
        String duplicatePayload = """
                {
                  "isbn": "978-0134685991",
                  "title": "Effective Java Copy",
                  "author": "Joshua Bloch",
                  "genre": "Programming",
                  "publishedYear": 2018,
                  "price": 48.00
                }
                """;

        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(duplicatePayload))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.title").value("Duplicate Resource"));
    }

    @Test
    void missingBookReturns404ProblemDetail() throws Exception {
        mockMvc.perform(get("/api/v1/books/9999"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void nonNumericPathIdReturns400Never500() throws Exception {
        mockMvc.perform(get("/api/v1/books/not-a-number"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Invalid Parameter Type"));
    }
}
