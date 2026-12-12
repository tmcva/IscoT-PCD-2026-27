package iscot.server.topics;

import java.util.HashSet;
import java.util.Set;

import iscot.events.Event;

public class TopicDelivery {
	private final Event event;
	private final Set<Integer> subscribers;
	
	public TopicDelivery(Event event, Set<Integer> subscribers) {
		this.event = event;
		this.subscribers = new HashSet<>(subscribers);
		
	}
	
	public Event getEvent() {
		return event;
	}

	public Set<Integer> getSubscribers() {
		return new HashSet<>(subscribers);
	}
	        
}
