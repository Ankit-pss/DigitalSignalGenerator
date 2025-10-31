import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;

public class DigitalSignalGenerator {
    private JFrame frame;
    private JPanel mainPanel;
    
    // Current selections
    private String currentInputType = "Digital";
    private String currentEncoding = "AMI";
    private String currentModulation = "PCM";
    private String currentScrambling = "HDB3";
    private boolean isScrambling = false;
    private String currentInput = "";
    
    // Signal data
    private List<Integer> signalData = new ArrayList<>();
    
    // Control panel components
    private JPanel controlPanel;
    private JComboBox<String> inputTypeCombo;
    private JComboBox<String> lineEncodingCombo;
    private JComboBox<String> modulationCombo;
    private JComboBox<String> scramblingTypeCombo;
    private JCheckBox scramblingCheckbox;
    private JTextArea inputDataArea;
    private JTextArea analysisResultsArea;
    
    // Visualization panel
    private JPanel visualizationPanel;
    
    public DigitalSignalGenerator() {
        // Create main frame
        frame = new JFrame("Digital Signal Generator - Java Full UI");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1024, 768);
        
        // Create main panel with BorderLayout
        mainPanel = new JPanel(new BorderLayout());
        
        // Create control panel
        createControlPanel();
        
        // Create visualization panel
        createVisualizationPanel();
        
        // Add panels to main panel
        mainPanel.add(controlPanel, BorderLayout.WEST);
        mainPanel.add(visualizationPanel, BorderLayout.CENTER);
        
        // Add main panel to frame
        frame.add(mainPanel);
        
        // Set up event listeners
        inputTypeCombo.addActionListener(e -> {
            currentInputType = (String) inputTypeCombo.getSelectedItem();
            
            // Enable/disable modulation combo box based on input type
            modulationCombo.setEnabled("Analog".equals(currentInputType));
        });
        
        lineEncodingCombo.addActionListener(e -> {
            currentEncoding = (String) lineEncodingCombo.getSelectedItem();
            
            // Enable/disable scrambling checkbox based on encoding
            scramblingCheckbox.setEnabled("AMI".equals(currentEncoding));
            scramblingTypeCombo.setEnabled("AMI".equals(currentEncoding) && isScrambling);
            
            // Update visualization panel
            visualizationPanel.repaint();
        });
        
        modulationCombo.addActionListener(e -> {
            currentModulation = (String) modulationCombo.getSelectedItem();
        });
        
        scramblingCheckbox.addActionListener(e -> {
            isScrambling = scramblingCheckbox.isSelected();
            scramblingTypeCombo.setEnabled(isScrambling);
        });
        
        scramblingTypeCombo.addActionListener(e -> {
            currentScrambling = (String) scramblingTypeCombo.getSelectedItem();
        });
    }
    
    private void createControlPanel() {
        controlPanel = new JPanel();
        controlPanel.setLayout(new BoxLayout(controlPanel, BoxLayout.Y_AXIS));
        controlPanel.setPreferredSize(new Dimension(250, 768));
        controlPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Signal Configuration section
        JPanel configPanel = new JPanel(new GridLayout(0, 1, 5, 5));
        configPanel.setBorder(BorderFactory.createTitledBorder("Signal Configuration"));
        
        // Input Type
        JPanel inputTypePanel = new JPanel(new BorderLayout());
        inputTypePanel.add(new JLabel("Input Type:"), BorderLayout.WEST);
        inputTypeCombo = new JComboBox<>(new String[]{"Digital", "Analog"});
        inputTypePanel.add(inputTypeCombo, BorderLayout.EAST);
        configPanel.add(inputTypePanel);
        
        // Line Encoding
        JPanel lineEncodingPanel = new JPanel(new BorderLayout());
        lineEncodingPanel.add(new JLabel("Line Encoding:"), BorderLayout.WEST);
        lineEncodingCombo = new JComboBox<>(new String[]{"NRZ-L", "NRZ-I", "Manchester", "Differential Manchester", "AMI"});
        lineEncodingCombo.setSelectedItem("AMI");
        lineEncodingPanel.add(lineEncodingCombo, BorderLayout.EAST);
        configPanel.add(lineEncodingPanel);
        
        // Modulation
        JPanel modulationPanel = new JPanel(new BorderLayout());
        modulationPanel.add(new JLabel("Modulation:"), BorderLayout.WEST);
        modulationCombo = new JComboBox<>(new String[]{"PCM", "Delta Modulation"});
        modulationCombo.setEnabled(false); // Initially disabled for Digital input
        modulationPanel.add(modulationCombo, BorderLayout.EAST);
        configPanel.add(modulationPanel);
        
        // Scrambling
        JPanel scramblingPanel = new JPanel(new BorderLayout());
        scramblingCheckbox = new JCheckBox("Scrambling (AMI):");
        scramblingCheckbox.setSelected(false);
        scramblingPanel.add(scramblingCheckbox, BorderLayout.WEST);
        scramblingTypeCombo = new JComboBox<>(new String[]{"B8ZS", "HDB3"});
        scramblingTypeCombo.setSelectedItem("HDB3");
        scramblingTypeCombo.setEnabled(false); // Initially disabled
        scramblingPanel.add(scramblingTypeCombo, BorderLayout.EAST);
        configPanel.add(scramblingPanel);
        
        controlPanel.add(configPanel);
        
        // Input Data section
        JPanel inputPanel = new JPanel(new BorderLayout());
        inputPanel.setBorder(BorderFactory.createTitledBorder("Input Data:"));
        
        inputDataArea = new JTextArea(5, 20);
        inputDataArea.setText("10000100001");
        inputDataArea.setLineWrap(true);
        JScrollPane inputScrollPane = new JScrollPane(inputDataArea);
        inputPanel.add(inputScrollPane, BorderLayout.CENTER);
        
        controlPanel.add(inputPanel);
        
        // Buttons
        JPanel buttonPanel = new JPanel(new GridLayout(4, 1, 5, 5));
        
        JButton generateButton = new JButton("Generate Signal");
        generateButton.setBackground(new Color(230, 230, 230));
        generateButton.setForeground(Color.BLACK);
        generateButton.setFocusPainted(false);
        generateButton.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.GRAY),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        generateButton.addActionListener(e -> generateSignal());
        buttonPanel.add(generateButton);
        
        JButton visualizeButton = new JButton("Visualize");
        visualizeButton.setBackground(new Color(230, 230, 230));
        visualizeButton.setForeground(Color.BLACK);
        visualizeButton.setFocusPainted(false);
        visualizeButton.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.GRAY),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        visualizeButton.addActionListener(e -> visualizeSignal());
        buttonPanel.add(visualizeButton);
        
        JButton resetButton = new JButton("Reset View");
        resetButton.setBackground(new Color(230, 230, 230));
        resetButton.setForeground(Color.BLACK);
        resetButton.setFocusPainted(false);
        resetButton.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.GRAY),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        resetButton.addActionListener(e -> resetView());
        buttonPanel.add(resetButton);
        
        JButton decodeButton = new JButton("Decode Signal");
        decodeButton.setBackground(new Color(230, 230, 230));
        decodeButton.setForeground(Color.BLACK);
        decodeButton.setFocusPainted(false);
        decodeButton.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.GRAY),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        decodeButton.addActionListener(e -> decodeSignal());
        buttonPanel.add(decodeButton);
        
        controlPanel.add(buttonPanel);
        
        // Analysis Results section
        JPanel analysisPanel = new JPanel(new BorderLayout());
        analysisPanel.setBorder(BorderFactory.createTitledBorder("Analysis Results:"));
        
        analysisResultsArea = new JTextArea(10, 20);
        analysisResultsArea.setEditable(false);
        analysisResultsArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane analysisScrollPane = new JScrollPane(analysisResultsArea);
        analysisPanel.add(analysisScrollPane, BorderLayout.CENTER);
        
        controlPanel.add(analysisPanel);
    }
    
    private void createVisualizationPanel() {
        visualizationPanel = new JPanel(new BorderLayout());
        visualizationPanel.setBackground(Color.BLACK);
        
        // Create a custom panel for signal visualization
        JPanel signalPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                
                // Set background to black
                g2d.setColor(Color.BLACK);
                g2d.fillRect(0, 0, getWidth(), getHeight());
                
                // Draw grid
                g2d.setColor(new Color(40, 40, 40));
                int gridSpacing = 50;
                
                // Draw horizontal grid lines
                for (int y = 0; y < getHeight(); y += gridSpacing) {
                    g2d.drawLine(0, y, getWidth(), y);
                }
                
                // Draw vertical grid lines
                for (int x = 0; x < getWidth(); x += gridSpacing) {
                    g2d.drawLine(x, 0, x, getHeight());
                }
                
                // Draw axis line (horizontal center line)
                g2d.setColor(new Color(80, 80, 80));
                g2d.setStroke(new BasicStroke(1.5f));
                int centerY = getHeight() / 2;
                g2d.drawLine(0, centerY, getWidth(), centerY);
                
                // Draw title
                g2d.setColor(Color.WHITE);
                g2d.setFont(new Font("Arial", Font.BOLD, 16));
                g2d.drawString(currentEncoding, 20, 30);
                
                // Draw min/max labels
                g2d.setFont(new Font("Arial", Font.PLAIN, 12));
                g2d.drawString("Max: 1.000", 20, 50);
                g2d.drawString("Min: -1.000", 20, 70);
                
                // Draw signal if data is available
                if (!signalData.isEmpty()) {
                    drawSignal(g2d);
                } else {
                    // Draw sample AMI signal
                    drawSampleAMISignal(g2d);
                }
                
                // Draw x-axis labels
                g2d.setColor(Color.WHITE);
                g2d.setFont(new Font("Arial", Font.PLAIN, 12));
                int xStep = getWidth() / 8;
                for (int i = 0; i < 8; i++) {
                    g2d.drawString(String.valueOf(i * 146), i * xStep, getHeight() - 10);
                }
            }
            
            private void drawSampleAMISignal(Graphics2D g2d) {
                // Draw a sample AMI signal in green
                g2d.setColor(Color.GREEN);
                g2d.setStroke(new BasicStroke(2));
                
                int height = getHeight();
                int centerY = height / 2;
                int amplitude = height / 4;
                int bitWidth = getWidth() / 12;
                
                // Sample AMI signal for "10000100001"
                int[] sampleSignal = {1, 0, 0, 0, 0, -1, 0, 0, 0, 0, 1};
                
                int x = 0;
                int lastY = centerY - (sampleSignal[0] * amplitude);
                
                for (int i = 0; i < sampleSignal.length; i++) {
                    int y = centerY - (sampleSignal[i] * amplitude);
                    
                    // Draw horizontal line for this bit
                    g2d.drawLine(x, y, x + bitWidth, y);
                    
                    // Connect to previous bit with vertical line if needed
                    if (i > 0) {
                        g2d.drawLine(x, lastY, x, y);
                    }
                    
                    lastY = y;
                    x += bitWidth;
                }
            }
            
            private void drawSignal(Graphics2D g2d) {
                // Draw the actual signal data
                g2d.setColor(Color.GREEN);
                g2d.setStroke(new BasicStroke(2));
                
                int height = getHeight();
                int centerY = height / 2;
                int amplitude = height / 4;
                int bitWidth = getWidth() / signalData.size();
                
                int x = 0;
                int lastY = centerY - (signalData.get(0) * amplitude);
                
                for (int i = 0; i < signalData.size(); i++) {
                    int y = centerY - (signalData.get(i) * amplitude);
                    
                    // Draw horizontal line for this bit
                    g2d.drawLine(x, y, x + bitWidth, y);
                    
                    // Connect to previous bit with vertical line if needed
                    if (i > 0) {
                        g2d.drawLine(x, lastY, x, y);
                    }
                    
                    lastY = y;
                    x += bitWidth;
                }
            }
        };
        
        signalPanel.setPreferredSize(new Dimension(800, 600));
        visualizationPanel.add(signalPanel, BorderLayout.CENTER);
    }
    
    private void generateSignal() {
        currentInput = inputDataArea.getText().trim();
        
        if (currentInput.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Please enter input data", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Generate signal based on input and selected encoding
        signalData = new ArrayList<>();
        
        // For digital input, apply line coding directly
        if ("Digital".equals(inputTypeCombo.getSelectedItem())) {
            // Validate binary input
            if (!currentInput.matches("[01]+")) {
                JOptionPane.showMessageDialog(frame, "Digital input must contain only 0s and 1s", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Apply line coding
            applyLineCoding();
        } else {
            // For analog input, apply modulation first, then line coding
            try {
                String[] values = currentInput.split(",");
                List<Double> analogValues = new ArrayList<>();
                
                for (String value : values) {
                    analogValues.add(Double.parseDouble(value.trim()));
                }
                
                // Apply modulation to get binary data
                String binaryData;
                // Convert List<Double> to double[]
                double[] analogArray = new double[analogValues.size()];
                for (int i = 0; i < analogValues.size(); i++) {
                    analogArray[i] = analogValues.get(i);
                }
                
                if ("PCM".equals(currentModulation)) {
                    binaryData = Modulation.applyPCM(analogArray, 8);
                } else {
                    binaryData = Modulation.applyDeltaModulation(analogArray, 0.5);
                }
                
                currentInput = binaryData;
                
                // Apply line coding to the binary data
                applyLineCoding();
                
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(frame, "Invalid analog input. Please enter comma-separated numbers", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }
        
        // Update analysis results
        updateAnalysisResults();
        
        // Repaint visualization panel
        visualizationPanel.repaint();
    }
    
    private void applyLineCoding() {
        // Apply selected line coding scheme
        int[] signal = null;
        
        switch (currentEncoding) {
            case "NRZ-L":
                signal = LineCoding.encodeNRZL(currentInput);
                break;
            case "NRZ-I":
                signal = LineCoding.encodeNRZI(currentInput);
                break;
            case "Manchester":
                signal = LineCoding.encodeManchester(currentInput);
                break;
            case "Differential Manchester":
                signal = LineCoding.encodeDifferentialManchester(currentInput);
                break;
            case "AMI":
                signal = LineCoding.encodeAMI(currentInput);
                
                // Apply scrambling if selected
                if (isScrambling) {
                    if ("B8ZS".equals(currentScrambling)) {
                        signal = LineCoding.applyB8ZS(signal);
                    } else if ("HDB3".equals(currentScrambling)) {
                        signal = LineCoding.applyHDB3(signal);
                    }
                }
                break;
        }
        
        // Convert signal to list
        if (signal != null) {
            for (int value : signal) {
                signalData.add(value);
            }
        }
    }
    
    private void updateAnalysisResults() {
        // Find longest palindrome
        String palindrome = PalindromeUtil.findLongestPalindrome(currentInput);
        
        // Calculate signal statistics
        double maxAmplitude = 1.0;
        double minAmplitude = -1.0;
        double peakToPeak = maxAmplitude - minAmplitude;
        
        // Update analysis results text
        StringBuilder sb = new StringBuilder();
        sb.append("=== SIGNAL STATISTICS ===\n");
        sb.append(String.format("Max Amplitude: %.3f\n", maxAmplitude));
        sb.append(String.format("Min Amplitude: %.3f\n", minAmplitude));
        sb.append(String.format("Peak-to-Peak: %.3f\n\n", peakToPeak));
        
        sb.append("--- ENCODING ---\n");
        sb.append("Scheme: ").append(currentEncoding);
        if ("AMI".equals(currentEncoding) && isScrambling) {
            sb.append(" with ").append(currentScrambling);
        }
        sb.append("\n");
        
        sb.append("Encoded Bitstream (first 200 bits):\n");
        sb.append(currentInput.length() > 200 ? currentInput.substring(0, 200) : currentInput).append("\n\n");
        
        sb.append("Longest Palindrome: ").append(palindrome).append("\n");
        sb.append("Length: ").append(palindrome.length()).append(" bits\n");
        
        analysisResultsArea.setText(sb.toString());
    }
    
    private void visualizeSignal() {
        if (signalData.isEmpty()) {
            generateSignal();
        }
        visualizationPanel.repaint();
    }
    
    private void resetView() {
        signalData.clear();
        visualizationPanel.repaint();
    }
    
    private void decodeSignal() {
        if (signalData.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "No signal to decode", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Convert signalData back to int array
        int[] signal = new int[signalData.size()];
        for (int i = 0; i < signalData.size(); i++) {
            signal[i] = signalData.get(i);
        }
        
        // Decode based on current encoding
        String decodedData = "";
        
        switch (currentEncoding) {
            case "NRZ-L":
                decodedData = LineCoding.decodeNRZL(signal);
                break;
            case "NRZ-I":
                decodedData = LineCoding.decodeNRZI(signal);
                break;
            case "Manchester":
                decodedData = LineCoding.decodeManchester(signal);
                break;
            case "Differential Manchester":
                decodedData = LineCoding.decodeDifferentialManchester(signal);
                break;
            case "AMI":
                if (isScrambling) {
                    if ("B8ZS".equals(currentScrambling)) {
                        decodedData = LineCoding.decodeB8ZS(signal);
                    } else if ("HDB3".equals(currentScrambling)) {
                        decodedData = LineCoding.decodeHDB3(signal);
                    }
                } else {
                    decodedData = LineCoding.decodeAMI(signal);
                }
                break;
        }
        
        // Show decoded data
        JOptionPane.showMessageDialog(frame, "Decoded Data: " + decodedData, "Decoded Signal", JOptionPane.INFORMATION_MESSAGE);
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            DigitalSignalGenerator app = new DigitalSignalGenerator();
            app.frame.setVisible(true);
        });
    }
}