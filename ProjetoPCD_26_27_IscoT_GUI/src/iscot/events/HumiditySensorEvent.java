package iscot.events;

import iscot.enums.Areas;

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
