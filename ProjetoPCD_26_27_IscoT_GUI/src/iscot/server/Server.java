package iscot.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class Server {
	
	private static final int PORTO = 8080;
	
	
	public void startServing() throws IOException {
		ServerSocket ss = new ServerSocket(PORTO);
		
		try {
			while(true) {
				
				Socket socket = ss.accept();
				
				ClientHandler clientHandler = new ClientHandler(socket);
				
				clientHandler.start();	
			}
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} finally {
			ss.close();
		}
	}
	
	public static void main(String[] args) {
		
		try {
			new Server().startServing();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
	
}
