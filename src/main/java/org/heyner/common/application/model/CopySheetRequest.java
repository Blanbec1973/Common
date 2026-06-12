package org.heyner.common.application.model;

import org.apache.poi.ss.usermodel.Sheet;

/**
 * Requête de copie d'une feuille.
 *
 * @param sourceSheet feuille source
 * @param targetSheet feuille cible
 * @param ignoreFirstLine ignore ou non la première ligne
 * @param targetRowOffset ligne de départ dans la feuille cible
 */
public record CopySheetRequest(
        Sheet sourceSheet,
        Sheet targetSheet,
        boolean ignoreFirstLine,
        int targetRowOffset
) {
    public CopySheetRequest {
        if (sourceSheet == null) {
            throw new IllegalArgumentException("La feuille source ne peut pas être null");
        }
        if (targetSheet == null) {
            throw new IllegalArgumentException("La feuille destination ne peut pas être null");
        }
        if (targetRowOffset < 0) {
            throw new IllegalArgumentException("L'offset de ligne doit être positif ou nul");
        }
    }
}
