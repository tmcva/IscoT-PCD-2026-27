package iscot.client;

import iscot.events.SensorEvent;

import java.io.IOException;

import iscot.events.Event;
import iscot.events.HighLevelOrderEvent;

public abstract class Decider extends Client {

	
	protected abstract HighLevelOrderEvent decide(SensorEvent event);
	
	protected void processEvents() throws IOException, ClassNotFoundException {
		while(true) {
			Event event = receiveEvent();
			if(!(event instanceof SensorEvent)) throw new IOException("Evento diferente de SensorEvent");
			SensorEvent sensorEvent = (SensorEvent) event;
			HighLevelOrderEvent highLevelOrderEvent = decide(sensorEvent);
			sendEvent(highLevelOrderEvent);
		}
	}
	
}
