package com.alanyaholidays.edu.platform.config;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handleIllegalArgument_shouldReturnBadRequest() {
        ResponseEntity<?> response = handler.handleIllegalArgument(new IllegalArgumentException("Bad input"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void handleIllegalState_shouldReturnConflict() {
        ResponseEntity<?> response = handler.handleIllegalState(new IllegalStateException("Conflict"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void handleGenericException_shouldReturnInternalServerError() {
        ResponseEntity<?> response = handler.handleGeneric(new RuntimeException("Oops"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
