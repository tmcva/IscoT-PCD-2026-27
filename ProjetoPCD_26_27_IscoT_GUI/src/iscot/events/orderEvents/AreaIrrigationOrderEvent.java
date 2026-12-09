package iscot.events.orderEvents;

import iscot.enums.Areas;
import iscot.events.HighLevelOrderEvent;

public class AreaIrrigationOrderEvent extends HighLevelOrderEvent {

    private final boolean isAtiva;
    private final int zona;
    private final int duracao;

    public AreaIrrigationOrderEvent(Areas area, boolean isAtiva, int zona, int duracao) {
        super(area);
        this.isAtiva = isAtiva;
        this.zona = zona;
        this.duracao = duracao;
    }

    public boolean isAtiva() {
        return isAtiva;
    }

    public int getZona() {
        return zona;
    }

    public int getDuracao() {
        return duracao;
    }

    @Override
    public String toString() {
        return "AreaIrrigationOrderEvent [ativa=" + isAtiva
                + ", zona=" + zona
                + ", duracao=" + duracao
                + ", area=" + getArea() + "]";
    }
}
