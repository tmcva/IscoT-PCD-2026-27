package iscot.server.topics;

import java.util.Map;
import java.util.Objects;

import iscot.enums.Areas;
import iscot.events.Event;

public class TopicKey {
	
	private final Class<? extends Event> eventType; //Permite guardar uma referência a uma classe Java que seja Event ou uma das suas subclasses.
	private final Areas area;
	
	
	public TopicKey(Class<? extends Event> eventType, Areas area) {
		this.eventType = eventType;
		this.area = area;
	}
	
	public Areas getArea() {
		return area;
	}
	
	public Class<? extends Event> getEventType() {
		return eventType;
	}
	
	@Override
	public boolean equals(Object obj) {
	    if (!(obj instanceof TopicKey)) return false;
	    TopicKey topicKey = (TopicKey) obj;
	    return (this.area == topicKey.getArea() && this.eventType.equals(topicKey.getEventType()));
	}
	
	@Override
	public int hashCode() {
	    return Objects.hash(eventType, area);
	}
	
}
