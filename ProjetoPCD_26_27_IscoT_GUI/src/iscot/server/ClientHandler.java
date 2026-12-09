package iscot.server;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.Event;
import iscot.events.RegistrationEvent;
import iscot.utils.Utils;

public class ClientHandler extends Thread {
	
	private ObjectInputStream in;
	private ObjectOutputStream out;
	private final Socket socket;
	private final ClientRegistry registry;
	
	private int deviceId = 0;
	private Type clientType = null;
	private Areas area = null;
	
	public ClientHandler(Socket socket, ClientRegistry registry) {
		this.registry = registry;
		this.socket = socket;
	}
	
	
	private void doConnections() throws IOException {
		out = new ObjectOutputStream(socket.getOutputStream());
		in = new ObjectInputStream(socket.getInputStream());
	}
	
	private void serve() throws IOException, ClassNotFoundException {
		while(true) {
			Object obj = in.readObject();
			if(obj instanceof Event) {
				Event event = (Event) obj;
				handleEvent(event);
			}
		}
	}
	
	private void handleEvent(Event event) throws IOException {
		if(event instanceof RegistrationEvent) handleRegistration((RegistrationEvent) event);
		else if(!isRegistred()) throw new IOException();
		System.out.println(event);
	}

	private void handleRegistration(RegistrationEvent event) throws IOException {
		if(isRegistred()) throw new IOException();
		this.clientType = ((RegistrationEvent) event).getClientType();
		this.area = ((RegistrationEvent) event).getArea();
		deviceId = registry.generateId();
	}
	
	private boolean isRegistred() {
		return deviceId != 0;
	}
	
	public synchronized void sendEvent(Event event) throws IOException {
		out.reset();
		out.writeObject(event);
		out.flush();
	}
	
	@Override
	public void run() {
		
		try {	
			doConnections();
			serve();
			
		} catch (IOException | ClassNotFoundException e) {
			e.printStackTrace();
			
		} finally {
			try {
				socket.close();
				
			} catch (IOException e) {
				
				e.printStackTrace();
			}
		}
	}
	
}
