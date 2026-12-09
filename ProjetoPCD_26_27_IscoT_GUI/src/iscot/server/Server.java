package iscot.server;

import java.io.IOException;

public class Server {
	
	private static final int PORTO = 8080;
	
	
	public void startServing() throws IOException {
		
	}
	
	public static void main() {
		
		try {
			new Server().startServing();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
	
}
