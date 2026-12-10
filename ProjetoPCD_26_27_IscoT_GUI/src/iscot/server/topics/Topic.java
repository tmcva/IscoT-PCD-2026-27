package iscot.server.topics;

import java.io.IOException;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Set;

import iscot.events.Event;

public class Topic {
	private final TopicKey key;
	private final Queue<Event> events = new LinkedList<>();
	private final Set<Integer> subscribers = new HashSet<>();//Coleção de elementos sem repetidos

	public Topic(TopicKey key) {
		this.key = key;
	}

	public TopicKey getKey() {
		return key;
	}
	
	public synchronized void publish(Event event) {
		events.add(event);
	}
	
	public synchronized void subscribe(int deviceId) {
		subscribers.add(deviceId);
	}
	
	public synchronized void unsubscribe(int deviceId) {
		subscribers.remove(deviceId);
	}
	
}
