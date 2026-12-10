package iscot.server.clientHandlers;

import java.util.HashMap;
import java.util.Map;

public class ClientRegistry {

	private final Map<Integer, ClientHandler> clients = new HashMap<>();
	private int nextId = 1;
	
	public synchronized int generateId() {
	    return nextId++;
	}
	
	public synchronized void registerClient(int id, ClientHandler handler) {
		clients.put(id, handler);
	}
	
	public synchronized void unregisterClient(int id) {
		clients.remove(id);
	}
	
	public synchronized ClientHandler getClient(int id) {
		return clients.get(id);
	}
	
}
