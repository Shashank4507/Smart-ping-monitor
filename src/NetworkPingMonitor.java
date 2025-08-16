import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.*;
import java.net.*;
import java.io.*;
import java.util.*;
import java.util.List;
import java.text.SimpleDateFormat;

public class NetworkPingMonitor extends JFrame {
    private DefaultTableModel tableModel;
    private JTable pingTable;
    private java.util.Timer pingTimer;
    private boolean isMonitoring = false;
    private JButton startStopButton;
    private JButton exportButton;
    private JLabel statusLabel;
    
    // Default IP addresses to monitor
    private String[] defaultIPs = {
        "8.8.8.8",          // Google DNS
        "1.1.1.1",          // Cloudflare DNS
        "github.com",       // GitHub
        "stackoverflow.com", // Stack Overflow
        "google.com",       // Google
        "facebook.com",     // Facebook
        "amazon.com",       // Amazon
        "microsoft.com"     // Microsoft
    };
    
    public NetworkPingMonitor() {
        setTitle("Network Ping Monitor");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);
        
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        
        // Initialize table with default IPs
        initializeTable();
    }
    
    private void initializeComponents() {
        // Create table model
        String[] columnNames = {"Host", "Status", "Response Time (ms)", "Last Checked"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table read-only
            }
        };
        
        // Create table
        pingTable = new JTable(tableModel);
        pingTable.setRowHeight(25);
        pingTable.getColumnModel().getColumn(0).setPreferredWidth(200);
        pingTable.getColumnModel().getColumn(1).setPreferredWidth(100);
        pingTable.getColumnModel().getColumn(2).setPreferredWidth(150);
        pingTable.getColumnModel().getColumn(3).setPreferredWidth(150);
        
        // Set up custom cell renderer for status column
        pingTable.getColumnModel().getColumn(1).setCellRenderer(new StatusCellRenderer());
        
        // Create buttons
        startStopButton = new JButton("Start Monitoring");
        exportButton = new JButton("Export to CSV");
        
        // Create status label
        statusLabel = new JLabel("Ready to start monitoring");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        
        // Top panel with controls
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(startStopButton);
        topPanel.add(exportButton);
        add(topPanel, BorderLayout.NORTH);
        
        // Center panel with table
        JScrollPane scrollPane = new JScrollPane(pingTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Ping Results"));
        add(scrollPane, BorderLayout.CENTER);
        
        // Bottom panel with status
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(statusLabel, BorderLayout.WEST);
        add(bottomPanel, BorderLayout.SOUTH);
    }
    
    private void setupEventHandlers() {
        startStopButton.addActionListener(e -> toggleMonitoring());
        exportButton.addActionListener(e -> exportToCSV());
    }
    
    private void initializeTable() {
        for (String ip : defaultIPs) {
            tableModel.addRow(new Object[]{ip, "Not Checked", "-", "-"});
        }
    }
    
    private void toggleMonitoring() {
        if (isMonitoring) {
            stopMonitoring();
        } else {
            startMonitoring();
        }
    }
    
    private void startMonitoring() {
        isMonitoring = true;
        startStopButton.setText("Stop Monitoring");
        statusLabel.setText("Monitoring active - Checking every 5 seconds");
        
        // Create timer for automatic ping every 5 seconds
        pingTimer = new java.util.Timer();
        pingTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                SwingUtilities.invokeLater(() -> performPingCheck());
            }
        }, 0, 5000); // Start immediately, then every 5 seconds
    }
    
    private void stopMonitoring() {
        isMonitoring = false;
        startStopButton.setText("Start Monitoring");
        statusLabel.setText("Monitoring stopped");
        
        if (pingTimer != null) {
            pingTimer.cancel();
            pingTimer = null;
        }
    }
    
    private void performPingCheck() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("HH:mm:ss");
        String currentTime = dateFormat.format(new Date());
        
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            String host = (String) tableModel.getValueAt(i, 0);
            
            // Perform ping in background thread to avoid blocking UI
            final int row = i;
            new Thread(() -> {
                long startTime = System.currentTimeMillis();
                boolean isReachable = pingHost(host, 3000); // 3 second timeout
                long responseTime = System.currentTimeMillis() - startTime;
                
                SwingUtilities.invokeLater(() -> {
                    String status = isReachable ? "UP" : "DOWN";
                    String responseTimeStr = isReachable ? responseTime + " ms" : "Timeout";
                    
                    tableModel.setValueAt(status, row, 1);
                    tableModel.setValueAt(responseTimeStr, row, 2);
                    tableModel.setValueAt(currentTime, row, 3);
                });
            }).start();
        }
    }
    
    public static boolean pingHost(String host, int timeout) {
        try {
            InetAddress address = InetAddress.getByName(host);
            return address.isReachable(timeout);
        } catch (Exception e) {
            return false;
        }
    }
    
    private void exportToCSV() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setSelectedFile(new File("ping_results.csv"));
        
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            
            try (FileWriter writer = new FileWriter(file)) {
                // Write header
                writer.write("Host,Status,Response Time,Last Checked\n");
                
                // Write data
                for (int i = 0; i < tableModel.getRowCount(); i++) {
                    for (int j = 0; j < tableModel.getColumnCount(); j++) {
                        writer.write(tableModel.getValueAt(i, j).toString());
                        if (j < tableModel.getColumnCount() - 1) {
                            writer.write(",");
                        }
                    }
                    writer.write("\n");
                }
                
                JOptionPane.showMessageDialog(this, 
                    "Results exported successfully to " + file.getName(),
                    "Export Complete", 
                    JOptionPane.INFORMATION_MESSAGE);
                    
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, 
                    "Error exporting file: " + e.getMessage(),
                    "Export Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    // Custom cell renderer for status column
    private class StatusCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            
            if (value != null) {
                String status = value.toString();
                if ("UP".equals(status)) {
                    c.setBackground(new Color(144, 238, 144)); // Light green
                    c.setForeground(Color.BLACK);
                } else if ("DOWN".equals(status)) {
                    c.setBackground(new Color(255, 182, 193)); // Light red
                    c.setForeground(Color.BLACK);
                } else {
                    c.setBackground(Color.WHITE);
                    c.setForeground(Color.BLACK);
                }
            }
            
            if (isSelected) {
                c.setBackground(table.getSelectionBackground());
                c.setForeground(table.getSelectionForeground());
            }
            
            return c;
        }
    }
    
    @Override
    public void dispose() {
        if (pingTimer != null) {
            pingTimer.cancel();
        }
        super.dispose();
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new NetworkPingMonitor().setVisible(true);
        });
    }
}
