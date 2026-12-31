package com.zeroplate.controller;

import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class GlobalExceptionHandlerTest {

    @Test
    void dataIntegrityErrorsDoNotExposeDatabaseDetails() {
        String internalDetail = "sensitive-column-name and SQL details";

        ResponseEntity<Map<String, String>> response =
                new GlobalExceptionHandler().handleDataConflict(
                        new DataIntegrityViolationException(internalDetail));

        assertEquals(409, response.getStatusCode().value());
        assertFalse(response.getBody().toString().contains(internalDetail));
    }
}
