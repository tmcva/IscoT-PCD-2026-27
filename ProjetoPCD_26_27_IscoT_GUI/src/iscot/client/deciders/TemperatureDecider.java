package iscot.client.deciders;

import java.io.IOException;

import iscot.client.Decider;
import iscot.enums.AirConditioningMode;
import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.HighLevelOrderEvent;
import iscot.events.SensorEvent;
import iscot.events.order.AreaTemperatureOrderEvent;
import iscot.events.sensor.TemperatureSensorEvent;
import iscot.utils.Utils;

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
	
	public static void main(String[] args) {
	    if (args.length != 4 || !Utils.isValidPort(args[1]) || !Utils.containsArea(args[2]) || !Utils.isValidTemperature(args[3])) {
	        System.err.println("Invalid arguments!");
	        return;
	    }

	    String serverAddr = args[0];
	    int port = Integer.parseInt(args[1]);
	    Areas area = Areas.valueOf(args[2]);
	    double targetTemperature = Double.parseDouble(args[3]);
	    
	    TemperatureDecider temperatureDecider = new TemperatureDecider(targetTemperature);

	    try {
	        temperatureDecider.connectToServer(serverAddr, port);

	        temperatureDecider.register(area, Type.DECIDER);

	        temperatureDecider.subscribe(area, TemperatureSensorEvent.class);

	        temperatureDecider.processEvents();

	    } catch (IOException | ClassNotFoundException | IllegalArgumentException e) {
	        e.printStackTrace();
	    } finally {
	        try {
	            temperatureDecider.disconnect();
	        } catch (IOException e) {
	            e.printStackTrace();
	        }
	    }
	}
}
