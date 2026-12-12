package iscot.server.topics;

import java.io.IOException;
import java.util.Set;

import iscot.events.Event;
import iscot.server.clientHandlers.ClientHandler;
import iscot.server.clientHandlers.ClientRegistry;

public class TopicDispatcher {
	private final Topic topic;
	private final ClientRegistry registry;
	
	public TopicDispatcher(Topic topic, ClientRegistry registry) {
		this.topic = topic;
		this.registry = registry;
	}
	
	private void dispatch(TopicDelivery delivery) {
		Event event = delivery.getEvent();
		Set<Integer> subscribers = delivery.getSubscribers();
		for(int subscriber : subscribers) {
			ClientHandler clientHandler = registry.getClient(subscriber);
			if(clientHandler == null) continue;
			try {
				clientHandler.sendEvent(event);
			} catch (IOException e) {
				e.printStackTrace();
			}
			
		}
	}
}
