package iscot.client.actuator;

import java.awt.BorderLayout;

import javax.swing.JFrame;
import javax.swing.JPanel;

import iscot.client.Actuator;
import iscot.client.gui.ACIcon;
import iscot.enums.AirConditioningMode;
import iscot.enums.Areas;
import iscot.events.HighLevelOrderEvent;
import iscot.events.order.AreaTemperatureOrderEvent;

public class AirConditioner extends Actuator {

	@Override
	protected void executeOrder(HighLevelOrderEvent event) {
		// TODO Auto-generated method stub
		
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

            JFrame janela = new JFrame("Ar condicionado em "+area);
            janela.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

            // Criar os componentes gráficos
            JPanel painel=new JPanel();
            painel.setLayout(new BorderLayout());

            ACIcon airConditioner = new ACIcon();

            painel.add(airConditioner,BorderLayout.CENTER);
            janela.setContentPane(painel);
            janela.setLocation(600, 400);
            janela.setMinimumSize(janela.getSize());
            janela.pack();
            janela.setVisible(true);

            Thread.sleep(5000);

            // TODO: receive and handle messages from server

            // Simular a receção de uma ordem
            AreaTemperatureOrderEvent evento =
                    new AreaTemperatureOrderEvent(
                            area,
                            AirConditioningMode.Frio,
                            22.0);

            System.out.println(evento);

            // Aplicar a ordem ao componente gráfico
            airConditioner.setModo(evento.getModo());
            airConditioner.setTemperatura(evento.getTemperatura());
        }
    }

}
