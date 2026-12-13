package iscot.client.actuator;

import java.awt.BorderLayout;
import java.io.IOException;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import iscot.client.Actuator;
import iscot.client.gui.ACIcon;
import iscot.enums.AirConditioningMode;
import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.HighLevelOrderEvent;
import iscot.events.order.AreaTemperatureOrderEvent;
import iscot.events.order.AreaVentilationOrderEvent;
import iscot.utils.Utils;

public class AirConditioner extends Actuator {
    private final ACIcon acIcon = new ACIcon();
    private final JLabel modeLabel = new JLabel("Desligado", JLabel.CENTER);

    private AirConditioningMode temperatureMode = AirConditioningMode.Desligado;
    private boolean ventilationRequested = false;
    private AirConditioningMode currentMode = AirConditioningMode.Desligado;

    private AirConditioningMode determineMode() {
        if (temperatureMode != AirConditioningMode.Desligado) return temperatureMode;
        if (ventilationRequested) return AirConditioningMode.Ventilação;
        return AirConditioningMode.Desligado;
    }

    @Override
    protected void executeOrder(HighLevelOrderEvent event) {
        if (event instanceof AreaTemperatureOrderEvent) {
            AreaTemperatureOrderEvent order = (AreaTemperatureOrderEvent) event;
            AirConditioningMode mode = order.getModo();
            double target = order.getTemperatura();

            if (mode == null || mode == AirConditioningMode.Ventilação)
                throw new IllegalArgumentException("Modo inválido para uma ordem de temperatura");

            if (!Utils.isValidTemperature(target)) throw new IllegalArgumentException("Temperatura alvo inválida");

            temperatureMode = mode;

            SwingUtilities.invokeLater(() -> {
                acIcon.setTemperatura(target);
                acIcon.repaint();
            });

        } else if (event instanceof AreaVentilationOrderEvent) {
            AreaVentilationOrderEvent order = (AreaVentilationOrderEvent) event;
            ventilationRequested = order.isLigado();

        } else {
            throw new IllegalArgumentException("Esperada uma ordem de temperatura ou ventilação");
        }

        AirConditioningMode newMode = determineMode();

        if (newMode == currentMode) return;

        currentMode = newMode;

        SwingUtilities.invokeLater(() -> {
            acIcon.setModo(newMode);
            modeLabel.setText(newMode.toString());
        });

        addHistory("Ar condicionado - " + newMode);
    }

    @Override
    protected boolean isOrderFulfilled(HighLevelOrderEvent event) {
        if (event instanceof AreaTemperatureOrderEvent) {
            AreaTemperatureOrderEvent order = (AreaTemperatureOrderEvent) event;

            if (order.getModo() == AirConditioningMode.Desligado) {
                return currentMode == AirConditioningMode.Desligado
                        || currentMode == AirConditioningMode.Ventilação;
            }

            return currentMode == order.getModo();
        }

        if (event instanceof AreaVentilationOrderEvent) {
            AreaVentilationOrderEvent order = (AreaVentilationOrderEvent) event;

            boolean ventilating = currentMode == AirConditioningMode.Ventilação;

            return ventilating == order.isLigado();
        }

        return false;
    }

    @Override
    protected void createGUI(Areas area) {
        JFrame janela = new JFrame("Ar condicionado em " + area);
        configureWindow(janela);

        JPanel painel = new JPanel();
        painel.setLayout(new BorderLayout());

        painel.add(modeLabel, BorderLayout.NORTH);
        painel.add(acIcon, BorderLayout.CENTER);
        painel.add(createHistoryPanel(), BorderLayout.SOUTH);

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

        AirConditioner airConditioner = new AirConditioner();

        try {
            airConditioner.connectToServer(serverAddr, port);

            airConditioner.register(area, Type.ACTUATOR);

            airConditioner.subscribe(area, AreaTemperatureOrderEvent.class);
            airConditioner.subscribe(area, AreaVentilationOrderEvent.class);

            SwingUtilities.invokeLater(() -> airConditioner.createGUI(area));

            airConditioner.processEvents();

        } catch (IOException | ClassNotFoundException | IllegalArgumentException e) {
            e.printStackTrace();
        } finally {
            try {
                airConditioner.disconnect();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}