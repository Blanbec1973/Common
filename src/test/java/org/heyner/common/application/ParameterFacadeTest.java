package org.heyner.common.application;

import org.heyner.common.application.port.in.ParameterPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ParameterFacadeTest {
    private final ParameterPort parameter = new Parameter(key -> {
        if (key == null || key.trim().isEmpty()) {
            return null;
        }
        return Map.of(
                "url", "testURL",
                "Parameter", "My Parameter"
        ).get(key);
    });

    @Test
    void getPropertyReturnsConfiguredValues() {
        String tempString = parameter.getProperty("url");
        assertNotNull(tempString);
        assertEquals("testURL", tempString);

        tempString = parameter.getProperty("Parameter");
        assertNotNull(tempString);
        assertEquals("My Parameter", tempString);

        tempString = parameter.getProperty("Parameter2");
        assertNull(tempString);
    }

    @Test
    void constructorRejectsNullConfiguration() {
        assertThrows(IllegalArgumentException.class, () -> new Parameter(null));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", " "})
    void getPropertyReturnsNullWithInvalidKey(String key) {
        assertNull(parameter.getProperty(key));
    }
}

