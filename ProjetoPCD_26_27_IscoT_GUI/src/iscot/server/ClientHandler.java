package iscot.server;

import java.io.IOException;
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
	
	private void doConnections() throws IOException {
		out = new ObjectOutputStream(socket.getOutputStream());
		in = new ObjectInputStream(socket.getInputStream());
	}
	
	private void serve() throws IOException {

	}
	
	@Override
	public void run() {
		
		try {	
			doConnections();
			serve();
			
		} catch (IOException e) {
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
