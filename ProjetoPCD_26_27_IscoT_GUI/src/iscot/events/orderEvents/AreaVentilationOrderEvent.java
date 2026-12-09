package iscot.events.orderEvents;

import iscot.enums.Areas;
import iscot.events.HighLevelOrderEvent;

public class AreaVentilationOrderEvent extends HighLevelOrderEvent {

    private final boolean isLigado;

    public AreaVentilationOrderEvent(Areas area, boolean isLigado) {
        super(area);
        this.isLigado = isLigado;
    }

    public boolean isLigado() {
        return isLigado;
    }

    @Override
    public String toString() {
        return "AreaVentilationOrderEvent [ligado=" + isLigado
                + ", area=" + getArea() + "]";
    }
}
