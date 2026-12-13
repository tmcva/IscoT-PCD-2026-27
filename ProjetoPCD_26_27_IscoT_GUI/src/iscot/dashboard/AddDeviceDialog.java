package iscot.dashboard;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import iscot.enums.Areas;
import iscot.enums.Type;

public class AddDeviceDialog {
    private final JComboBox<String> category = new JComboBox<>(new String[]{"Sensor", "Decisor", "Atuador"});
    private final JComboBox<DeviceKind> device = new JComboBox<>();
    private final JComboBox<String> room = new JComboBox<>();
    private final JComboBox<String> zone = new JComboBox<>(new String[]{"1", "2", "3"});
    private final JTextField value = new JTextField(16);
    private final JTextField duration = new JTextField("10");
    private final JPanel form = new JPanel(new GridLayout(0, 2, 12, 8));
    private final JLabel message = new JLabel(" ");
    private final JPanel content = new JPanel(new BorderLayout(0, 10));

    public AddDeviceDialog() {
        for (Areas area : Areas.values()) room.addItem(DeviceConfig.areaName(area));
        room.setSelectedItem(DeviceConfig.areaName(Areas.LivingRoom));
        content.setBorder(BorderFactory.createEmptyBorder(8, 8, 6, 8));
        content.add(form, BorderLayout.CENTER);
        content.add(message, BorderLayout.SOUTH);

        addRow("Categoria", category);
        addRow("Dispositivo", device);
        addRow("Divisão", room);
        category.addActionListener(e -> updateDevices());
        device.addActionListener(e -> updateFields());
        updateDevices();
    }

    private void addRow(String label, Component field) {
        form.add(new JLabel(label));
        form.add(field);
    }

    private void updateDevices() {
        Type type = Type.SENSOR;
        if (category.getSelectedIndex() == 1) type = Type.DECIDER;
        if (category.getSelectedIndex() == 2) type = Type.ACTUATOR;
        device.removeAllItems();
        for (DeviceKind kind : DeviceKind.values()) {
            if (kind.getType() == type) device.addItem(kind);
        }
    }

    private void updateFields() {
        DeviceKind kind = (DeviceKind) device.getSelectedItem();
        if (kind == null) return;
        // Reservar duas linhas para evitar redimensionar a caixa de diálogo.
        while (form.getComponentCount() > 6) form.remove(6);
        value.setText("");
        message.setText("O cliente será executado num processo independente.");
        switch (kind) {
        case IRRIGATION:
        case GROUND_MOISTURE_SENSOR:
            room.setSelectedItem(DeviceConfig.areaName(Areas.Garden));
            addRow("Zona", zone);
            break;
        case TEMPERATURE_DECIDER:
            value.setText("22");
            addRow("Temperatura alvo (°C)", value);
            message.setText("De 16 a 30 °C, em passos de 0,5 °C.");
            break;
        case LIGHTING_DECIDER:
            value.setText("300");
            addRow("Limite de luz (lux)", value);
            message.setText("De 0 a 1000 lux.");
            break;
        case VENTILATION_DECIDER:
            value.setText("65");
            addRow("Humidade do ar (%)", value);
            message.setText("De 0 a 100 %.");
            break;
        case IRRIGATION_DECIDER:
            room.setSelectedItem(DeviceConfig.areaName(Areas.Garden));
            value.setText("40");
            addRow("Humidade do solo (%)", value);
            addRow("Duração da rega (s)", duration);
            message.setText("O mesmo limite aplica-se a todas as zonas da divisão.");
            break;
        default:
            break;
        }
        while (form.getComponentCount() < 10) addRow(" ", new JLabel(" "));
        form.revalidate();
        form.repaint();
    }

    public DeviceConfig showDialog(Component parent) {
        String[] options = {"Adicionar", "Cancelar"};
        while (JOptionPane.showOptionDialog(parent, content, "Adicionar dispositivo",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE, null, options, options[0]) == 0) {
            DeviceKind kind = (DeviceKind) device.getSelectedItem();
            Areas area = Areas.values()[room.getSelectedIndex()];
            boolean zoned = kind == DeviceKind.GROUND_MOISTURE_SENSOR || kind == DeviceKind.IRRIGATION;
            String field = zoned ? (String) zone.getSelectedItem() : value.getText();
            String seconds = kind == DeviceKind.IRRIGATION_DECIDER ? duration.getText() : "";
            try {
                return new DeviceConfig(kind, area, field, seconds);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(parent, ex.getMessage(), "Verifica os dados", JOptionPane.WARNING_MESSAGE);
            }
        }
        return null;
    }
}
