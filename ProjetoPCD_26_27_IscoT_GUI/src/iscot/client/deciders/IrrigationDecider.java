package iscot.client.deciders;

import iscot.client.Decider;
import iscot.events.HighLevelOrderEvent;
import iscot.events.SensorEvent;
import iscot.events.order.AreaIrrigationOrderEvent;
import iscot.events.sensor.GroundMoistureSensorEvent;

public class IrrigationDecider extends Decider {
	private final double moistureThreshold;
	private final int zone;
	private final int duration;

	public IrrigationDecider(double moistureThreshold, int zone, int duration) {
	    this.moistureThreshold = moistureThreshold;
	    this.zone = zone;
	    this.duration = duration;
	}
	
	@Override
	protected HighLevelOrderEvent decide(SensorEvent event) {
	    if(!(event instanceof GroundMoistureSensorEvent)) throw new IllegalArgumentException("Esperado um GroundMoistureSensorEvent");
	    GroundMoistureSensorEvent groundMoistureSensorEvent = (GroundMoistureSensorEvent) event;
	    double moistureLevel = groundMoistureSensorEvent.getMoisture();
	    if(moistureLevel < moistureThreshold) return new AreaIrrigationOrderEvent(event.getArea(), true, zone, duration);
	    return new AreaIrrigationOrderEvent(event.getArea(), false, zone, 0);
	}

}
