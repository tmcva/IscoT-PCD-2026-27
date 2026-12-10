package iscot.events.registration;

import iscot.enums.Areas;
import iscot.events.Event;

public class RegistrationResponseEvent extends Event {

	private final int deviceId;
	
	public RegistrationResponseEvent(Areas area, int deviceId) {
		super(area);
		this.deviceId = deviceId;
	}
	
	public int getDeviceId() {
		return deviceId;
	}

}
