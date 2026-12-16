package com.projectscale.projectscale.exception;

import java.util.Set;

import jakarta.validation.Valid;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.constraints.NotBlank;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class GlobalExceptionHandlerTest {
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(new ErrorController())
                .setControllerAdvice(new GlobalExceptionHandler()).build();
    }

    @ParameterizedTest
    @CsvSource({
            "missing,404,No record matches this ID",
            "duplicate,409,This identity is taken",
            "invalid,400,Referenced sort field not found",
            "denied,403,Access denied",
            "authentication,401,Invalid username or password",
            "constraint,409,Database constraint violation",
            "validation,400,Invalid page",
            "runtime,500,Unexpected server error",
            "checked,500,Unexpected server error"
    })
    void mapsTypesWithoutInspectingMessages(String kind, int expectedStatus, String expectedMessage) throws Exception {
        mvc.perform(get("/errors/{kind}", kind))
                .andExpect(status().is(expectedStatus))
                .andExpect(jsonPath("$.status").value(expectedStatus))
                .andExpect(jsonPath("$.message").value(expectedMessage))
                .andExpect(jsonPath("$.path").value("/errors/" + kind))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void preservesFieldValidationErrors() throws Exception {
        mvc.perform(post("/errors/input").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.fieldErrors.name").value("Name is required"));
    }

    @RestController
    static class ErrorController {
        @GetMapping("/errors/{kind}")
        public void fail(@PathVariable("kind") String kind) throws Exception {
            switch (kind) {
                case "missing" -> throw new ResourceNotFoundException("No record matches this ID");
                case "duplicate" -> throw new DuplicateResourceException("This identity is taken");
                case "invalid" -> throw new IllegalArgumentException("Referenced sort field not found");
                case "denied" -> throw new AccessDeniedException("Private ownership detail");
                case "authentication" -> throw new BadCredentialsException("Private authentication detail");
                case "constraint" -> throw new DataIntegrityViolationException("Private database detail");
                case "validation" -> throw new ConstraintViolationException("Invalid page", Set.of());
                case "runtime" -> throw new RuntimeException("Internal record not found: private details");
                default -> throw new Exception("Private checked failure");
            }
        }

        @PostMapping("/errors/input")
        public void validate(@Valid @RequestBody Input input) {}
    }

    record Input(@NotBlank(message = "Name is required") String name) {}
}
