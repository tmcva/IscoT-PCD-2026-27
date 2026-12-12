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
import iscot.events.sensor.TemperatureSensorEvent;
import iscot.utils.Utils;

public class TemperatureSensor extends Sensor {

    @Override
    protected void createGUI(Areas area) {
        JFrame janela = new JFrame("Temperatura em " + area);

        configureWindow(janela);

        JPanel painel = new JPanel();
        painel.setLayout(new BorderLayout());

        SensorControl sensorControl = new SensorControl(
            "T", "Temperatura - " + area, "°C",
            0, 40, 0.5, 22,
            valor -> {
                TemperatureSensorEvent evento = new TemperatureSensorEvent(area, valor);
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

        TemperatureSensor temperatureSensor = new TemperatureSensor();

        try {
            temperatureSensor.connectToServer(serverAddr, port);

            temperatureSensor.register(area, Type.SENSOR);

            SwingUtilities.invokeLater(() -> temperatureSensor.createGUI(area));
            
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
            try {
                temperatureSensor.disconnect();
            } catch (IOException e1) {
                e1.printStackTrace();
            }
        }
    }
}