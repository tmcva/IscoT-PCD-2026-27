package iscot.client.sensors;

import java.awt.BorderLayout;
import java.io.IOException;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import iscot.client.Sensor;
import iscot.client.gui.SensorControl;
import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.sensor.GroundMoistureSensorEvent;
import iscot.utils.Utils;

public class GroundMoistureSensor extends Sensor {
	private final int zone;

	public GroundMoistureSensor(int zone) {
	    this.zone = zone;
	}
	
	@Override
	protected void createGUI(Areas area) {
	    JFrame janela = new JFrame("Humidade do solo em " + area + " - Zona " + zone);

	    configureWindow(janela);

	    JPanel painel = new JPanel();
	    painel.setLayout(new BorderLayout());

	    SensorControl sensorControl = new SensorControl(
	        "S", "Humidade do solo - " + area, "%",
	        0, 100, 1, 50,
	        valor -> {
	            GroundMoistureSensorEvent evento = new GroundMoistureSensorEvent(area, valor, zone);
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

	    if (args.length != 4 || !Utils.isValidPort(args[1]) || !Utils.containsArea(args[2]) || !Utils.isValidZone(args[3])) {
	        System.err.println("Invalid arguments!");
	        return;
	    }

	    String serverAddr = args[0];
	    int port = Integer.parseInt(args[1]);
	    Areas area = Areas.valueOf(args[2]);
	    int zone = Integer.parseInt(args[3]);

	    GroundMoistureSensor groundMoistureSensor = new GroundMoistureSensor(zone);

	    try {
	        groundMoistureSensor.connectToServer(serverAddr, port);

	        groundMoistureSensor.register(area, Type.SENSOR);

	        SwingUtilities.invokeLater(() -> groundMoistureSensor.createGUI(area));
	    } catch (IOException | ClassNotFoundException e) {
	        e.printStackTrace();
	        try {
	            groundMoistureSensor.disconnect();
	        } catch (IOException e1) {
	            e1.printStackTrace();
	        }
	    }
	}

}