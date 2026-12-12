package iscot.client;

import java.io.IOException;

import iscot.events.Event;
import iscot.events.HighLevelOrderEvent;
import iscot.events.SensorEvent;
import iscot.events.delivery.DeliveryEvent;

public abstract class Decider extends Client {

	
	protected abstract HighLevelOrderEvent decide(SensorEvent event);
	
	protected void processEvents() throws IOException, ClassNotFoundException {
		while(true) {
			DeliveryEvent deliveryEvent = receiveDelivery();
			Event event = deliveryEvent.getEvent();
			if(!(event instanceof SensorEvent)) throw new IOException("Evento diferente de SensorEvent");
			SensorEvent sensorEvent = (SensorEvent) event;
			HighLevelOrderEvent highLevelOrderEvent = decide(sensorEvent);
			confirmConsumption(deliveryEvent);
			sendEvent(highLevelOrderEvent);
		}
	}
	
}
