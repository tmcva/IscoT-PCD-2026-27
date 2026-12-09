package iscot.events.sensorEvents;

import iscot.enums.Areas;
import iscot.events.SensorEvent;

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
