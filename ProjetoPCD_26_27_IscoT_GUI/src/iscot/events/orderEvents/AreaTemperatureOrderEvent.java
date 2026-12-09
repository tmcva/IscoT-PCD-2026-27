package iscot.events.orderEvents;

import iscot.enums.Areas;
import iscot.events.HighLevelOrderEvent;
import iscot.enums.AirConditioningMode;

public class AreaTemperatureOrderEvent extends HighLevelOrderEvent {

    private final AirConditioningMode modo;
    private final double temperatura;

    public AreaTemperatureOrderEvent(Areas area, AirConditioningMode modo, double temperatura) {
        super(area);
        this.modo = modo;
        this.temperatura = temperatura;
    }

    public AirConditioningMode getModo() {
        return modo;
    }

    public double getTemperatura() {
        return temperatura;
    }

    @Override
    public String toString() {
        return "AreaTemperatureOrderEvent [modo=" + modo
                + ", temperatura=" + temperatura
                + ", area=" + getArea() + "]";
    }
}
