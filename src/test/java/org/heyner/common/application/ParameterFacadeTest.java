package org.heyner.common.application;

import org.heyner.common.application.port.in.ParameterPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ParameterFacadeTest {
    private final ParameterPort parameter = new Parameter("config.properties");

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
    void getVersionReturnsConfiguredVersion() {
        assertEquals("version", parameter.getVersion());
    }

    @Test
    void constructorLoadsFromClasspathWhenExternalFileIsMissing() {
        ParameterPort param = new Parameter("config.properties");
        assertEquals("testURL", param.getProperty("url"));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", " "})
    void constructorRejectsInvalidFileName(String invalidFileName) {
        assertThrows(IllegalArgumentException.class, () -> new Parameter(invalidFileName));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", " "})
    void getPropertyReturnsNullWithInvalidKey(String key) {
        assertNull(parameter.getProperty(key));
    }
}

