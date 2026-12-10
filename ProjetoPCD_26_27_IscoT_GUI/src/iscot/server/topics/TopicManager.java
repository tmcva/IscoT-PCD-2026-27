package iscot.server.topics;

import java.util.HashMap;
import java.util.Map;

import iscot.events.Event;

public class TopicManager {
	private final Map<TopicKey, Topic> topics = new HashMap<>();
	
	private synchronized Topic getOrCreateTopic(TopicKey key) {
		if (topics.containsKey(key)) return topics.get(key);
		Topic topic = new Topic(key);
		topics.put(key, topic);
		return topic;
	}
	
	public void publish(Event event) {
		TopicKey topicKey = new TopicKey(event.getClass(), event.getArea());
		Topic topic = getOrCreateTopic(topicKey);
		topic.publish(event);
	}
	
	public void subscribe(TopicKey key, int deviceId) {
		Topic topic = getOrCreateTopic(key);
		topic.subscribe(deviceId);
	}
	
}
