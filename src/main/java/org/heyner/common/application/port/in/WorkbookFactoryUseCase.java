package org.heyner.common.application.port.in;

import java.io.IOException;

public interface WorkbookFactoryUseCase {

    WorkbookLifecycleUseCase open(String path) throws IOException;

    WorkbookLifecycleUseCase create(String path) throws IOException;
}