package CarWashSimulation;

import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.Map.Entry;
import java.util.AbstractMap.SimpleEntry;

class Semaphore {
    protected int value;
    protected Semaphore(int initial) { value = initial; }
    public synchronized void decrement() {
        value--;
        if (value < 0)
            try { wait(); } catch (InterruptedException ignored) {}
    }
    public synchronized void increment() {
        value++;
        if (value <= 0)
            notify();
    }
    public synchronized int getValue() { return value; }
}

// Producer
class Car implements Runnable {
    String carName;
    Semaphore empty, full, pumps, mutex;
    Queue<Entry<String, Boolean>> waitingQueue;
    JTextArea outputArea;

    public Car(String carName, Semaphore empty, Semaphore full, Semaphore pumps, Semaphore mutex,
               Queue<Entry<String, Boolean>> waitingQueue, JTextArea outputArea) {
        this.carName = carName;
        this.empty = empty;
        this.full = full;
        this.pumps = pumps;
        this.mutex = mutex;
        this.waitingQueue = waitingQueue;
        this.outputArea = outputArea;
    }

    private void log(String msg) {
        SwingUtilities.invokeLater(() -> outputArea.append(msg + "\n"));
        try { Thread.sleep(300); } catch (InterruptedException ignored) {}
    }

    public void run() {
        empty.decrement();
        mutex.decrement();
        try {
            if (carName != null) {
                log(carName + " arrived");
                boolean waiting = pumps.getValue() <= waitingQueue.size();
                waitingQueue.add(new SimpleEntry<>(carName, !waiting));
            }
        } finally { mutex.increment(); }
        full.increment();
    }
}

// Consumer
class Pump implements Runnable {
    Semaphore empty, full, pumps, mutex;
    Queue<Entry<String, Boolean>> waitingQueue;
    JTextArea outputArea;
    JPanel[] pumpPanels;

    public Pump(Semaphore empty, Semaphore full, Semaphore pumps, Semaphore mutex,
                Queue<Entry<String, Boolean>> waitingQueue, JTextArea outputArea, JPanel[] pumpPanels) {
        this.empty = empty;
        this.full = full;
        this.pumps = pumps;
        this.mutex = mutex;
        this.waitingQueue = waitingQueue;
        this.outputArea = outputArea;
        this.pumpPanels = pumpPanels;
    }

    private void log(String msg) {
        SwingUtilities.invokeLater(() -> outputArea.append(msg + "\n"));
        try { Thread.sleep(300); } catch (InterruptedException ignored) {}
    }

    private void setPumpStatus(int pumpId, String car, boolean busy) {
        SwingUtilities.invokeLater(() -> {
            JPanel p = pumpPanels[pumpId];
            JLabel label = (JLabel) p.getComponent(0);
            if (busy) {
                p.setBackground(new Color(178, 34, 34));
                label.setText("Pump " + (pumpId + 1) + " → Car " + car);
            } else {
                p.setBackground(new Color(0, 128, 0));
                label.setText("Pump " + (pumpId + 1) + " (Free)");
            }
        });
    }

    public void run() {
        int pumpId = Integer.parseInt(Thread.currentThread().getName()) - 1;

        while (true) {
            try {
                full.decrement();
                mutex.decrement();
                pumps.decrement();

                Entry<String, Boolean> pair = waitingQueue.poll();

                mutex.increment();
                empty.increment();

                if (pair == null) {
                    log("Pump " + (pumpId + 1) + " is shutting down.");
                    break;
                }

                String carName = pair.getKey();
                Random rnd = new Random();
                setPumpStatus(pumpId, carName, true);
                log("Pump " + (pumpId + 1) + ": Car " + carName + " Occupied");
                Thread.sleep(500 + rnd.nextInt(500));
                log("Pump " + (pumpId + 1) + ": Car " + carName + " begins service");
                Thread.sleep(1000 + rnd.nextInt(1000));

                log("Pump " + (pumpId + 1) + ": Car " + carName + " finishes service");
                Thread.sleep(400 + rnd.nextInt(500));

                log("Pump " + (pumpId + 1) + ": Bay " + (pumpId + 1) + " is now free");
                setPumpStatus(pumpId, carName, false);

                Thread.sleep(700 + rnd.nextInt(1000));

            } catch (InterruptedException e) {
                log("Error: " + e.getMessage());
            } finally {
                pumps.increment();
            }
        }
    }
}

// GUI
class ServiceStationGUI extends JFrame {

    private final JTextField txtQueueSize = new JTextField(5);
    private final JTextField txtPumps = new JTextField(5);
    private final JTextField txtCars = new JTextField(30);
    private final JTextArea outputArea = new JTextArea(20, 50);
    private final JButton startButton = new JButton("Start Simulation");
    private final JPanel pumpPanelContainer = new JPanel();

    public ServiceStationGUI() {
        super("🚗 Car Wash Simulation ");

        Color bgColor = new Color(30, 30, 30);
        Color panelColor = new Color(45, 45, 45);
        Color textColor = new Color(220, 220, 220);
        Color accentColor = new Color(0, 153, 204);

        getContentPane().setBackground(bgColor);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        outputArea.setEditable(false);
        outputArea.setBackground(panelColor);
        outputArea.setForeground(textColor);
        outputArea.setBorder(BorderFactory.createLineBorder(accentColor));

        // Inputs Panel
        JPanel inputPanel = new JPanel(new GridLayout(4, 5, 10, 10));
        inputPanel.setBackground(panelColor);
        inputPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(accentColor), "Simulation Settings", 0, 0, null, textColor));

        JLabel lblQueue = new JLabel("Waiting area capacity:");
        JLabel lblPumps = new JLabel("Number of pumps:");
        JLabel lblCars = new JLabel("Cars (space-separated):");

        for (JLabel lbl : new JLabel[]{lblQueue, lblPumps, lblCars}) {
            lbl.setForeground(textColor);
        }

        txtQueueSize.setBackground(bgColor);
        txtQueueSize.setForeground(textColor);
        txtPumps.setBackground(bgColor);
        txtPumps.setForeground(textColor);
        txtCars.setBackground(bgColor);
        txtCars.setForeground(textColor);

        startButton.setBackground(accentColor);
        startButton.setForeground(Color.WHITE);
        startButton.setFocusPainted(false);
        startButton.setBorder(BorderFactory.createLineBorder(Color.WHITE, 1));
        startButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        inputPanel.add(lblQueue); inputPanel.add(txtQueueSize);
        inputPanel.add(lblPumps); inputPanel.add(txtPumps);
        inputPanel.add(lblCars);  inputPanel.add(txtCars);
        inputPanel.add(startButton);

        pumpPanelContainer.setLayout(new FlowLayout());
        pumpPanelContainer.setBackground(bgColor);
        pumpPanelContainer.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(accentColor), "Pump Status", 0, 0, null, textColor));

        add(inputPanel, BorderLayout.NORTH);
        add(new JScrollPane(outputArea), BorderLayout.CENTER);
        add(pumpPanelContainer, BorderLayout.SOUTH);

        startButton.addActionListener(e -> startSimulation());
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void startSimulation() {
        outputArea.setText("");
        pumpPanelContainer.removeAll();

        new Thread(() -> {
            try {
                int queueSize = Integer.parseInt(txtQueueSize.getText().trim());
                int numberOfPumps = Integer.parseInt(txtPumps.getText().trim());
                String[] carNames = txtCars.getText().trim().split(" ");

                JPanel[] pumpBoxes = new JPanel[numberOfPumps];
                for (int i = 0; i < numberOfPumps; i++) {
                    JPanel panel = new JPanel();
                    panel.setPreferredSize(new Dimension(120, 60));
                    panel.setBackground(new Color(0, 128, 0));
                    JLabel label = new JLabel("Pump " + (i + 1) + " (Free)");
                    label.setForeground(Color.WHITE);
                    panel.add(label);
                    panel.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
                    pumpBoxes[i] = panel;
                }

                SwingUtilities.invokeLater(() -> {
                    for (JPanel p : pumpBoxes) pumpPanelContainer.add(p);
                    pumpPanelContainer.revalidate();
                    pumpPanelContainer.repaint();
                });

                Semaphore empty = new Semaphore(queueSize);
                Semaphore full = new Semaphore(0);
                Semaphore pumps = new Semaphore(numberOfPumps);
                Semaphore mutex = new Semaphore(1);
                final Queue<Entry<String, Boolean>> waitingQueue = new ArrayDeque<>();

                Pump pump = new Pump(empty, full, pumps, mutex, waitingQueue, outputArea, pumpBoxes);
                Thread[] pumpThreads = new Thread[numberOfPumps];
                for (int i = 0; i < numberOfPumps; i++) {
                    pumpThreads[i] = new Thread(pump, String.valueOf(i + 1));
                    pumpThreads[i].start();
                }

                List<Thread> carThreads = new ArrayList<>();
                for (String carName : carNames) {
                    Thread carThread = new Thread(new Car(carName, empty, full, pumps, mutex, waitingQueue, outputArea));
                    carThread.start();
                    carThreads.add(carThread);
                    Thread.sleep(800);
                }

                for (Thread t : carThreads) t.join();
                Car poisonPill = new Car(null, empty, full, pumps, mutex, waitingQueue, outputArea);
                for (int i = 0; i < numberOfPumps; i++) {
                    Thread pill = new Thread(poisonPill);
                    pill.start();
                    pill.join();
                }

                for (var t : pumpThreads) t.join();
                SwingUtilities.invokeLater(() -> outputArea.append("All cars processed , simulation ends"));

            } catch (Exception ex) {
                SwingUtilities.invokeLater(() ->
                        JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage()));
            }
        }).start();
    }

    public static void main(String[] args) {  
        SwingUtilities.invokeLater(ServiceStationGUI::new);
    }
}
