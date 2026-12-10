import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

public class SmartHomeSwingUI extends JFrame {
    private final HomeScenario scenario = new HomeScenario();
    private final SmartHomeController homeController = new SmartHomeController();
    private int currentStepIndex = 0;

    private DefaultListModel<Command> commandListModel;
    private JList<Command> commandList;
    private JLabel homeStatusLabel;
    private JPanel roomsContainer;

    private JLabel popularCommandLabel;
    private JTextArea frequencyArea;
    private JLabel roomsStatsLabel;
    private JLabel modifiedDevicesLabel;
    private JLabel avgTempLabel;

    public SmartHomeSwingUI() {
        setTitle("Умный дом — Управление сценариями");
        setSize(980, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initScenario();
        initUI();
        refreshAll();
    }

    private void initScenario() {
        scenario.add(new Command("initHome"));
        scenario.add(new Command("addRoom", "room1", "Гостиная"));
        scenario.add(new Command("addRoom", "room2", "Кухня"));
        scenario.add(new Command("addDevice", "light1", "lamp", "room1"));
        scenario.add(new Command("addDevice", "thermo1", "thermostat", "room1"));
        scenario.add(new Command("addDevice", "light2", "lamp", "room2"));
        scenario.add(new Command("turnOn", "light1"));
        scenario.add(new Command("setTemperature", "thermo1", "22"));
        scenario.add(new Command("turnOff", "light2"));
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));

        // --- ЛЕВАЯ ПАНЕЛЬ: Сценарий и кнопки ---
        JPanel leftPanel = new JPanel(new BorderLayout(5, 5));
        leftPanel.setBorder(new EmptyBorder(10, 10, 10, 5));
        leftPanel.setPreferredSize(new Dimension(330, 0));

        commandListModel = new DefaultListModel<>();
        commandList = new JList<>(commandListModel);
        commandList.setFont(new Font("Consolas", Font.PLAIN, 13));
        commandList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                label.setBorder(new EmptyBorder(3, 5, 3, 5));
                if (index == currentStepIndex) {
                    label.setBackground(new Color(163, 228, 161));
                    label.setForeground(Color.BLACK);
                    label.setBorder(BorderFactory.createCompoundBorder(
                            new LineBorder(new Color(39, 174, 96), 1),
                            new EmptyBorder(2, 4, 2, 4)
                    ));
                }
                return label;
            }
        });

        JPanel listControls = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        JButton upBtn = new JButton("▲");
        JButton downBtn = new JButton("▼");
        JButton delBtn = new JButton("✖");
        JButton addBtn = new JButton("+ Команда");

        upBtn.addActionListener(e -> {
            int idx = commandList.getSelectedIndex();
            if (idx > 0) {
                scenario.moveUp(idx);
                refreshAll();
                commandList.setSelectedIndex(idx - 1);
            }
        });
        downBtn.addActionListener(e -> {
            int idx = commandList.getSelectedIndex();
            if (idx >= 0 && idx < scenario.getCommands().size() - 1) {
                scenario.moveDown(idx);
                refreshAll();
                commandList.setSelectedIndex(idx + 1);
            }
        });
        delBtn.addActionListener(e -> {
            int idx = commandList.getSelectedIndex();
            if (idx >= 0) {
                scenario.remove(idx);
                if (currentStepIndex > idx) currentStepIndex--;
                refreshAll();
            }
        });
        addBtn.addActionListener(e -> showAddCommandDialog());

        listControls.add(upBtn);
        listControls.add(downBtn);
        listControls.add(delBtn);
        listControls.add(addBtn);

        JPanel execControls = new JPanel(new GridLayout(1, 2, 5, 5));
        JButton nextBtn = new JButton("Следующий шаг ▶");
        JButton resetBtn = new JButton("Сброс ↺");

        nextBtn.addActionListener(e -> {
            if (currentStepIndex < scenario.getCommands().size()) {
                homeController.exec(scenario.getCommands().get(currentStepIndex));
                currentStepIndex++;
                refreshAll();
            }
        });
        resetBtn.addActionListener(e -> {
            homeController.reset();
            currentStepIndex = 0;
            refreshAll();
        });

        execControls.add(nextBtn);
        execControls.add(resetBtn);

        leftPanel.add(new JLabel("Сценарий выполнения:"), BorderLayout.NORTH);
        leftPanel.add(new JScrollPane(commandList), BorderLayout.CENTER);

        JPanel bottomLeft = new JPanel(new BorderLayout(5, 8));
        bottomLeft.add(listControls, BorderLayout.NORTH);
        bottomLeft.add(execControls, BorderLayout.SOUTH);
        leftPanel.add(bottomLeft, BorderLayout.SOUTH);

        // --- ЦЕНТРАЛЬНАЯ ПАНЕЛЬ: Состояние дома ---
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBorder(new EmptyBorder(10, 5, 10, 5));

        homeStatusLabel = new JLabel("Не инициализирован", SwingConstants.CENTER);
        homeStatusLabel.setOpaque(true);
        homeStatusLabel.setFont(new Font("Arial", Font.BOLD, 14));
        homeStatusLabel.setBorder(new EmptyBorder(8, 8, 8, 8));

        roomsContainer = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 12));
        centerPanel.add(homeStatusLabel, BorderLayout.NORTH);
        centerPanel.add(new JScrollPane(roomsContainer), BorderLayout.CENTER);

        // --- ПРАВАЯ ПАНЕЛЬ: Статистика ---
        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setBorder(new EmptyBorder(10, 5, 10, 10));
        rightPanel.setPreferredSize(new Dimension(250, 0));

        popularCommandLabel = new JLabel("-");
        roomsStatsLabel = new JLabel("-");
        modifiedDevicesLabel = new JLabel("-");
        avgTempLabel = new JLabel("0.0 °C");
        frequencyArea = new JTextArea(8, 15);
        frequencyArea.setEditable(false);
        frequencyArea.setFont(new Font("Consolas", Font.PLAIN, 12));

        rightPanel.add(new JLabel("<html><b>Популярная команда:</b></html>"));
        rightPanel.add(popularCommandLabel);
        rightPanel.add(Box.createVerticalStrut(12));
        rightPanel.add(new JLabel("<html><b>Комнаты с устройствами:</b></html>"));
        rightPanel.add(roomsStatsLabel);
        rightPanel.add(Box.createVerticalStrut(12));
        rightPanel.add(new JLabel("<html><b>Изменяемые устройства:</b></html>"));
        rightPanel.add(modifiedDevicesLabel);
        rightPanel.add(Box.createVerticalStrut(12));
        rightPanel.add(new JLabel("<html><b>Средняя температура:</b></html>"));
        rightPanel.add(avgTempLabel);
        rightPanel.add(Box.createVerticalStrut(12));
        rightPanel.add(new JLabel("<html><b>Частота команд:</b></html>"));
        rightPanel.add(new JScrollPane(frequencyArea));

        add(leftPanel, BorderLayout.WEST);
        add(centerPanel, BorderLayout.CENTER);
        add(rightPanel, BorderLayout.EAST);
    }

    private void showAddCommandDialog() {
        JComboBox<String> cmdBox = new JComboBox<>(new String[]{
                "initHome", "addRoom", "addDevice", "turnOn", "turnOff", "setTemperature"
        });
        JTextField arg1 = new JTextField();
        JTextField arg2 = new JTextField();
        JTextField arg3 = new JTextField();

        JPanel panel = new JPanel(new GridLayout(4, 2, 5, 5));
        panel.add(new JLabel("Команда:"));
        panel.add(cmdBox);
        panel.add(new JLabel("Параметр 1 (ID):"));
        panel.add(arg1);
        panel.add(new JLabel("Параметр 2 (Тип/Имя/Темп):"));
        panel.add(arg2);
        panel.add(new JLabel("Параметр 3 (RoomID):"));
        panel.add(arg3);

        int result = JOptionPane.showConfirmDialog(this, panel, "Новая команда", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            List<String> args = new ArrayList<>();
            if (!arg1.getText().isBlank()) args.add(arg1.getText().trim());
            if (!arg2.getText().isBlank()) args.add(arg2.getText().trim());
            if (!arg3.getText().isBlank()) args.add(arg3.getText().trim());
            scenario.add(new Command((String) cmdBox.getSelectedItem(), args.toArray(new String[0])));
            refreshAll();
        }
    }

    private void refreshAll() {
        commandListModel.clear();
        for (Command c : scenario.getCommands()) {
            commandListModel.addElement(c);
        }

        String pop = scenario.mostPopularCommand();
        popularCommandLabel.setText(pop != null ? pop : "-");

        String freqs = scenario.getCommandFrequencies().entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .map(e -> e.getKey() + " : " + e.getValue())
                .collect(Collectors.joining("\n"));
        frequencyArea.setText(freqs);

        List<String> rIds = scenario.getUniqueRoomIdsWithDevices();
        roomsStatsLabel.setText(rIds.isEmpty() ? "-" : String.join(", ", rIds));

        List<String> mDevs = scenario.getModifiedDeviceIds();
        modifiedDevicesLabel.setText(mDevs.isEmpty() ? "-" : String.join(", ", mDevs));

        avgTempLabel.setText(String.format("%.1f °C", scenario.getAverageTemperature()));

        if (homeController.isInitialized()) {
            homeStatusLabel.setText("ДОМ ИНИЦИАЛИЗИРОВАН");
            homeStatusLabel.setBackground(new Color(212, 239, 223));
            homeStatusLabel.setForeground(new Color(39, 174, 96));
        } else {
            homeStatusLabel.setText("ДОМ НЕ ИНИЦИАЛИЗИРОВАН");
            homeStatusLabel.setBackground(new Color(250, 219, 216));
            homeStatusLabel.setForeground(new Color(192, 57, 43));
        }

        roomsContainer.removeAll();
        for (Room room : homeController.getRooms()) {
            JPanel roomCard = new JPanel();
            roomCard.setLayout(new BoxLayout(roomCard, BoxLayout.Y_AXIS));
            roomCard.setPreferredSize(new Dimension(210, 220));
            roomCard.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(new Color(189, 195, 199), 1),
                    new EmptyBorder(10, 10, 10, 10)
            ));
            roomCard.setBackground(Color.WHITE);

            JLabel title = new JLabel("<html><b>" + room.getName() + " (" + room.getId() + ")</b></html>");
            roomCard.add(title);
            roomCard.add(Box.createVerticalStrut(10));

            for (Device dev : room.getDevices()) {
                JPanel devPanel = new JPanel(new GridLayout(2, 1));
                devPanel.setMaximumSize(new Dimension(190, 50));
                devPanel.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(Color.LIGHT_GRAY, 1),
                        new EmptyBorder(5, 8, 5, 8)
                ));

                if (dev instanceof Thermostat) {
                    devPanel.setBackground(new Color(214, 234, 248));
                    devPanel.add(new JLabel("<html><b>Термостат (" + dev.getId() + ")</b></html>"));
                    devPanel.add(new JLabel("Температура: " + ((Thermostat) dev).getTemperature() + " °C"));
                } else {
                    devPanel.setBackground(dev.isOn() ? new Color(252, 243, 207) : new Color(234, 237, 237));
                    devPanel.add(new JLabel("<html><b>Лампа (" + dev.getId() + ")</b></html>"));
                    devPanel.add(new JLabel("Статус: " + (dev.isOn() ? "ВКЛЮЧЕНА" : "ВЫКЛЮЧЕНА")));
                }
                roomCard.add(devPanel);
                roomCard.add(Box.createVerticalStrut(6));
            }
            roomsContainer.add(roomCard);
        }
        roomsContainer.revalidate();
        roomsContainer.repaint();
    }
}
