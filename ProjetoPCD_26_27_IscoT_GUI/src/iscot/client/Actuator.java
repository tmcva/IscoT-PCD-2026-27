package iscot.client;

import java.io.IOException;

import iscot.events.Event;
import iscot.events.HighLevelOrderEvent;
import iscot.events.delivery.DeliveryEvent;

public abstract class Actuator extends GUIClient {
	
	
	protected abstract void executeOrder(HighLevelOrderEvent event);
	
	protected void processEvents() throws IOException, ClassNotFoundException {
		while(true) {
			DeliveryEvent deliveryEvent = receiveDelivery();
			Event event = deliveryEvent.getEvent();
			if(!(event instanceof HighLevelOrderEvent)) throw new IOException("Evento diferente de HighLevelOrderEvent");
			HighLevelOrderEvent highLevelOrderEvent = (HighLevelOrderEvent) event;
			executeOrder(highLevelOrderEvent);
			confirmConsumption(deliveryEvent);
		}
	}
}
