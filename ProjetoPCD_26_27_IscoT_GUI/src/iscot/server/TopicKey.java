package iscot.server;

import java.util.Map;
import java.util.Objects;

import iscot.enums.Areas;
import iscot.events.Event;

public class TopicKey {
	
	private final Class<? extends Event> eventType; //Permite guardar uma referência a uma classe Java que seja Event ou uma das suas subclasses.
	private final Areas area;
	
	
	private TopicKey(Class<? extends Event> eventType, Areas area) {
		this.eventType = eventType;
		this.area = area;
	}
	
	public Areas getArea() {
		return area;
	}
	
	public Class<? extends Event> getEventType() {
		return eventType;
	}
	
	public boolean equals(TopicKey topicKey) {
		return (this.area == topicKey.getArea() && this.eventType.equals(topicKey.getEventType()));
	}
	
	@Override
	public int hashCode() {
	    return Objects.hash(eventType, area);
	}
	
}
