package iscot.server.clientHandlers;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.lang.reflect.Modifier;
import java.net.Socket;

import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.Event;
import iscot.events.HighLevelOrderEvent;
import iscot.events.SensorEvent;
import iscot.events.delivery.ConsumptionConfirmationEvent;
import iscot.events.delivery.ReceptionConfirmationMessage;
import iscot.events.registration.RegistrationEvent;
import iscot.events.registration.RegistrationResponseEvent;
import iscot.events.subscription.SubscriptionEvent;
import iscot.server.topics.TopicKey;
import iscot.server.topics.TopicManager;

public class ClientHandler extends Thread {

    private ObjectInputStream in;
    private ObjectOutputStream out;
    private final Socket socket;
    private final ClientRegistry registry;
    private final TopicManager topicManager;

    private int deviceId = 0;
    private Type clientType = null;
    private Areas area = null;

    public ClientHandler(Socket socket, ClientRegistry registry, TopicManager topicManager) {
        this.registry = registry;
        this.socket = socket;
        this.topicManager = topicManager;
    }

    private void doConnections() throws IOException {
        out = new ObjectOutputStream(socket.getOutputStream());
        in = new ObjectInputStream(socket.getInputStream());
    }

    private void serve() throws IOException, ClassNotFoundException {
        while (true) {
            Object obj = in.readObject();
            if (!(obj instanceof Event)) throw new IOException("Objeto recebido inválido");
            handleEvent((Event) obj);
        }
    }

    private void handleEvent(Event event) throws IOException {
        if (event instanceof RegistrationEvent) {
            handleRegistration((RegistrationEvent) event);
            return;
        }

        if (!isRegistered()) throw new IOException("Cliente não registado");

        if (event instanceof SubscriptionEvent) {
            handleSubscription((SubscriptionEvent) event);
            return;
        }

        if (event instanceof ConsumptionConfirmationEvent) {
            handleConsumptionConfirmation((ConsumptionConfirmationEvent) event);
            return;
        }

        if (event instanceof ReceptionConfirmationMessage) {
            handleExecutionConfirmation((ReceptionConfirmationMessage) event);
            return;
        }

        handlePublication(event);
        System.out.println(event);
    }

    private void handleRegistration(RegistrationEvent event) throws IOException {
        if (isRegistered()) throw new IOException("Cliente já registado");
        if (event.getClientType() == null || event.getArea() == null) throw new IOException("Registo inválido");

        clientType = event.getClientType();
        area = event.getArea();
        deviceId = registry.generateId();

        sendEvent(new RegistrationResponseEvent(area, deviceId));
        registry.registerClient(deviceId, this);
    }

    private boolean isRegistered() {
        return deviceId != 0;
    }

    public synchronized void sendEvent(Event event) throws IOException {
        out.reset();
        out.writeObject(event);
        out.flush();
    }

    private void handlePublication(Event event) throws IOException {
        if (event instanceof SensorEvent) {
            if (clientType != Type.SENSOR) throw new IOException("Tipo de Evento Sensor e Cliente não Sensor");
        } else if (event instanceof HighLevelOrderEvent) {
            if (clientType != Type.DECIDER) throw new IOException("Tipo de Evento Order e Cliente não Decisor");
        } else {
            throw new IOException("Tipo de Evento inválido");
        }

        if (event.getArea() != area) throw new IOException("Área do evento inválida");
        topicManager.publish(event);
    }

    private void handleSubscription(SubscriptionEvent event) throws IOException {
        validateConsumptionPermissions(event.getArea(), event.getEventType());
        TopicKey topicKey = new TopicKey(event.getEventType(), area);
        topicManager.subscribe(topicKey, deviceId);
    }

    private void handleConsumptionConfirmation(ConsumptionConfirmationEvent event) throws IOException {
        validateConsumptionPermissions(event.getArea(), event.getEventType());
        TopicKey topicKey = new TopicKey(event.getEventType(), area);
        topicManager.confirmDelivery(topicKey, event.getDeliveryId(), deviceId);
    }

    private void handleExecutionConfirmation(ReceptionConfirmationMessage message) throws IOException {
        if (clientType != Type.ACTUATOR) throw new IOException("Apenas os atuadores podem confirmar a execução");
        if (message.getDeviceId() != deviceId) throw new IOException("Identificador de atuador inválido");
        if (!"evento-recebido".equals(message.getEvent())) throw new IOException("Confirmação inválida");

        validateConsumptionPermissions(message.getArea(), message.getEventType());

        String status = message.getStatus();
        if (!"OK".equals(status) && !"NOK".equals(status)) throw new IOException("Estado inválido");

        boolean success = "OK".equals(status);
        TopicKey topicKey = new TopicKey(message.getEventType(), area);
        topicManager.confirmExecution(topicKey, message.getDeliveryId(), deviceId, success);
    }

    private void validateConsumptionPermissions(Areas area, Class<? extends Event> eventType) throws IOException {
        if (area != this.area) throw new IOException("Área inválida");
        if (eventType == null) throw new IOException("Classe de Evento nula");
        if (Modifier.isAbstract(eventType.getModifiers())) throw new IOException("Classe de Evento abstrata");
        if (clientType == Type.SENSOR) throw new IOException("Permissão negada");
        if (clientType == Type.DECIDER && !SensorEvent.class.isAssignableFrom(eventType))
            throw new IOException("Permissão negada");
        if (clientType == Type.ACTUATOR && !HighLevelOrderEvent.class.isAssignableFrom(eventType))
            throw new IOException("Permissão negada");
    }

    @Override
    public void run() {
        try {
            doConnections();
            serve();
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        } finally {
            if (isRegistered()) {
                registry.unregisterClient(deviceId);
                topicManager.unsubscribeAll(deviceId);
            }

            try {
                socket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}