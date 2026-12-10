package iscot.events.subscription;

import iscot.enums.Areas;
import iscot.events.Event;

public class SubscriptionEvent extends Event {
	
	private final Class<? extends Event> eventType;
	
	public SubscriptionEvent(Areas area, Class<? extends Event> eventType) {
		super(area);
		this.eventType = eventType;
	}

	public Class<? extends Event> getEventType() {
		return eventType;
	}

}
