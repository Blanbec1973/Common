package org.heyner.common.infrastructure.cli;

import java.io.ByteArrayInputStream;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;


class PromptUtilTest {
    private final PromptUtil promptUtil = new PromptUtil();

    @Test
    void testAskYesOrNoOui() {
        // Arrange
        String input = "y\n";
        System.setIn(new ByteArrayInputStream(input.getBytes()));

        // Act
        boolean result = promptUtil.askYesOrNo("Voulez-vous continuer ?");

        // Assert
        assertTrue(result);
    }

    @Test
    void testAskYesOrNoNon() {
        // Arrange
        String input = "n\n";
        System.setIn(new ByteArrayInputStream(input.getBytes()));

        // Act
        boolean result = promptUtil.askYesOrNo("Voulez-vous continuer ?");

        // Assert
        assertFalse(result);
    }

    @Test
    void testAskYesOrNoInvalidInput() {
        // Arrange
        String input = "peut-être\n";
        System.setIn(new ByteArrayInputStream(input.getBytes()));

        // Act
        boolean result = promptUtil.askYesOrNo("Voulez-vous continuer ?");

        // Assert
        assertFalse(result);
    }

    @Test
    void testAskYesOrNoWithNullMessage() {
        assertThrows(IllegalArgumentException.class, () -> promptUtil.askYesOrNo(null));
    }

    @Test
    void testAskYesOrNoWithEmptyMessage() {
        assertThrows(IllegalArgumentException.class, () -> promptUtil.askYesOrNo(""));
    }

    @Test
    void testAskYesOrNoWithBlankMessage() {
        assertThrows(IllegalArgumentException.class, () -> promptUtil.askYesOrNo("   "));
    }
}
