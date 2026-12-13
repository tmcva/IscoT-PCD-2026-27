package iscot.client;

import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

import iscot.events.Event;
import iscot.events.HighLevelOrderEvent;
import iscot.events.delivery.DeliveryEvent;
import iscot.events.delivery.ReceptionConfirmationMessage;

public abstract class Actuator extends GUIClient {
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private JTextArea history;

    protected abstract void executeOrder(HighLevelOrderEvent event);

    // Temporário até cada atuador verificar o seu próprio estado.
    protected boolean isOrderFulfilled(HighLevelOrderEvent event) {
        return true;
    }

    private synchronized boolean executeAndCheck(HighLevelOrderEvent order) {
        try {
            executeOrder(order);
            return isOrderFulfilled(order);
        } catch (IllegalArgumentException e) {
            System.err.println("Ordem rejeitada - " + e.getMessage());
            return false;
        }
    }

    private void confirmExecution(DeliveryEvent delivery, boolean success) throws IOException {
        ReceptionConfirmationMessage message =
                new ReceptionConfirmationMessage(delivery, getDeviceId(), success);

        sendEvent(message);
    }

    protected void processEvents() throws IOException, ClassNotFoundException {
        while (true) {
            DeliveryEvent delivery = receiveDelivery();
            Event event = delivery.getEvent();

            if (!(event instanceof HighLevelOrderEvent))
                throw new IOException("Evento diferente de HighLevelOrderEvent");

            HighLevelOrderEvent order = (HighLevelOrderEvent) event;

            confirmConsumption(delivery);
            boolean success = executeAndCheck(order);
            confirmExecution(delivery, success);
        }
    }

    protected JScrollPane createHistoryPanel() {
        history = new JTextArea(8, 30);
        history.setEditable(false);

        return new JScrollPane(history);
    }

    protected void addHistory(String action) {
        String time = LocalTime.now().format(TIME_FORMAT);
        String message = action + " - " + time + "\n";

        SwingUtilities.invokeLater(() -> history.append(message));
    }
}