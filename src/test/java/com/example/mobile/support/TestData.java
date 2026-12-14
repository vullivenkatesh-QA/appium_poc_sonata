package com.example.mobile.support;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;

/**
 * Loads the external JSON fixture into typed login and expected-result values.
 */
public record TestData(Login login, Expected expected, Results results) {

    private static final String RESOURCE = "/testdata/tui-challenge.json";

    public static TestData load() {
        try (InputStream input = TestData.class.getResourceAsStream(RESOURCE)) {
            if (input == null) {
                throw new IllegalStateException("Required test data resource is missing: " + RESOURCE);
            }
            return new ObjectMapper().readValue(input, TestData.class);
        } catch (IOException exception) {
            throw new IllegalStateException("Could not read test data resource: " + RESOURCE, exception);
        }
    }

    public record Login(String username, String password) {
    }

    public record Expected(
            String loginTitle,
            String requiredFieldError,
            String allTab,
            String hotelsTab,
            String holidaysTab) {
    }

    public record Results(
            String allHotelsFirst,
            String allHolidaysFirst,
            String hotelFirst,
            String holidayFirst) {
    }
}
