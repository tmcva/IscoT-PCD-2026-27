package iscot.client;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.InetAddress;
import java.net.Socket;

public abstract class Client {
	
	private ObjectInputStream in;
	private ObjectOutputStream out;
	private Socket socket;
	
	
	
	
	protected void connectToServer(String address, int port) throws IOException {
	    socket = new Socket(address, port);
	}
	
	private void doConnections() throws IOException {
		in = new ObjectInputStream(socket.getInputStream());
		out = new ObjectOutputStream(socket.getOutputStream());
	}
	
}
