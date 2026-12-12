package iscot.client;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.Event;
import iscot.events.delivery.ConsumptionConfirmationEvent;
import iscot.events.delivery.DeliveryEvent;
import iscot.events.registration.RegistrationEvent;
import iscot.events.registration.RegistrationResponseEvent;
import iscot.events.subscription.SubscriptionEvent;

public abstract class Client {
	
	private ObjectInputStream in;
	private ObjectOutputStream out;
	private Socket socket;
	private int deviceId = 0;
	
	public int getDeviceId() {
	    return deviceId;
	}
	
	protected void connectToServer(String address, int port) throws IOException {
	    socket = new Socket(address, port);
	    try {
			doConnections();
		} catch (IOException e) {
			try {
				disconnect();
			} catch (IOException e1) {
				e.addSuppressed(e1); // O método addSuppressed() permite associar uma exceção secundária à exceção principal, sem perder informação sobre nenhuma delas.
			}
			throw e;
		}
	}
	
	private void doConnections() throws IOException {
		in = new ObjectInputStream(socket.getInputStream());
		out = new ObjectOutputStream(socket.getOutputStream());
	}
	
	protected void register(Areas area, Type type) throws IOException, ClassNotFoundException {
		RegistrationEvent registrationEvent = new RegistrationEvent(area, type);
		sendEvent(registrationEvent);
		Event receivedEvent = receiveEvent();
		if(!(receivedEvent instanceof RegistrationResponseEvent)) throw new IOException("Resposta de registo inválida");
		if(!(((RegistrationResponseEvent) receivedEvent).getDeviceId() > 0)) throw new IOException("Identificador inválido");
		this.deviceId = ((RegistrationResponseEvent) receivedEvent).getDeviceId();
	}
	
	protected void disconnect() throws IOException {
		if(socket == null) return;
		if(socket.isClosed()) return;
		socket.close();
	}
	
	protected synchronized void sendEvent(Event event) throws IOException {
		out.reset();
		out.writeObject(event);
		out.flush();
	}
	
	protected Event receiveEvent() throws IOException, ClassNotFoundException {
		Object obj = in.readObject();
		if(obj instanceof Event) {
			Event event = (Event) obj;
			return event;
		}
		throw new IOException("Evento inválido");
	}
		
	protected void subscribe(Areas area, Class<? extends Event> eventType) throws IOException {
		SubscriptionEvent subscriptionEvent = new SubscriptionEvent(area, eventType);
		sendEvent(subscriptionEvent);
	}
	
	protected DeliveryEvent receiveDelivery() throws IOException, ClassNotFoundException {
		Event event = receiveEvent();
		if(!(event instanceof DeliveryEvent)) throw new IOException("Evento não é do tipo DeliveryEvent");
		return (DeliveryEvent) event;
	}
	
	protected void confirmConsumption(DeliveryEvent delivery) throws IOException {
		ConsumptionConfirmationEvent consumptionConfirmationEvent = new ConsumptionConfirmationEvent(delivery);
		sendEvent(consumptionConfirmationEvent);
	}
	
}
