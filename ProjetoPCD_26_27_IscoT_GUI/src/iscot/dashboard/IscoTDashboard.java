package iscot.dashboard;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableModel;

import iscot.enums.Type;

public class IscoTDashboard {
    private static final Color NAVY = new Color(22, 44, 71);
    private static final Color BLUE = new Color(23, 85, 172);
    private static final Color MUTED = new Color(75, 96, 116);
    private static final Color BACKGROUND = new Color(242, 246, 250);
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final ProcessManager manager = new ProcessManager(this::log);
    private final JPanel panel = new JPanel(new BorderLayout());
    private final CardLayout cards = new CardLayout();
    private final JPanel devices = new JPanel(cards);
    private final JTextField address = new JTextField("localhost", 14);
    private final JTextField port = new JTextField("8080", 5);
    private final JLabel count = new JLabel();
    private final JLabel status = new JLabel(" ");
    private final JTextArea activity = new JTextArea(4, 30);
    private final JButton add = new JButton("+ Adicionar dispositivo");
    private final JButton load = new JButton("Carregar configuração inicial");
    private final JButton remove = new JButton("Remover selecionado");
    private final JButton stop = new JButton("Terminar todos");
    private final List<Process> rows = new ArrayList<>();
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Dispositivo", "Divisão", "Categoria", "Configuração", "PID"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);
    private boolean busy;
    private boolean closing;
    private boolean closeFailed;

    public IscoTDashboard() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(NAVY);
        header.setBorder(BorderFactory.createEmptyBorder(16, 22, 16, 22));
        JLabel title = new JLabel("IscoT   /   Gestão de clientes");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 21f));
        title.setForeground(Color.WHITE);
        count.setForeground(new Color(144, 233, 215));
        count.setFont(count.getFont().deriveFont(Font.BOLD, 15f));
        header.add(title, BorderLayout.WEST);
        header.add(count, BorderLayout.EAST);
        panel.add(header, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 10));
        body.setBackground(BACKGROUND);
        body.setBorder(BorderFactory.createEmptyBorder(12, 16, 14, 16));
        panel.add(body, BorderLayout.CENTER);
        JPanel controls = new JPanel(new BorderLayout(0, 6));
        controls.setOpaque(false);
        JPanel server = row(FlowLayout.LEFT);
        address.setDisabledTextColor(NAVY);
        port.setDisabledTextColor(NAVY);
        server.add(new JLabel("Servidor"));
        server.add(address);
        server.add(new JLabel("Porto"));
        server.add(port);
        status.setForeground(MUTED);
        server.add(status);
        controls.add(server, BorderLayout.NORTH);

        JPanel actions = row(FlowLayout.LEFT);
        add.setForeground(BLUE);
        add.setFont(add.getFont().deriveFont(Font.BOLD));
        stop.setForeground(new Color(161, 41, 47));
        actions.add(add);
        actions.add(load);
        actions.add(remove);
        actions.add(stop);
        controls.add(actions, BorderLayout.SOUTH);
        body.add(controls, BorderLayout.NORTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.setRowHeight(29);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(226, 232, 240));
        table.setFillsViewportHeight(true);
        table.setSelectionBackground(new Color(210, 230, 255));
        table.setSelectionForeground(NAVY);
        table.getTableHeader().setFont(table.getFont().deriveFont(Font.BOLD));
        table.getTableHeader().setPreferredSize(new Dimension(0, 32));
        table.getTableHeader().setReorderingAllowed(false);
        int[] widths = {290, 130, 130, 160, 90};
        for (int i = 0; i < widths.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        table.setPreferredScrollableViewportSize(new Dimension(860, 290));
        JScrollPane list = new JScrollPane(table);
        list.setColumnHeaderView(table.getTableHeader());
        devices.add(list, "list");

        JPanel empty = new JPanel(new GridLayout(2, 1, 0, 8));
        empty.setBackground(Color.WHITE);
        empty.setBorder(BorderFactory.createLineBorder(table.getGridColor()));
        JLabel titleEmpty = new JLabel("Ainda não há clientes nesta sessão", SwingConstants.CENTER);
        titleEmpty.setVerticalAlignment(SwingConstants.BOTTOM);
        titleEmpty.setFont(titleEmpty.getFont().deriveFont(Font.BOLD, 17f));
        titleEmpty.setForeground(NAVY);
        JLabel hint = new JLabel("Adiciona um dispositivo ou carrega a Sala e o Jardim com 16 clientes.",
                SwingConstants.CENTER);
        hint.setVerticalAlignment(SwingConstants.TOP);
        hint.setForeground(MUTED);
        empty.add(titleEmpty);
        empty.add(hint);
        devices.add(empty, "empty");
        body.add(devices, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout(0, 6));
        footer.setOpaque(false);
        footer.add(new JLabel("Atividade desta sessão"), BorderLayout.NORTH);
        activity.setEditable(false);
        activity.setForeground(NAVY);
        activity.setMargin(new java.awt.Insets(5, 8, 5, 8));
        footer.add(new JScrollPane(activity), BorderLayout.CENTER);
        JLabel note = new JLabel("Fechar o painel termina apenas os clientes lançados aqui. O servidor continua ativo.");
        note.setForeground(MUTED);
        footer.add(note, BorderLayout.SOUTH);
        body.add(footer, BorderLayout.SOUTH);

        table.getSelectionModel().addListSelectionListener(e -> updateControls());
        add.addActionListener(e -> launch(false));
        load.addActionListener(e -> launch(true));
        load.setToolTipText("Completa a Sala e o Jardim sem duplicar os clientes desta sessão.");
        remove.addActionListener(e -> {
            Process selected = selectedProcess();
            if (selected != null) runTask("A remover o dispositivo…", () -> manager.stop(selected));
        });
        stop.addActionListener(e -> {
            int answer = JOptionPane.showConfirmDialog(panel,
                    "Terminar todos os clientes desta sessão e manter o servidor ativo?",
                    "Terminar todos", JOptionPane.YES_NO_OPTION);
            if (answer == JOptionPane.YES_OPTION) runTask("A terminar os clientes…", manager::stopAll);
        });
        refresh();
        append("Inicia o Server separadamente. Depois adiciona um dispositivo ou carrega a Sala e o Jardim.");
    }

    private JPanel row(int alignment) {
        JPanel row = new JPanel(new FlowLayout(alignment, 7, 3));
        row.setOpaque(false);
        return row;
    }

    private void launch(boolean initial) {
        String host = address.getText().trim();
        String number = port.getText().trim();
        try {
            ProcessManager.validateServer(host, number);
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
            return;
        }
        if (initial) {
            runTask("A carregar a Sala e o Jardim…", () -> {
                int started = manager.loadInitialSetup(host, number);
                log("Configuração inicial — novos processos lançados: " + started + ".");
            });
        } else {
            DeviceConfig config = new AddDeviceDialog().showDialog(panel);
            if (config != null) runTask("A iniciar o cliente…", () -> manager.start(config, host, number));
        }
    }

    private Process selectedProcess() {
        int selected = table.getSelectedRow();
        if (selected == -1) return null;
        int index = table.convertRowIndexToModel(selected);
        return index < rows.size() ? rows.get(index) : null;
    }

    private void refresh() {
        Map<Process, DeviceConfig> active = manager.snapshot();
        if (!rows.equals(new ArrayList<>(active.keySet()))) {
            Process selected = selectedProcess();
            model.setRowCount(0);
            rows.clear();
            for (Process p : active.keySet()) {
                DeviceConfig config = active.get(p);
                Type type = config.getKind().getType();
                String category = type == Type.DECIDER ? "Decisor" : type == Type.SENSOR ? "Sensor" : "Atuador";
                rows.add(p);
                model.addRow(new Object[]{config.getKind(), DeviceConfig.areaName(config.getArea()),
                        category, config.getSettings(), p.pid()});
            }
            int index = rows.indexOf(selected);
            if (index >= 0) {
                int view = table.convertRowIndexToView(index);
                table.setRowSelectionInterval(view, view);
            }
        }
        cards.show(devices, rows.isEmpty() ? "empty" : "list");
        count.setText(rows.size() == 1 ? "1 processo ativo" : rows.size() + " processos ativos");
        updateControls();
    }

    private void updateControls() {
        boolean ready = !busy && !closing;
        address.setEnabled(ready && rows.isEmpty());
        port.setEnabled(ready && rows.isEmpty());
        add.setEnabled(ready && !closeFailed);
        load.setEnabled(ready && !closeFailed);
        remove.setEnabled(ready && table.getSelectedRow() >= 0);
        stop.setEnabled(ready && !rows.isEmpty());
        if (closing) status.setText("A fechar os clientes desta sessão…");
        else if (closeFailed) status.setText("Volta a fechar para terminar os processos restantes.");
        else if (!busy) status.setText(rows.isEmpty() ? "Inicia o servidor antes dos clientes." : "Termina os clientes para mudar de servidor.");
    }

    private void log(String message) {
        SwingUtilities.invokeLater(() -> {
            if (closing) return;
            append(message);
            refresh();
        });
    }

    private void append(String message) {
        activity.append(LocalTime.now().format(TIME) + "   " + message + "\n");
        if (activity.getLineCount() > 300) {
            String text = activity.getText();
            activity.replaceRange("", 0, text.indexOf('\n') + 1);
        }
        activity.setCaretPosition(activity.getDocument().getLength());
    }

    private void showError(String message) {
        append(message);
        JOptionPane.showMessageDialog(panel, message, "IscoT", JOptionPane.WARNING_MESSAGE);
    }

    private interface Task {
        void run() throws IOException;
    }

    // Nunca esperar pelo arranque ou encerramento de uma JVM na thread do Swing.
    private void runTask(String description, Task task) {
        if (busy || closing) return;
        busy = true;
        status.setText(description);
        updateControls();
        new Thread(() -> {
            try {
                task.run();
            } catch (IOException | RuntimeException e) {
                SwingUtilities.invokeLater(() -> {
                    if (!closing) showError(e.getMessage());
                });
            } finally {
                SwingUtilities.invokeLater(() -> {
                    busy = false;
                    if (!closing) refresh();
                });
            }
        }, "IscoT-gestao").start();
    }

    private void close(JFrame window) {
        if (closing) return;
        closing = true;
        updateControls();
        new Thread(() -> {
            try {
                manager.close();
                SwingUtilities.invokeLater(window::dispose);
            } catch (RuntimeException e) {
                SwingUtilities.invokeLater(() -> {
                    showError(e.getMessage() + " Volta a fechar para tentar novamente.");
                    closeFailed = true;
                    closing = false;
                    refresh();
                });
            }
        }, "IscoT-fecho").start();
    }

    private void showWindow() {
        JFrame window = new JFrame("IscoT — Gestão de clientes");
        window.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        window.setContentPane(panel);
        window.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                close(window);
            }
        });
        Runtime.getRuntime().addShutdownHook(new Thread(manager::close, "IscoT-saida"));
        window.pack();
        window.setMinimumSize(new Dimension(window.getWidth(), Math.min(490, window.getHeight())));
        int height = window.getGraphicsConfiguration().getBounds().height;
        if (height >= 900) window.setSize(window.getWidth(), window.getHeight() + 180);
        window.setLocation(20, 25);
        window.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                System.err.println("A usar o tema predefinido do Swing.");
            }
            new IscoTDashboard().showWindow();
        });
    }
}
