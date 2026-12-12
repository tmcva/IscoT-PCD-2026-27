package iscot.server.topics;

import java.util.HashSet;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Set;

import iscot.events.Event;

public class Topic {
	private final TopicKey key;
	private final Queue<Event> events = new LinkedList<>();
	private final Set<Integer> subscribers = new HashSet<>();//Coleção de elementos sem repetidos
	private long nextDeliveryId = 1;
	private TopicDelivery currentDelivery;

	public Topic(TopicKey key) {
		this.key = key;
	}

	public TopicKey getKey() {
		return key;
	}
	
	public synchronized void publish(Event event) {
		events.add(event);
		notifyAll();
	}
	
	public synchronized void subscribe(int deviceId) {
		subscribers.add(deviceId);
		notifyAll();
	}
	
	public synchronized void unsubscribe(int deviceId) {
		subscribers.remove(deviceId);
	}
	
	public synchronized TopicDelivery awaitDelivery() throws InterruptedException {
		while(events.isEmpty() || subscribers.isEmpty() || currentDelivery != null) {
			wait();
		}
		Event event = events.peek();
		currentDelivery = new TopicDelivery(event, subscribers, nextDeliveryId++);
		return currentDelivery;
	}
	
	public synchronized void completeDelivery(TopicDelivery delivery) {
		if(currentDelivery == null) throw new IllegalStateException("Não há deliveries a decorrer");
		if (events.peek() != delivery.getEvent()) throw new IllegalStateException("A entrega não corresponde ao evento atual");
		events.poll();
		currentDelivery = null;
		notifyAll();
	}
	
	public synchronized void confirmDelivery(long deliveryId, int deviceId) {
		if(currentDelivery == null || deliveryId != currentDelivery.getDeliveryId()) return;
		currentDelivery.confirm(deviceId);
}
	
}
