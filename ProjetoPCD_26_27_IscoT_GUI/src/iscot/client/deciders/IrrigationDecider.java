package iscot.client.deciders;

import java.io.IOException;
import iscot.client.Decider;
import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.HighLevelOrderEvent;
import iscot.events.SensorEvent;
import iscot.events.order.AreaIrrigationOrderEvent;
import iscot.events.sensor.GroundMoistureSensorEvent;
import iscot.utils.Utils;

public class IrrigationDecider extends Decider {
	private final double moistureThreshold;
	private final int duration;

	public IrrigationDecider(double moistureThreshold, int duration) {
	    this.moistureThreshold = moistureThreshold;
	    this.duration = duration;
	}
	
	@Override
	protected HighLevelOrderEvent decide(SensorEvent event) {
	    if(!(event instanceof GroundMoistureSensorEvent)) throw new IllegalArgumentException("Esperado um GroundMoistureSensorEvent");
	    GroundMoistureSensorEvent groundMoistureSensorEvent = (GroundMoistureSensorEvent) event;
	    double moistureLevel = groundMoistureSensorEvent.getMoisture();
	    int zone = groundMoistureSensorEvent.getZone();
	    if(moistureLevel < moistureThreshold) return new AreaIrrigationOrderEvent(event.getArea(), true, zone, duration);
	    return new AreaIrrigationOrderEvent(event.getArea(), false, zone, 0);
	}

	public static void main(String[] args) {
		if (args.length != 5 || !Utils.isValidPort(args[1])|| !Utils.containsArea(args[2])|| !Utils.isValidPercentage(args[3])|| !Utils.isValidDuration(args[4])) {
			System.err.println("Invalid arguments!");
			return;
		}

		String serverAddr = args[0];
		int port = Integer.parseInt(args[1]);
		Areas area = Areas.valueOf(args[2]);
		double moistureThreshold = Double.parseDouble(args[3]);
		int duration = Integer.parseInt(args[4]);

		IrrigationDecider irrigationDecider = new IrrigationDecider(moistureThreshold, duration);

		try {
			irrigationDecider.connectToServer(serverAddr, port);

			irrigationDecider.register(area, Type.DECIDER);

			irrigationDecider.subscribe(area, GroundMoistureSensorEvent.class);

			irrigationDecider.processEvents();

		} catch (IOException | ClassNotFoundException | IllegalArgumentException e) {
			e.printStackTrace();

		} finally {
			try {
				irrigationDecider.disconnect();
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
	}
}
