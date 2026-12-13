package iscot.client.actuator;

import java.awt.BorderLayout;
import java.io.IOException;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import iscot.client.Actuator;
import iscot.client.gui.LightIcon;
import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.HighLevelOrderEvent;
import iscot.events.order.AreaLightingOrderEvent;
import iscot.utils.Utils;

public class Light extends Actuator {
    private final LightIcon lightIcon = new LightIcon();
    private boolean ligada = false;

    @Override
    protected void executeOrder(HighLevelOrderEvent event) {
        if (!(event instanceof AreaLightingOrderEvent)) throw new IllegalArgumentException("Esperado um AreaLightingOrderEvent");

        AreaLightingOrderEvent areaLightingOrderEvent = (AreaLightingOrderEvent) event;
        boolean novoEstado = areaLightingOrderEvent.isLigada();

        if (ligada == novoEstado) return;

        ligada = novoEstado;
        lightIcon.setLigada(ligada);

        if (ligada) {
            addHistory("Lâmpada ligada");
        } else {
            addHistory("Lâmpada desligada");
        }
    }

    @Override
    protected boolean isOrderFulfilled(HighLevelOrderEvent event) {
        if (!(event instanceof AreaLightingOrderEvent)) return false;

        AreaLightingOrderEvent order = (AreaLightingOrderEvent) event;
        return ligada == order.isLigada();
    }

    @Override
    protected void createGUI(Areas area) {
        JFrame janela = new JFrame("Luz em " + area);

        configureWindow(janela);

        JPanel painel = new JPanel();
        painel.setLayout(new BorderLayout());

        painel.add(lightIcon, BorderLayout.CENTER);
        painel.add(createHistoryPanel(), BorderLayout.SOUTH);

        janela.setContentPane(painel);
        janela.setLocation(600, 400);
        janela.pack();
        janela.setVisible(true);
    }

    public static void main(String[] args) {
        if (args.length != 3 || !Utils.isValidPort(args[1]) || !Utils.containsArea(args[2])) {
            System.err.println("Invalid arguments!");
        } else {
            String serverAddr = args[0];
            int port = Integer.parseInt(args[1]);
            Areas area = Areas.valueOf(args[2]);

            Light light = new Light();

            try {
                light.connectToServer(serverAddr, port);

                light.register(area, Type.ACTUATOR);

                light.subscribe(area, AreaLightingOrderEvent.class);

                SwingUtilities.invokeLater(() -> light.createGUI(area));

                light.processEvents();

            } catch (IOException | ClassNotFoundException | IllegalArgumentException e) {
                e.printStackTrace();
            } finally {
                try {
                    light.disconnect();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}