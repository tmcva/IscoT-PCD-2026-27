package iscot.events;

import iscot.enums.Areas;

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
