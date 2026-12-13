package iscot.server.topics;

import java.io.IOException;
import java.util.Set;

import iscot.events.HighLevelOrderEvent;
import iscot.events.delivery.DeliveryEvent;
import iscot.server.clientHandlers.ClientHandler;
import iscot.server.clientHandlers.ClientRegistry;

public class TopicDispatcher extends Thread {
    private static final int WAIT_PERIOD = 5000;

    private final Topic topic;
    private final ClientRegistry registry;

    public TopicDispatcher(Topic topic, ClientRegistry registry) {
        this.topic = topic;
        this.registry = registry;
    }

    private void dispatch(TopicDelivery delivery) {
        DeliveryEvent deliveryEvent = new DeliveryEvent(
                delivery.getDeliveryId(), delivery.getEvent());

        Set<Integer> subscribers = delivery.getSubscribers();

        for (int subscriber : subscribers) {
            ClientHandler clientHandler = registry.getClient(subscriber);
            if (clientHandler == null) continue;

            try {
                clientHandler.sendEvent(deliveryEvent);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void awaitConfirmations(TopicDelivery delivery) throws InterruptedException {
        long startTime = System.nanoTime();

        delivery.awaitConfirmations(WAIT_PERIOD);

        if (!(delivery.getEvent() instanceof HighLevelOrderEvent)) return;

        long elapsedTime = (System.nanoTime() - startTime) / 1_000_000;
        long remainingTime = WAIT_PERIOD - elapsedTime;

        if (remainingTime > 0) {
            delivery.awaitExecutionConfirmations((int) remainingTime);
        }
    }

    private void reportResult(TopicDelivery delivery) {
        String result;

        if (!delivery.hasAllConfirmations()) {
            result = "Tempo de espera esgotado. Confirmações incompletas.";
        } else if (delivery.hasExecutionFailure()) {
            result = "Execução concluída com falhas.";
        } else {
            result = "Execução concluída com sucesso.";
        }

        System.out.println(delivery.getEvent().getClass().getSimpleName()
                + " - " + delivery.getEvent().getArea()
                + " - Entrega " + delivery.getDeliveryId()
                + " - " + result);
    }

    @Override
    public void run() {
        try {
            while (!isInterrupted()) {
                TopicDelivery delivery = topic.awaitDelivery();

                dispatch(delivery);
                awaitConfirmations(delivery);
                topic.completeDelivery(delivery);

                if (delivery.getEvent() instanceof HighLevelOrderEvent) {
                    reportResult(delivery);
                }
            }
        } catch (InterruptedException e) {
            interrupt();
        }
    }
}