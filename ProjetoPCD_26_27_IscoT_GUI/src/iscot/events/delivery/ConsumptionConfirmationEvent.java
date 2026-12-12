package iscot.events.delivery;

import iscot.events.Event;

public class ConsumptionConfirmationEvent extends Event {
	private final long deliveryId;
	private final Class<? extends Event> eventType;
	
	public ConsumptionConfirmationEvent(DeliveryEvent delivery) {
		super(delivery.getEvent().getArea());
		deliveryId = delivery.getDeliveryId();
		eventType = delivery.getEvent().getClass();
	}
}
