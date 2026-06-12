package org.heyner.common.application.port.in;

public interface ParameterPort {
    String getProperty(String key);

    String getVersion();
}

