package org.heyner.common.application;

import org.heyner.common.application.port.in.ParameterPort;
import org.heyner.common.application.port.out.ConfigurationPort;

public class Parameter implements ParameterPort {
    private final ConfigurationPort configuration;

    public Parameter(ConfigurationPort configuration) {
        if (configuration == null) {
            throw new IllegalArgumentException("La configuration ne peut pas etre nulle");
        }
        this.configuration = configuration;
    }

    @Override
    public String getProperty(String key) {
        return configuration.getProperty(key);
    }
}

