package iscot.events;

import iscot.enums.Areas;

public class AreaLightingOrderEvent extends HighLevelOrderEvent {

    private final boolean isLigada;

    public AreaLightingOrderEvent(Areas area, boolean isLigada) {
        super(area);
        this.isLigada = isLigada;
    }

    public boolean isLigada() {
        return isLigada;
    }

    @Override
    public String toString() {
        return "AreaLightingOrderEvent [ligada=" + isLigada
                + ", area=" + getArea() + "]";
    }
}
