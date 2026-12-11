package iscot.client.deciders;

import java.io.IOException;

import iscot.client.Decider;
import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.Event;
import iscot.events.HighLevelOrderEvent;
import iscot.events.SensorEvent;
import iscot.events.order.AreaVentilationOrderEvent;
import iscot.events.sensor.HumiditySensorEvent;
import iscot.utils.Utils;

public class VentilationDecider extends Decider {
	
	private final double humidityThreshold;

	public VentilationDecider(double humidityThreshold) {
		this.humidityThreshold = humidityThreshold;
	}
	
	public static void main(String[] args) {
		if (args.length != 4 || !Utils.isValidPort(args[1]) || !Utils.containsArea(args[2]) || !Utils.isValidHumidity(args[3])) {
			    System.err.println("Invalid arguments!");
			    return;
		}
		String serverAddr = args[0];
		int port = Integer.parseInt(args[1]);
		Areas area=Areas.valueOf(args[2]);
		double humidityThreshold = Double.parseDouble(args[3]);
		
		VentilationDecider ventilationDecider = new VentilationDecider(humidityThreshold);
		
		try {
		    ventilationDecider.connectToServer(serverAddr, port);

		    ventilationDecider.register(area, Type.DECIDER);

		    ventilationDecider.subscribe(area, HumiditySensorEvent.class);

		    while (true) {
		        Event event = ventilationDecider.receiveEvent();
		        System.out.println(event);
		    }

		} catch (IOException | ClassNotFoundException e) {
		    e.printStackTrace();

		} finally {
		    try {
		        ventilationDecider.disconnect();
		    } catch (IOException e) {
		        e.printStackTrace();
		    }
		}
	}

	@Override
	protected HighLevelOrderEvent decide(SensorEvent event) throws IOException {
		if(!(event instanceof HumiditySensorEvent)) throw new IOException();
		HumiditySensorEvent humiditySensorEvent = (HumiditySensorEvent) event;
		double humidityLevel = humiditySensorEvent.getHumidity();
		return new AreaVentilationOrderEvent(event.getArea() , (humidityLevel > humidityThreshold));
	}
	
}
