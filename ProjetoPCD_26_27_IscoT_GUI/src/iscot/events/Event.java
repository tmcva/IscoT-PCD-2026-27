package iscot.events;

import iscot.enums.Areas;

public abstract class Event {

    private final Areas area;
    private final long timestamp;

    public Event(Areas area) {
        this.area = area;
        this.timestamp = System.currentTimeMillis();
    }

    public Areas getArea() {
        return area;
    }

    public long getTimestamp() {
        return timestamp;
    }
}