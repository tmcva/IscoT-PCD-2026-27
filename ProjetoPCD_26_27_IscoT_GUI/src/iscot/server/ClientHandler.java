package iscot.server;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

import iscot.events.Event;

public class ClientHandler extends Thread {
	
	private ObjectInputStream in;
	private ObjectOutputStream out;
	private final Socket socket;
	private final ClientRegistry registry;
	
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
	
	private void handleEvent(Event event) {
		System.out.println(event);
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
