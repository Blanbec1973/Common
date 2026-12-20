package org.heyner.common.application.port.out;

import org.heyner.common.application.model.DeleteFirstLineRequest;

public interface SpreadSheetPort {
   void deleteFirstLineContaining(DeleteFirstLineRequest request);
   // getCell(...), getCellValue(...), rowCount(...), createSheet(...), deleteFirstLineContaining(...), removeRow(...), copySheet(...), copyRange(...),
}
