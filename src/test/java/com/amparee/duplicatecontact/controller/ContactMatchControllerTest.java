package com.amparee.duplicatecontact.controller;

import com.amparee.duplicatecontact.matcher.AddressSimilarityMatcher;
import com.amparee.duplicatecontact.matcher.ContactNormalizer;
import com.amparee.duplicatecontact.scorer.ContactScorer;
import com.amparee.duplicatecontact.service.DuplicateContactService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ContactMatchControllerTest {

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        ContactNormalizer normalizer = new ContactNormalizer();
        ContactScorer scorer = new ContactScorer(normalizer, new AddressSimilarityMatcher(normalizer));
        DuplicateContactService service = new DuplicateContactService(scorer);
        ContactMatchController controller = new ContactMatchController(service);
        GlobalExceptionHandler exceptionHandler = new GlobalExceptionHandler();

        objectMapper = new ObjectMapper();
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(exceptionHandler)
                .setMessageConverters(new MappingJackson2HttpMessageConverter(objectMapper))
                .build();
    }

    @Test
    void shouldReturnMatchesForPostedContacts() throws Exception {
        String requestBody = """
                [
                  {
                    "id": "A",
                    "firstName": "Alice",
                    "lastName": "Smith",
                    "email": "alice@example.com",
                    "zipCode": "10001",
                    "address": "12 Main St"
                  },
                  {
                    "id": "B",
                    "firstName": "Xavier",
                    "lastName": "Smyth",
                    "email": "alice@example.com",
                    "zipCode": "90210",
                    "address": "90 Sunset Blvd"
                  }
                ]
                """;

        mockMvc.perform(post("/api/contacts/matches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].sourceContactId").value("A"))
                .andExpect(jsonPath("$[0].contactId").value("B"))
                .andExpect(jsonPath("$[0].matchAccuracy").value("MEDIUM"))
                .andExpect(jsonPath("$[0].numericScore").value(50));
    }

    @Test
    void shouldReturnEmptyArrayWhenNoMatches() throws Exception {
        String requestBody = """
                [
                  {
                    "id": "A",
                    "firstName": "Alice",
                    "lastName": "Smith",
                    "email": "alice@example.com",
                    "zipCode": "10001",
                    "address": "12 Main St"
                  },
                  {
                    "id": "B",
                    "firstName": "Bob",
                    "lastName": "Jones",
                    "email": "bob@example.com",
                    "zipCode": "90001",
                    "address": "80 Ocean Dr"
                  }
                ]
                """;

        mockMvc.perform(post("/api/contacts/matches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void shouldIgnoreNullEntriesAndBlankIdsInPayload() throws Exception {
        String requestBody = """
                [
                  {
                    "id": "A",
                    "firstName": "John",
                    "lastName": "Doe",
                    "email": "john@example.com",
                    "zipCode": "10001",
                    "address": "12 Main St"
                  },
                  null,
                  {
                    "id": " ",
                    "firstName": "John",
                    "lastName": "Doe",
                    "email": "john@example.com",
                    "zipCode": "10001",
                    "address": "12 Main St"
                  },
                  {
                    "id": "B",
                    "firstName": "John",
                    "lastName": "Doe",
                    "email": "john@example.com",
                    "zipCode": "10001",
                    "address": "12 Main St"
                  }
                ]
                """;

        mockMvc.perform(post("/api/contacts/matches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].sourceContactId").value("A"))
                .andExpect(jsonPath("$[0].contactId").value("B"));
    }

    @Test
    void shouldReturnBadRequestForMalformedJson() throws Exception {
        String malformedBody = """
                [
                  {
                    "id": "A",
                    "firstName": "Alice"
                  }
                """;

        mockMvc.perform(post("/api/contacts/matches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(malformedBody))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Malformed JSON request body"))
                .andExpect(jsonPath("$.path").value("/api/contacts/matches"));
    }

    @Test
    void shouldReturnEmptyArrayWhenBodyIsMissing() throws Exception {
        mockMvc.perform(post("/api/contacts/matches")
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }
}
