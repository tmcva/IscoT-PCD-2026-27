package iscot.events;

import iscot.enums.Areas;

public abstract class SensorEvent extends Event {

    private final double value;

    public SensorEvent(Areas area, double value) {
        super(area);
        this.value = value;
    }

    public double getValue() {
        return value;
    }
}
