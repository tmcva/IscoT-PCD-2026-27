package iscot.events.sensorEvents;

import iscot.enums.Areas;
import iscot.events.SensorEvent;

public class TemperatureSensorEvent extends SensorEvent {

    public TemperatureSensorEvent(Areas area, double temperature) {
        super(area, temperature);
    }

    public double getTemperature() {
        return getValue();
    }

    @Override
    public String toString() {
        return "TemperatureSensorEvent [temperature="
                + getTemperature()
                + ", area=" + getArea() + "]";
    }
}
