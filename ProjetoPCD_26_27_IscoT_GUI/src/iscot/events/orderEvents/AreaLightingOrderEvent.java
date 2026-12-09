package iscot.events.orderEvents;

import iscot.enums.Areas;
import iscot.events.HighLevelOrderEvent;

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
