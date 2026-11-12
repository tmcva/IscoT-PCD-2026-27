package iscot.events;

import iscot.enums.Areas;

public class LightSensorEvent extends SensorEvent {

    public LightSensorEvent(Areas area, double light) {
        super(area, light);
    }

    public double getLight() {
        return getValue();
    }

    @Override
    public String toString() {
        return "LightSensorEvent [light="
                + getLight()
                + ", area=" + getArea() + "]";
    }
}
