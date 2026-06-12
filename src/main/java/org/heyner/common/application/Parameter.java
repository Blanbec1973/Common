package org.heyner.common.application;

import org.heyner.common.application.port.in.ParameterPort;
import org.heyner.common.infrastructure.config.ParameterAdapter;

public class Parameter implements ParameterPort {
    private final ParameterAdapter parameterAdapter;

    public Parameter(String fileName) {
        this.parameterAdapter = new ParameterAdapter(fileName);
    }

    @Override
    public String getProperty(String key) {
        return parameterAdapter.getProperty(key);
    }

    @Override
    public String getVersion() {
        return parameterAdapter.getVersion();
    }
}

