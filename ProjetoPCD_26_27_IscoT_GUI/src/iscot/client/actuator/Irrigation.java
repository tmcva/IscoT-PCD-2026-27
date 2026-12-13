package iscot.client.actuator;

import java.awt.BorderLayout;
import java.io.IOException;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import iscot.client.Actuator;
import iscot.client.gui.IrrigationIcon;
import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.HighLevelOrderEvent;
import iscot.events.order.AreaIrrigationOrderEvent;
import iscot.utils.Utils;

public class Irrigation extends Actuator {
    private final IrrigationIcon irrigationIcon = new IrrigationIcon();
    private final int zone;
    private boolean ativa = false;
    private Thread irrigationTimer;

    public Irrigation(int zone) {
        this.zone = zone;
        irrigationIcon.setZona(zone);
        irrigationIcon.setDuracao(0);
    }

    private synchronized void startIrrigationTimer(int duration) {
        irrigationTimer = new Thread(() -> {
            try {
                Thread.sleep(duration * 1000L);
            } catch (InterruptedException e) {
                return;
            }

            synchronized (this) {
                // Um temporizador antigo não pode desligar uma nova rega.
                if (Thread.currentThread() != irrigationTimer) return;

                irrigationTimer = null;
                stopIrrigation();
            }
        });

        irrigationTimer.start();
    }

    private synchronized void cancelIrrigationTimer() {
        if (irrigationTimer == null) return;

        irrigationTimer.interrupt();
        irrigationTimer = null;
    }

    private synchronized void stopIrrigation() {
        if (!ativa) return;

        cancelIrrigationTimer();
        ativa = false;

        SwingUtilities.invokeLater(() -> irrigationIcon.setDuracao(0));
        irrigationIcon.setAtiva(false);

        addHistory("Rega desligada");
    }

    @Override
    protected synchronized void executeOrder(HighLevelOrderEvent event) {
        if (!(event instanceof AreaIrrigationOrderEvent)) throw new IllegalArgumentException("Esperado um AreaIrrigationOrderEvent");

        AreaIrrigationOrderEvent order = (AreaIrrigationOrderEvent) event;

        if (!Utils.isValidZone(String.valueOf(order.getZona()))) throw new IllegalArgumentException("Zona inválida");

        if (order.getZona() != zone) return;

        int duration = order.getDuracao();

        if (order.isAtiva() && duration <= 0) throw new IllegalArgumentException("A duração da rega deve ser positiva");

        if (ativa == order.isAtiva()) return;

        if (!order.isAtiva()) {
            stopIrrigation();
            return;
        }

        ativa = true;

        SwingUtilities.invokeLater(() -> irrigationIcon.setDuracao(duration));
        irrigationIcon.setAtiva(true);

        addHistory("Rega ligada (duração prevista de " + duration + " s)");

        startIrrigationTimer(duration);
    }

    @Override
    protected synchronized boolean isOrderFulfilled(HighLevelOrderEvent event) {
        if (!(event instanceof AreaIrrigationOrderEvent)) return false;

        AreaIrrigationOrderEvent order = (AreaIrrigationOrderEvent) event;

        // Ignorar uma ordem de outra zona faz parte do processamento correto.
        if (order.getZona() != zone) return true;

        return ativa == order.isAtiva();
    }

    @Override
    protected void createGUI(Areas area) {
        JFrame janela = new JFrame("Rega em " + area + " - Zona " + zone);
        configureWindow(janela);

        JPanel painel = new JPanel();
        painel.setLayout(new BorderLayout());

        painel.add(irrigationIcon, BorderLayout.CENTER);
        painel.add(createHistoryPanel(), BorderLayout.SOUTH);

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

        Irrigation irrigation = new Irrigation(zone);

        try {
            irrigation.connectToServer(serverAddr, port);

            irrigation.register(area, Type.ACTUATOR);

            irrigation.subscribe(area, AreaIrrigationOrderEvent.class);

            SwingUtilities.invokeLater(() -> irrigation.createGUI(area));

            irrigation.processEvents();

        } catch (IOException | ClassNotFoundException | IllegalArgumentException e) {
            e.printStackTrace();
        } finally {
            irrigation.stopIrrigation();

            try {
                irrigation.disconnect();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}