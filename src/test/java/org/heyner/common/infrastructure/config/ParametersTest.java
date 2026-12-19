package org.heyner.common.infrastructure.config;

import org.heyner.common.application.port.in.ParameterPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ParametersTest {

    @Test
    void fromFileReturnsParametersFromClasspath() {
        ParameterPort parameter = Parameters.fromFile("config.properties");

        assertNotNull(parameter);
        assertEquals("testURL", parameter.getProperty("url"));
        assertEquals("My Parameter", parameter.getProperty("Parameter"));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", " "})
    void fromFileRejectsInvalidFileName(String invalidFileName) {
        assertThrows(IllegalArgumentException.class, () -> Parameters.fromFile(invalidFileName));
    }
}
