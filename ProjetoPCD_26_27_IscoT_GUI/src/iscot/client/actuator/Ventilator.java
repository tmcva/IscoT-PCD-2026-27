package iscot.client.actuator;

import java.awt.BorderLayout;
import java.io.IOException;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import iscot.client.Actuator;
import iscot.client.gui.VentilatorIcon;
import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.HighLevelOrderEvent;
import iscot.events.order.AreaVentilationOrderEvent;
import iscot.utils.Utils;

public class Ventilator extends Actuator {
    private final VentilatorIcon ventilatorIcon = new VentilatorIcon();
    private boolean ligado = false;

    @Override
    protected void executeOrder(HighLevelOrderEvent event) {
        if (!(event instanceof AreaVentilationOrderEvent)) throw new IllegalArgumentException("Esperado um AreaVentilationOrderEvent");

        AreaVentilationOrderEvent areaVentilationOrderEvent = (AreaVentilationOrderEvent) event;
        boolean novoEstado = areaVentilationOrderEvent.isLigado();

        if (ligado == novoEstado) return;

        ligado = novoEstado;
        ventilatorIcon.setLigado(ligado);

        if (ligado) {
            addHistory("Ventilador ligado");
        } else {
            addHistory("Ventilador desligado");
        }
    }

    @Override
    protected boolean isOrderFulfilled(HighLevelOrderEvent event) {
        if (!(event instanceof AreaVentilationOrderEvent)) return false;

        AreaVentilationOrderEvent order = (AreaVentilationOrderEvent) event;
        return ligado == order.isLigado();
    }

    @Override
    protected void createGUI(Areas area) {
        JFrame janela = new JFrame("Ventilador em " + area);

        configureWindow(janela);

        JPanel painel = new JPanel();
        painel.setLayout(new BorderLayout());

        painel.add(ventilatorIcon, BorderLayout.CENTER);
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

            Ventilator ventilator = new Ventilator();

            try {
                ventilator.connectToServer(serverAddr, port);

                ventilator.register(area, Type.ACTUATOR);

                ventilator.subscribe(area, AreaVentilationOrderEvent.class);

                SwingUtilities.invokeLater(() -> ventilator.createGUI(area));

                ventilator.processEvents();

            } catch (IOException | ClassNotFoundException | IllegalArgumentException e) {
                e.printStackTrace();
            } finally {
                try {
                    ventilator.disconnect();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}