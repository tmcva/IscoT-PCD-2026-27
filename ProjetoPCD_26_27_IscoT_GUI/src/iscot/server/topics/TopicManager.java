package iscot.server.topics;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import iscot.events.Event;
import iscot.server.clientHandlers.ClientRegistry;

public class TopicManager {
    private final Map<TopicKey, Topic> topics = new HashMap<>();
    private final ClientRegistry registry;

    public TopicManager(ClientRegistry registry) {
        this.registry = registry;
    }

    private synchronized Topic getTopic(TopicKey key) {
        return topics.get(key);
    }

    private synchronized Topic getOrCreateTopic(TopicKey key) {
        if (topics.containsKey(key)) return topics.get(key);

        Topic topic = new Topic(key);
        topics.put(key, topic);

        TopicDispatcher topicDispatcher = new TopicDispatcher(topic, registry);
        topicDispatcher.start();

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

    private synchronized List<Topic> getTopicsSnapshot() {
        return new ArrayList<>(topics.values());
    }

    public void unsubscribeAll(int deviceId) {
        List<Topic> topicsList = getTopicsSnapshot();

        for (Topic topic : topicsList) {
            topic.unsubscribe(deviceId);
        }
    }

    public void confirmDelivery(TopicKey key, long deliveryId, int deviceId) {
        Topic topic = getTopic(key);
        if (topic == null) return;
        topic.confirmDelivery(deliveryId, deviceId);
    }

    public void confirmExecution(TopicKey key, long deliveryId, int deviceId, boolean success) {
        Topic topic = getTopic(key);
        if (topic == null) return;
        topic.confirmExecution(deliveryId, deviceId, success);
    }
}