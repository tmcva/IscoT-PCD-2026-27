package iscot.events.delivery;

import iscot.events.Event;

public class DeliveryEvent extends Event { //Classe de encapsulamento de eventos

	private final long deliveryId;
	private final Event event;
	
	public DeliveryEvent(long deliveryId, Event event) {
		super(event.getArea());
		this.deliveryId = deliveryId;
		this.event = event;
	}
	
	public long getDeliveryId() {
		return deliveryId;
	}
	
	public Event getEvent() {
		return event;
	}
}
