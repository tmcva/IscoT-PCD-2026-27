package iscot.events.sensorEvents;

import iscot.enums.Areas;
import iscot.events.SensorEvent;

public class HumiditySensorEvent extends SensorEvent {

    public HumiditySensorEvent(Areas area, double humidity) {
        super(area, humidity);
    }

    public double getHumidity() {
        return getValue();
    }

    @Override
    public String toString() {
        return "HumiditySensorEvent [humidity="
                + getHumidity()
                + ", area=" + getArea() + "]";
    }
}
