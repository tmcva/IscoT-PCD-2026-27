package iscot.server;

public class ClientRegistry {

	private int nextId = 1;
	
	public synchronized int generateId() {
	    return nextId++;
	}
	
}
