package iscot.client.deciders;

import iscot.client.Decider;
import iscot.enums.AirConditioningMode;
import iscot.events.HighLevelOrderEvent;
import iscot.events.SensorEvent;
import iscot.events.order.AreaTemperatureOrderEvent;
import iscot.events.sensor.TemperatureSensorEvent;

public class TemperatureDecider extends Decider {
	private final double targetTemperature;
	
	public TemperatureDecider(double targetTemperature) {
	    this.targetTemperature = targetTemperature;
	}
	
	@Override
	protected HighLevelOrderEvent decide(SensorEvent event) {
	    if (!(event instanceof TemperatureSensorEvent)) throw new IllegalArgumentException("Evento deveria ser de Temperatura");
	    TemperatureSensorEvent temperatureSensorEvent = (TemperatureSensorEvent) event;
	    double temperature = temperatureSensorEvent.getTemperature();
	    AirConditioningMode airConditioningMode;

	    if (temperature < targetTemperature) {
	        airConditioningMode = AirConditioningMode.Aquecimento;
	    } else if (temperature > targetTemperature) {
	        airConditioningMode = AirConditioningMode.Frio;
	    } else {
	        airConditioningMode = AirConditioningMode.Desligado;
	    }
	    return new AreaTemperatureOrderEvent(event.getArea(), airConditioningMode, targetTemperature);
	}
}
