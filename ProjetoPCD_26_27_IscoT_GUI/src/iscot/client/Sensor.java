package iscot.client;

import java.io.IOException;

import iscot.events.SensorEvent;

public abstract class Sensor extends GUIClient {
	
	protected void publishEvent(SensorEvent event) {
	    try {
	        sendEvent(event);
	    } catch (IOException e) {
	        e.printStackTrace();

	        try {
	            disconnect();
	        } catch (IOException e1) {
	            e1.printStackTrace();
	        }
	    }
	}
	
}
