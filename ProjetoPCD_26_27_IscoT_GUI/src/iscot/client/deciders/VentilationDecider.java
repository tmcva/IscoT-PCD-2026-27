package iscot.client.deciders;

import java.io.IOException;

import iscot.client.Decider;
import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.Event;
import iscot.utils.Utils;

public class VentilationDecider extends Decider {
	
	private final double humidityThreshold;

	public VentilationDecider(double humidityThreshold) {
		this.humidityThreshold = humidityThreshold;
	}
	
	public void main(String args[]) {
		if (args.length != 4 || !Utils.isValidPort(args[1]) || !Utils.containsArea(args[2]) || !Utils.isValidHumidity(args[3])) {
			    System.err.println("Invalid arguments!");
			    return;
		}
		String serverAddr = args[0];
		int port = Integer.parseInt(args[1]);
		Areas area=Areas.valueOf(args[2]);
		Double humidityThreshold = Double.parseDouble(args[3]);
		
		VentilationDecider ventilationDecider = new VentilationDecider(humidityThreshold);
		
		try {
			ventilationDecider.connectToServer(serverAddr, port);
		} catch (IOException e) {
			e.printStackTrace();
			return;
		}
		try {
			ventilationDecider.register(area, Type.DECIDER);
		} catch (IOException | ClassNotFoundException e) {
			e.printStackTrace();
			try {
				ventilationDecider.disconnect();
			} catch (IOException e1) {
				e1.printStackTrace();
			}
			return;
		}
		while (true) {
		    Event event;
			try {
				event = ventilationDecider.receiveEvent();
				System.out.println(event);
			} catch (ClassNotFoundException | IOException e) {
				e.printStackTrace();
			} finally {
				try {
					ventilationDecider.disconnect();
				} catch (IOException e) {
					e.printStackTrace();
				}
			}
		}
	}
	
}
