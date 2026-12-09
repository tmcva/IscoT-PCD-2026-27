package iscot.server;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class ClientHandler extends Thread {
	
	private ObjectInputStream in;
	private ObjectOutputStream out;
	private final Socket socket;
	
	public ClientHandler(Socket socket) {
		this.socket = socket;
	}
	
	
}
