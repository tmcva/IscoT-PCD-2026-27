package iscot.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

import iscot.server.clientHandlers.ClientHandler;
import iscot.server.clientHandlers.ClientRegistry;
import iscot.server.topics.TopicManager;

public class Server {
	
	private static final int PORTO = 8080;
	private final ClientRegistry registry = new ClientRegistry();
	private final TopicManager topicManager = new TopicManager(registry);
	
	public void startServing() throws IOException {
		
		ServerSocket ss = new ServerSocket(PORTO);
		System.out.println("Servidor iniciado no porto " + PORTO);
		
		try {
			while(true) {
				
				Socket socket = ss.accept();
				
				ClientHandler clientHandler = new ClientHandler(socket, registry, topicManager);
				
				clientHandler.start();	
			}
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
