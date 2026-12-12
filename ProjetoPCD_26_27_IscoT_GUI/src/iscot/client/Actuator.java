package iscot.client;

import java.io.IOException;
import javax.swing.JTextArea;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import iscot.events.Event;
import iscot.events.HighLevelOrderEvent;
import iscot.events.delivery.DeliveryEvent;

public abstract class Actuator extends GUIClient {
	private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");

	private JTextArea history;
	
	protected abstract void executeOrder(HighLevelOrderEvent event);
	
	protected void processEvents() throws IOException, ClassNotFoundException {
		while(true) {
			DeliveryEvent deliveryEvent = receiveDelivery();
			Event event = deliveryEvent.getEvent();
			if(!(event instanceof HighLevelOrderEvent)) throw new IOException("Evento diferente de HighLevelOrderEvent");
			HighLevelOrderEvent highLevelOrderEvent = (HighLevelOrderEvent) event;
			executeOrder(highLevelOrderEvent);
			confirmConsumption(deliveryEvent);
		}
	}
	
	protected JScrollPane createHistoryPanel() {
		history = new JTextArea(8, 30);
		history.setEditable(false);
		JScrollPane scrollPane = new JScrollPane(history);
		return scrollPane;
	}
	
	protected void addHistory(String action) {
		String time = LocalTime.now().format(TIME_FORMAT);
	    String message = action + " - " + time + "\n";

	    SwingUtilities.invokeLater(() -> {
	        history.append(message);
	    });
	}
}
