package iscot.events.registration;

import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.Event;

public class RegistrationEvent extends Event {

    private final Type clientType;

    public RegistrationEvent(Areas area, Type clientType) {
        super(area);
        this.clientType = clientType;
    }

    public Type getClientType() {
        return clientType;
    }

    @Override
    public String toString() {
        return "RegistrationEvent [area=" + getArea()
                + ", clientType=" + clientType + "]";
    }
}
