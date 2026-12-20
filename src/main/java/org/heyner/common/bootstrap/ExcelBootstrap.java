package org.heyner.common.bootstrap;

import org.heyner.common.api.ExcelService;
import org.heyner.common.application.excel.DefaultExcelService;
import org.heyner.common.infrastructure.excel.PoiExcelFileAdapter;

import java.io.IOException;
import java.nio.file.Path;

public final class ExcelBootstrap {

    private ExcelBootstrap() {
    }

    public static ExcelService open(Path path) throws IOException {
        PoiExcelFileAdapter adapter = new PoiExcelFileAdapter();
        adapter.open(path);
        return new DefaultExcelService(adapter);
    }

    public static ExcelService createWorkbook(Path path) throws IOException {
        PoiExcelFileAdapter adapter = new PoiExcelFileAdapter();
        adapter.create(path);
        return new DefaultExcelService(adapter);
    }
}