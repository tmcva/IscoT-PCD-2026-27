package iscot.events;

import iscot.enums.Areas;

public class GroundMoistureSensorEvent extends SensorEvent {

    public GroundMoistureSensorEvent(Areas area, double moisture) {
        super(area, moisture);
    }

    public double getMoisture() {
        return getValue();
    }

    @Override
    public String toString() {
        return "GroundMoistureSensorEvent [moisture="
                + getMoisture()
                + ", area=" + getArea() + "]";
    }
}
