package org.heyner.common.application.port.in;

import java.io.IOException;

public interface WorkbookLifecycleUseCase extends AutoCloseable {
    void save();
    @Override
    void close() throws IOException;
}
