package iscot.events.delivery;

import iscot.events.Event;
import iscot.events.HighLevelOrderEvent;

public class ReceptionConfirmationMessage extends Event {

    private static final long serialVersionUID = 1L;

    private final String event;
    private final int deviceId;
    private final String status;
    private final long deliveryId;
    private final Class<? extends Event> eventType;

    public ReceptionConfirmationMessage(DeliveryEvent delivery, int deviceId, boolean success) {
        super(delivery.getArea());

        if (!(delivery.getEvent() instanceof HighLevelOrderEvent))
            throw new IllegalArgumentException("Esperada uma ordem de alto nível");

        if (deviceId <= 0)
            throw new IllegalArgumentException("Identificador de dispositivo inválido");

        this.event = "evento-recebido";
        this.deviceId = deviceId;
        this.status = success ? "OK" : "NOK";
        this.deliveryId = delivery.getDeliveryId();
        this.eventType = delivery.getEvent().getClass();
    }

    public String getEvent() {
        return event;
    }

    public int getDeviceId() {
        return deviceId;
    }

    public String getStatus() {
        return status;
    }

    public long getDeliveryId() {
        return deliveryId;
    }

    public Class<? extends Event> getEventType() {
        return eventType;
    }
}