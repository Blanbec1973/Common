package org.heyner.common.infrastructure.config;

import org.heyner.common.application.Parameter;
import org.heyner.common.application.port.in.ParameterPort;
import org.heyner.common.application.port.out.ConfigurationPort;

/**
 * Fabrique publique des composants de paramétrage.
 *
 * Cette classe assemble les objets techniques des paramètres pour les applications clientes.
 */
public final class Parameters {

    private Parameters() {
    }

    /**
     * Crée un accès aux paramètres chargé depuis un fichier ou depuis le classpath.
     *
     * @param fileName nom ou chemin du fichier de configuration
     * @return le port public de lecture des paramètres
     */
    public static ParameterPort fromFile(String fileName) {
        ConfigurationPort configuration = new ParameterAdapter(fileName);
        return new Parameter(configuration);
    }
}
