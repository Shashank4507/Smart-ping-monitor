# Network Ping Monitor

A Java Swing application that monitors network connectivity to multiple hosts in real-time with visual status indicators and CSV export functionality.

## Features

- **Real-time Monitoring**: Automatically pings multiple hosts every 5 seconds
- **Visual Status Indicators**: Color-coded table (Green = UP, Red = DOWN)
- **Response Time Tracking**: Displays ping response times in milliseconds
- **CSV Export**: Export monitoring results to CSV file for analysis
- **User-friendly GUI**: Clean Swing interface with start/stop controls
- **Pre-configured Hosts**: Monitors popular services (Google DNS, GitHub, etc.)

## Requirements

- Java 8 or higher
- Any operating system (Windows, macOS, Linux)
- Minimal memory usage (~10MB)

## Quick Start

### Compile and Run
```bash
# Navigate to the project directory
cd Smart-ping-monitor

# Compile the Java file
javac src/NetworkPingMonitor.java

# Run the application
java -cp src NetworkPingMonitor
```

### Alternative: Run from src directory
```bash
cd src
javac NetworkPingMonitor.java
java NetworkPingMonitor
```

## How to Use

1. **Launch the Application**: Run the compiled Java program
2. **Start Monitoring**: Click "Start Monitoring" to begin real-time ping checks
3. **View Results**: Watch the table update with color-coded status indicators
   - 🟢 Green = Host is reachable (UP)
   - 🔴 Red = Host is unreachable (DOWN)
4. **Export Data**: Click "Export to CSV" to save results to a file
5. **Stop Monitoring**: Click "Stop Monitoring" to pause the checks

## Monitored Hosts

The application monitors these hosts by default:
- 8.8.8.8 (Google DNS)
- 1.1.1.1 (Cloudflare DNS)
- github.com
- stackoverflow.com
- google.com
- facebook.com
- amazon.com
- microsoft.com

## Project Structure

```
Smart-ping-monitor/
├── src/
│   └── NetworkPingMonitor.java    # Main application file
├── README.md                      # This file
└── simple-ping-monitor-prd.md    # Project requirements document
```

## Technical Implementation

### Core Technologies
- **Java Swing**: GUI framework for the user interface
- **java.net.InetAddress**: Network connectivity testing
- **java.util.Timer**: Automated periodic ping execution
- **javax.swing.table**: Data display and management
- **java.io.FileWriter**: CSV export functionality

### Key Components
- **NetworkPingMonitor**: Main class extending JFrame
- **StatusCellRenderer**: Custom table cell renderer for color coding
- **Timer-based Monitoring**: Background thread execution every 5 seconds
- **Exception Handling**: Robust error management for network operations

## Resume-Worthy Highlights

This project demonstrates:
- **GUI Development**: Professional Swing application with event handling
- **Network Programming**: Real-time connectivity monitoring
- **Threading**: Background operations without UI blocking
- **File I/O**: Data export and file management
- **User Experience**: Intuitive interface with visual feedback

## Potential Extensions

- Sound alerts for server downtime
- System tray integration
- Custom ping intervals
- Historical uptime tracking
- Additional host management
- Email notifications

## Troubleshooting

**Application won't start**: Ensure Java 8+ is installed and JAVA_HOME is set
**Ping results show all DOWN**: Check firewall settings and network connectivity
**Export fails**: Verify write permissions in the selected directory

## License

This project is open source and available for educational and professional use.
