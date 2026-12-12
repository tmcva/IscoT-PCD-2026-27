package iscot.client.sensors;

import java.awt.BorderLayout;
import java.awt.HeadlessException;
import java.io.IOException;
import java.net.UnknownHostException;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import iscot.client.Sensor;
import iscot.client.gui.SensorControl;
import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.sensor.HumiditySensorEvent;
import iscot.utils.Utils;

public class HumiditySensor extends Sensor {

	/**
	 * 
	 * @param server address and port
	 * @param roomName: string
	 * @throws IOException 
	 * @throws UnknownHostException 
	 * @throws NumberFormatException 
	 * @throws InterruptedException 
	 * @throws HeadlessException 
	 * @throws ClassNotFoundException 
	 */
	
	protected void createGUI(Areas area) {
	    JFrame janela = new JFrame("Humidade em " + area);

	    configureWindow(janela);

	    JPanel painel = new JPanel();
	    painel.setLayout(new BorderLayout());

	    SensorControl sensorControl = new SensorControl(
	        "H", "Humidade - " + area, "%",
	        0, 100, 1, 50,
	        valor -> {
	            HumiditySensorEvent evento =
	                new HumiditySensorEvent(area, valor);

	            publishEvent(evento);
	        }
	    );

	    painel.add(sensorControl, BorderLayout.CENTER);
	    janela.setContentPane(painel);
	    janela.setLocation(600, 400);
	    janela.pack();
	    janela.setVisible(true);
	}
	
	public static void main(String[] args) {

	    if (args.length != 3 || !Utils.isValidPort(args[1]) || !Utils.containsArea(args[2])) {
	        System.err.println("Invalid arguments!");
	        return;
	    }

	    String serverAddr = args[0];
	    int port = Integer.parseInt(args[1]);
	    Areas area = Areas.valueOf(args[2]);

	    HumiditySensor humiditySensor = new HumiditySensor();

	    try {
	        humiditySensor.connectToServer(serverAddr, port);

	        humiditySensor.register(area, Type.SENSOR);

	        SwingUtilities.invokeLater(() -> humiditySensor.createGUI(area));
	    } catch (IOException | ClassNotFoundException e) {
	        e.printStackTrace();
	        try {
	            humiditySensor.disconnect();
	        } catch (IOException e1) {
	            e1.printStackTrace();
	        }
	    }
	}

}
