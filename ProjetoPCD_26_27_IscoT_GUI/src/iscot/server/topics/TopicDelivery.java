package iscot.server.topics;

import java.util.HashSet;
import java.util.Set;

import iscot.coordination.ModifiedCountdownLatch;
import iscot.events.Event;

public class TopicDelivery {
	private final Event event;
	private final Set<Integer> subscribers;
	private final Set<Integer> pendingSubscribers;
	private final ModifiedCountdownLatch latch;
	
	public TopicDelivery(Event event, Set<Integer> subscribers) {
		this.event = event;
		this.subscribers = new HashSet<>(subscribers);
		this.pendingSubscribers = new HashSet<>(subscribers);
		this.latch = new ModifiedCountdownLatch(subscribers.size());
		
		
	}
	
	public Event getEvent() {
		return event;
	}

	public Set<Integer> getSubscribers() {
		return new HashSet<>(subscribers);
	}

	public Set<Integer> getPendingSubscribers() {
		return pendingSubscribers;
	}
	
	public ModifiedCountdownLatch getLatch() {
		return latch;
	}
	 
	public synchronized void confirm(int deviceId) {
		if(pendingSubscribers.remove(deviceId)) latch.countdown();
	}
	
	public void awaitConfirmations(int waitPeriod) throws InterruptedException {
		latch.await(waitPeriod);
	}

	
}
