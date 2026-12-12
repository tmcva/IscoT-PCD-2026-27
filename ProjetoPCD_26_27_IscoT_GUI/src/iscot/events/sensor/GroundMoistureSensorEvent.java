package iscot.events.sensor;

import iscot.enums.Areas;
import iscot.events.SensorEvent;

public class GroundMoistureSensorEvent extends SensorEvent {
	private final int zone;
	
	public GroundMoistureSensorEvent(Areas area, double moisture, int zone) {
	    super(area, moisture);
	    this.zone = zone;
	}

    public double getMoisture() {
        return getValue();
    }

    @Override
    public String toString() {
        return "GroundMoistureSensorEvent "
        		+ "[moisture=" + getMoisture()
                + ", area=" + getArea() 
                + ", zona=" + getZone() 
                + "]";
    }

	public int getZone() {
		return zone;
	}
}
