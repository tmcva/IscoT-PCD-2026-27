package iscot.client.deciders;

import java.io.IOException;

import iscot.client.Decider;
import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.HighLevelOrderEvent;
import iscot.events.SensorEvent;
import iscot.events.order.AreaLightingOrderEvent;
import iscot.events.sensor.LightSensorEvent;
import iscot.utils.Utils;

public class LightingDecider extends Decider {
	private final double lightThreshold;
	
	public LightingDecider(double lightThreshold) {
		this.lightThreshold = lightThreshold;
	}

	@Override
	protected HighLevelOrderEvent decide(SensorEvent event) {
	    if(!(event instanceof LightSensorEvent))
	        throw new IllegalArgumentException(
	            "Tipo de Evento diferente de LightSensorEvent");

	    LightSensorEvent lightSensorEvent = (LightSensorEvent) event;

	    double lightLevel = lightSensorEvent.getLight();

	    return new AreaLightingOrderEvent(
	        event.getArea(), (lightLevel < lightThreshold));
	}
	
	public static void main(String[] args) {
		if (args.length != 4 || !Utils.isValidPort(args[1]) || !Utils.containsArea(args[2]) || !Utils.isValidLight(args[3])) {
			    System.err.println("Invalid arguments!");
			    return;
		}
		String serverAddr = args[0];
		int port = Integer.parseInt(args[1]);
		Areas area=Areas.valueOf(args[2]);
		double lightThreshold = Double.parseDouble(args[3]);
		
		LightingDecider lightDecider = new LightingDecider(lightThreshold);
		
		try {
			lightDecider.connectToServer(serverAddr, port);

			lightDecider.register(area, Type.DECIDER);

			lightDecider.subscribe(area, LightSensorEvent.class);

			lightDecider.processEvents();

		} catch (IOException | ClassNotFoundException | IllegalArgumentException e) {
		    e.printStackTrace();

		} finally {
		    try {
		    	lightDecider.disconnect();
		    } catch (IOException e) {
		        e.printStackTrace();
		    }
		}
	}

	
}
