package AquaMonitor;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Random;

public class Client extends JFrame {

    private static final String HOST = "localhost";
    private static final int PORT = 5000;

    private Socket socket;
    private PrintWriter output;
    private BufferedReader input;

    private final Random random = new Random();

    private String tankId = "TANK-01";
    private int waterLevel = 50;
    private boolean connected = false;

    private JLabel connectionLabel;
    private JLabel tankLabel;
    private JLabel percentageLabel;
    private JLabel statusLabel;
    private JLabel messageLabel;

    private JButton connectButton;
    private JButton startButton;
    private JButton stopButton;

    private TankGauge gauge;
    private Timer simulationTimer;

    private final Color background = new Color(12, 22, 40);
    private final Color panelColor = new Color(23, 38, 61);
    private final Color cyan = new Color(42, 205, 225);
    private final Color green = new Color(46, 204, 113);
    private final Color red = new Color(255, 90, 90);
    private final Color orange = new Color(255, 170, 55);

    public Client() {

        setTitle("AquaMonitor - Water Tank Monitoring");
        setSize(760, 610);
        setMinimumSize(new Dimension(680, 560));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        createInterface();

        simulationTimer = new Timer(2000, e -> sendReading());

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                disconnect();
            }
        });
    }

    private void createInterface() {

        JPanel main = new JPanel(new BorderLayout(15, 15));
        main.setBackground(background);
        main.setBorder(new EmptyBorder(22, 25, 22, 25));
        setContentPane(main);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel title = new JLabel("AQUAMONITOR");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 27));

        JLabel subtitle = new JLabel(
                "SMART WATER TANK MONITORING SYSTEM");
        subtitle.setForeground(cyan);

        JPanel heading = new JPanel();
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.setOpaque(false);
        heading.add(title);
        heading.add(Box.createVerticalStrut(5));
        heading.add(subtitle);

        connectionLabel = new JLabel("● DISCONNECTED");
        connectionLabel.setForeground(red);
        connectionLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));

        header.add(heading, BorderLayout.WEST);
        header.add(connectionLabel, BorderLayout.EAST);

        main.add(header, BorderLayout.NORTH);

        JPanel center = new JPanel(new GridLayout(1, 2, 18, 0));
        center.setOpaque(false);

        JPanel gaugeCard = createCard();
        gaugeCard.setLayout(new BorderLayout(5, 12));

        JLabel gaugeTitle = new JLabel("LIVE WATER LEVEL");
        gaugeTitle.setForeground(Color.WHITE);
        gaugeTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        gaugeTitle.setHorizontalAlignment(SwingConstants.CENTER);

        gauge = new TankGauge();

        percentageLabel = new JLabel("50%");
        percentageLabel.setForeground(cyan);
        percentageLabel.setFont(new Font("Segoe UI", Font.BOLD, 35));
        percentageLabel.setHorizontalAlignment(SwingConstants.CENTER);

        gaugeCard.add(gaugeTitle, BorderLayout.NORTH);
        gaugeCard.add(gauge, BorderLayout.CENTER);
        gaugeCard.add(percentageLabel, BorderLayout.SOUTH);

        JPanel detailsCard = createCard();
        detailsCard.setLayout(new BoxLayout(detailsCard, BoxLayout.Y_AXIS));

        JLabel detailsTitle = new JLabel("TANK INFORMATION");
        detailsTitle.setForeground(Color.WHITE);
        detailsTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));

        tankLabel = createDetailLabel("Tank ID: " + tankId);
        statusLabel = createDetailLabel("Status: NORMAL");

        detailsCard.add(detailsTitle);
        detailsCard.add(Box.createVerticalStrut(28));
        detailsCard.add(tankLabel);
        detailsCard.add(Box.createVerticalStrut(22));
        detailsCard.add(statusLabel);
        detailsCard.add(Box.createVerticalStrut(22));
        detailsCard.add(createDetailLabel("Protocol: TCP"));
        detailsCard.add(Box.createVerticalStrut(22));
        detailsCard.add(createDetailLabel("Server Port: 5000"));
        detailsCard.add(Box.createVerticalStrut(22));
        detailsCard.add(createDetailLabel("LOW < 25% | HIGH > 85%"));

        center.add(gaugeCard);
        center.add(detailsCard);

        main.add(center, BorderLayout.CENTER);

        JPanel bottom = new JPanel();
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.setOpaque(false);

        JPanel controls = new JPanel(new FlowLayout(
                FlowLayout.CENTER, 12, 8));
        controls.setOpaque(false);

        connectButton = createButton("CONNECT", cyan);
        startButton = createButton("START MONITORING", green);
        stopButton = createButton("STOP", red);

        startButton.setEnabled(false);
        stopButton.setEnabled(false);

        connectButton.addActionListener(e -> connectToServer());
        startButton.addActionListener(e -> startMonitoring());
        stopButton.addActionListener(e -> stopMonitoring());

        controls.add(connectButton);
        controls.add(startButton);
        controls.add(stopButton);

        messageLabel = new JLabel(
                "Connect to the server to begin monitoring.");
        messageLabel.setForeground(new Color(180, 195, 215));
        messageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        bottom.add(controls);
        bottom.add(Box.createVerticalStrut(10));
        bottom.add(messageLabel);

        main.add(bottom, BorderLayout.SOUTH);
    }

    private JPanel createCard() {

        JPanel panel = new JPanel();
        panel.setBackground(panelColor);
        panel.setBorder(new EmptyBorder(20, 18, 20, 18));
        return panel;
    }

    private JLabel createDetailLabel(String text) {

        JLabel label = new JLabel(text);
        label.setForeground(new Color(205, 220, 238));
        label.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        return label;
    }

    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 11));
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(12, 17, 12, 17));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private void connectToServer() {

        String enteredId = JOptionPane.showInputDialog(
                this, "Enter Water Tank ID:", "TANK-01");

        if (enteredId == null) return;

        enteredId = enteredId.trim();

        if (enteredId.isEmpty() || enteredId.contains("|")) {
            JOptionPane.showMessageDialog(this, "Enter a valid Tank ID.");
            return;
        }

        tankId = enteredId;

        try {

            socket = new Socket(HOST, PORT);

            output = new PrintWriter(socket.getOutputStream(), true);

            input = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));

            connected = true;

            tankLabel.setText("Tank ID: " + tankId);
            connectionLabel.setText("● CONNECTED");
            connectionLabel.setForeground(green);

            messageLabel.setText("Connected successfully!");

            connectButton.setEnabled(false);
            startButton.setEnabled(true);

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not connect. Start Server.java first.\n"
                    + e.getMessage(),
                    "Connection Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void startMonitoring() {

        if (!connected) return;

        simulationTimer.start();

        startButton.setEnabled(false);
        stopButton.setEnabled(true);

        messageLabel.setText("Live monitoring is active.");
    }

    private void stopMonitoring() {

        simulationTimer.stop();

        startButton.setEnabled(connected);
        stopButton.setEnabled(false);

        messageLabel.setText("Monitoring paused.");
    }

    private void sendReading() {

        try {

            int change = random.nextInt(19) - 8;
            waterLevel += change;

            waterLevel = Math.max(5, Math.min(100, waterLevel));

            output.println(tankId + "|" + waterLevel);

            String response = input.readLine();

            if (response == null) {
                throw new Exception("Server disconnected.");
            }

            String[] parts = response.split("\\|");

            if (parts.length == 3 && parts[0].equals("STATUS")) {

                String status = parts[1];
                int level = Integer.parseInt(parts[2]);

                updateDashboard(level, status);
            } else {
                messageLabel.setText("Server: " + response);
            }

        } catch (Exception e) {

            stopMonitoring();
            disconnect();

            messageLabel.setText("Connection lost. Please reconnect.");
        }
    }

    private void updateDashboard(int level, String status) {

        waterLevel = level;

        percentageLabel.setText(level + "%");
        gauge.setLevel(level);
        statusLabel.setText("Status: " + status);

        if (status.equals("LOW")) {
            statusLabel.setForeground(red);
            percentageLabel.setForeground(red);
            messageLabel.setText("LOW WATER LEVEL - Attention required!");
        } else if (status.equals("HIGH")) {
            statusLabel.setForeground(orange);
            percentageLabel.setForeground(orange);
            messageLabel.setText("HIGH WATER LEVEL - Tank almost full!");
        } else {
            statusLabel.setForeground(green);
            percentageLabel.setForeground(cyan);
            messageLabel.setText("Water level is NORMAL.");
        }
    }

    private void disconnect() {

        connected = false;

        if (simulationTimer != null) {
            simulationTimer.stop();
        }

        try {
            if (socket != null) socket.close();
        } catch (Exception ignored) {
        }

        if (connectionLabel != null) {
            connectionLabel.setText("● DISCONNECTED");
            connectionLabel.setForeground(red);
        }

        if (connectButton != null) connectButton.setEnabled(true);
        if (startButton != null) startButton.setEnabled(false);
        if (stopButton != null) stopButton.setEnabled(false);
    }

    private class TankGauge extends JPanel {

        private int level = 50;

        TankGauge() {
            setOpaque(false);
            setPreferredSize(new Dimension(240, 280));
        }

        void setLevel(int level) {
            this.level = level;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {

            super.paintComponent(graphics);

            Graphics2D g = (Graphics2D) graphics.create();

            g.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            int width = 125;
            int height = 205;

            int x = (getWidth() - width) / 2;
            int y = 20;

            g.setColor(new Color(42, 59, 82));
            g.fillRoundRect(x, y, width, height, 25, 25);

            int waterHeight = height * level / 100;
            int waterY = y + height - waterHeight;

            Color waterColor = level < 25 ? red
                    : level > 85 ? orange : cyan;

            g.setColor(waterColor);

            g.fill(new RoundRectangle2D.Double(
                    x + 5, waterY, width - 10,
                    waterHeight, 18, 18));

            g.setColor(new Color(220, 240, 255));
            g.setStroke(new BasicStroke(4));
            g.drawRoundRect(x, y, width, height, 25, 25);

            g.setStroke(new BasicStroke(
                    1.5f, BasicStroke.CAP_BUTT,
                    BasicStroke.JOIN_ROUND, 0,
                    new float[]{5}, 0));

            g.setColor(red);
            int lowY = y + height - height * 25 / 100;
            g.drawLine(x - 10, lowY, x + width + 10, lowY);

            g.setColor(orange);
            int highY = y + height - height * 85 / 100;
            g.drawLine(x - 10, highY, x + width + 10, highY);

            g.dispose();
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            try {
                UIManager.setLookAndFeel(
                        UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }

            new Client().setVisible(true);
        });
    }
}
