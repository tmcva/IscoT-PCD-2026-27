package iscot.events.sensor;

import iscot.enums.Areas;
import iscot.events.SensorEvent;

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

	public int getZone() {
		// TODO Auto-generated method stub
		return 0;
	}
}
