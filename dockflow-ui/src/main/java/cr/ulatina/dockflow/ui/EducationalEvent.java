package cr.ulatina.dockflow.ui;

import java.util.List;

/** Texto y celdas inmutables de una operación observada; no almacena negocio. */
record EducationalEvent(long sequence,String operation,String result,boolean success,
        String before,String after,String fifoBefore,String fifoAfter,String affected,
        String explanation,String formula,String complexity,List<Cell> cells,List<Check> checks) {
    EducationalEvent { cells=List.copyOf(cells);checks=List.copyOf(checks); }
    record Cell(int index,String before,String after,boolean changed) { }
    record Check(String name,boolean valid) { }
}
