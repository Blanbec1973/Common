package org.heyner.common.application.model;

import org.heyner.common.shared.Messages;

/**
 * Paramètres du use-case desuppression de la première ligne d'une feuille.
 *
 * @param sheetName Le nom de la feuille
 * @param searchValue La chaîne à rechercher dans la première cellule
 * @throws IllegalArgumentException si les paramètres sont invalides
 */
public record DeleteFirstLineRequest(
        String sheetName,
        String searchValue
) {
    public DeleteFirstLineRequest {
        if (sheetName == null || sheetName.trim().isEmpty()) {
            throw new IllegalArgumentException(Messages.NULL_OU_VIDE);
        }
        if (searchValue == null) {
            throw new IllegalArgumentException("La chaîne de recherche ne peut pas être null.");
        }
    }
}
