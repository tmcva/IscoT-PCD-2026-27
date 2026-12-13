package iscot.server.topics;

import java.util.HashSet;
import java.util.Set;

import iscot.coordination.ModifiedCountdownLatch;
import iscot.events.Event;
import iscot.events.HighLevelOrderEvent;

public class TopicDelivery {
    private final Event event;
    private final long deliveryId;
    private final Set<Integer> subscribers;

    private final Set<Integer> pendingSubscribers;
    private final ModifiedCountdownLatch latch;

    private final Set<Integer> pendingExecutions = new HashSet<>();
    private final ModifiedCountdownLatch executionLatch;
    private boolean executionFailed = false;

    public TopicDelivery(Event event, Set<Integer> subscribers, long deliveryId) {
        this.event = event;
        this.deliveryId = deliveryId;
        this.subscribers = new HashSet<>(subscribers);

        this.pendingSubscribers = new HashSet<>(this.subscribers);
        this.latch = new ModifiedCountdownLatch(pendingSubscribers.size());

        if (event instanceof HighLevelOrderEvent) {
            pendingExecutions.addAll(this.subscribers);
        }

        this.executionLatch = new ModifiedCountdownLatch(pendingExecutions.size());
    }

    public long getDeliveryId() {
        return deliveryId;
    }

    public Event getEvent() {
        return event;
    }

    public Set<Integer> getSubscribers() {
        return new HashSet<>(subscribers);
    }

    public synchronized void confirm(int deviceId) {
        if (pendingSubscribers.remove(deviceId)) latch.countdown();
    }

    public synchronized void confirmExecution(int deviceId, boolean success) {
        if (!pendingExecutions.remove(deviceId)) return;

        if (!success) executionFailed = true;
        executionLatch.countdown();
    }

    public void awaitConfirmations(int waitPeriod) throws InterruptedException {
        latch.await(waitPeriod);
    }

    public void awaitExecutionConfirmations(int waitPeriod) throws InterruptedException {
        executionLatch.await(waitPeriod);
    }

    public synchronized boolean hasAllConfirmations() {
        return pendingSubscribers.isEmpty() && pendingExecutions.isEmpty();
    }

    public synchronized boolean hasExecutionFailure() {
        return executionFailed;
    }
}