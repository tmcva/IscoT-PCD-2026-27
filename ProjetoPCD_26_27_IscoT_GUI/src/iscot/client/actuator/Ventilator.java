package iscot.client.actuator;

import java.awt.BorderLayout;
import java.io.IOException;
import java.net.UnknownHostException;

import javax.swing.JFrame;
import javax.swing.JPanel;

import iscot.client.Actuator;
import iscot.client.gui.VentilatorIcon;
import iscot.enums.Areas;
import iscot.events.HighLevelOrderEvent;
import iscot.events.order.AreaVentilationOrderEvent;

public class Ventilator extends Actuator {
	
	private final static VentilatorIcon ventilator = new VentilatorIcon();
	/**
	 * 
	 * @param server address and port
	 * @param roomName: string
	 * @throws IOException 
	 * @throws UnknownHostException 
	 * @throws NumberFormatException 
	 * @throws InterruptedException 
	 * @throws ClassNotFoundException 
	 */

	
	@Override
	protected void executeOrder(HighLevelOrderEvent event) {
		if(!(event instanceof AreaVentilationOrderEvent)) throw new IllegalArgumentException();
		AreaVentilationOrderEvent areaVentilationOrderEvent = (AreaVentilationOrderEvent) event;
		ventilator.setLigado(areaVentilationOrderEvent.isLigado());
	}
	
	
	public static void main(String[] args) throws NumberFormatException, UnknownHostException, IOException, InterruptedException, ClassNotFoundException {
		if(args.length!=3) {
			System.err.println("Invalid arguments!");
		}
		else {
			// TODO connect to server
			
			// TODO register with the server
			Areas area=Areas.valueOf(args[2]);
			
			JFrame janela = new JFrame("Ventilador em "+area);
			janela.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

		
			
			// Criar os componentes gráficos
			JPanel painel=new JPanel();
			painel.setLayout(new BorderLayout());
			//VentilatorIcon ventilator = new VentilatorIcon();
			
			painel.add(ventilator,BorderLayout.CENTER);
			janela.setContentPane(painel);
			janela.setLocation(600, 400);
			janela.setMinimumSize(janela.getSize());
			janela.pack();
			janela.setVisible(true);
			
			Thread.sleep(5000);
			//ventilator.setAtivo(true);

			// TODO: receive and handle messages from server
			
			// TODO: for first phase: create an appropriate event hardcoded locally and change the GUI accordingly


			// Simular a receção de uma ordem para ligar
			AreaVentilationOrderEvent evento = new AreaVentilationOrderEvent(area, true);
			
			System.out.println(evento);
			
			// Aplicar a ordem ao componente gráfico
			ventilator.setLigado(evento.isLigado());

		}
	}

}
