package iscot.client;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.InetAddress;
import java.net.Socket;

import iscot.events.Event;

public abstract class Client {
	
	private ObjectInputStream in;
	private ObjectOutputStream out;
	private Socket socket;
	
	protected void connectToServer(String address, int port) throws IOException {
	    socket = new Socket(address, port);
	    doConnections();
	}
	
	private void doConnections() throws IOException {
		in = new ObjectInputStream(socket.getInputStream());
		out = new ObjectOutputStream(socket.getOutputStream());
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
		
	
}
