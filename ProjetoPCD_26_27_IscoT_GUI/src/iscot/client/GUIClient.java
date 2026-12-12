package iscot.client;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;

import javax.swing.JFrame;

import iscot.enums.Areas;

public abstract class GUIClient extends Client { //Para desconectar ao fechar a janela
	
	protected abstract void createGUI(Areas area);
	
	protected void configureWindow(JFrame janela) {
	    janela.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

	    janela.addWindowListener(new WindowAdapter() {

	        @Override
	        public void windowClosed(WindowEvent e) {
	            try {
	                disconnect();
	            } catch (IOException ex) {
	                ex.printStackTrace();
	            }
	        }
	    });
	}
}
