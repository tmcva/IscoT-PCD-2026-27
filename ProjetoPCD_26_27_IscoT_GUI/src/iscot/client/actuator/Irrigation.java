package iscot.client.actuator;

import java.awt.BorderLayout;

import javax.swing.JFrame;
import javax.swing.JPanel;

import iscot.client.Actuator;
import iscot.client.gui.IrrigationIcon;
import iscot.enums.Areas;
import iscot.events.HighLevelOrderEvent;
import iscot.events.order.AreaIrrigationOrderEvent;

public class Irrigation extends Actuator {
	private final IrrigationIcon irrigationIcon = new IrrigationIcon();
	private final int zone;
	private boolean ativa = false;
	
	public Irrigation(int zone) {
	    this.zone = zone;
	    irrigationIcon.setZona(zone);
	}
	
	@Override
	protected void executeOrder(HighLevelOrderEvent event) {
	    if (!(event instanceof AreaIrrigationOrderEvent)) throw new IllegalArgumentException("Esperado um AreaIrrigationOrderEvent");
	    AreaIrrigationOrderEvent order = (AreaIrrigationOrderEvent) event;
	    if (order.getZona() != zone) return;
	    boolean novoEstado = order.isAtiva();
	    if (ativa == novoEstado) return;
	    irrigationIcon.setDuracao(order.getDuracao());
	    ativa = novoEstado;
	    irrigationIcon.setAtiva(ativa);
	    if (ativa) {
	        addHistory("Rega ligada durante " + order.getDuracao() + " s");
	    } else {
	        addHistory("Rega desligada");
	    }
	}
	
	@Override
	protected void createGUI(Areas area) {
		// TODO Auto-generated method stub
		
	}
	
    public static void main(String[] args) throws NumberFormatException, InterruptedException {
        if(args.length!=3) {
            System.err.println("Invalid arguments!");
        }
        else {
            // TODO connect to the server

            // TODO register with the server
            Areas area=Areas.valueOf(args[2]);

            JFrame janela = new JFrame("Rega em "+area);
            janela.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

            // Criar os componentes gráficos
            JPanel painel=new JPanel();
            painel.setLayout(new BorderLayout());

            IrrigationIcon irrigation = new IrrigationIcon();

            painel.add(irrigation,BorderLayout.CENTER);
            janela.setContentPane(painel);
            janela.setLocation(600, 400);
            janela.setMinimumSize(janela.getSize());
            janela.pack();
            janela.setVisible(true);

            Thread.sleep(5000);

            // TODO: receive and handle messages from server

            // Simular a receção de uma ordem
            AreaIrrigationOrderEvent evento =
                    new AreaIrrigationOrderEvent(
                            area,
                            true,
                            2,
                            10);

            System.out.println(evento);

            // Aplicar a ordem ao componente gráfico
            irrigation.setZona(evento.getZona());
            irrigation.setDuracao(evento.getDuracao());
            irrigation.setAtiva(evento.isAtiva());
        }
    }

}
