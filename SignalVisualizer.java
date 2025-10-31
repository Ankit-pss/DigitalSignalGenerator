import javax.swing.*;
import java.awt.*;

/**
 * This class handles the visualization of digital signals
 * It provides methods to draw different line coding schemes
 */
public class SignalVisualizer extends JPanel {
    
    private int[] signal;
    private String encodingScheme;
    private String binaryData;
    private boolean showScrambled;
    private int[] scrambledSignal;
    
    // Constants for drawing
    private static final int MARGIN = 20;
    private static final int BIT_WIDTH = 40;
    private static final int SIGNAL_HEIGHT = 50;
    
    /**
     * Constructor for SignalVisualizer
     */
    public SignalVisualizer() {
        setPreferredSize(new Dimension(800, 300));
        setBackground(Color.WHITE);
    }
    
    /**
     * Sets the signal data to be visualized
     * 
     * @param signal The signal levels to visualize
     * @param binaryData The original binary data
     * @param encodingScheme The encoding scheme used
     */
    public void setSignalData(int[] signal, String binaryData, String encodingScheme) {
        this.signal = signal;
        this.binaryData = binaryData;
        this.encodingScheme = encodingScheme;
        this.showScrambled = false;
        repaint();
    }
    
    /**
     * Sets the scrambled signal data to be visualized alongside the original signal
     * 
     * @param scrambledSignal The scrambled signal levels
     */
    public void setScrambledSignalData(int[] scrambledSignal) {
        this.scrambledSignal = scrambledSignal;
        this.showScrambled = true;
        repaint();
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        
        if (signal == null || signal.length == 0) {
            g.drawString("No signal data to display", getWidth() / 2 - 80, getHeight() / 2);
            return;
        }
        
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Draw title
        g2d.setFont(new Font("Arial", Font.BOLD, 14));
        g2d.drawString(encodingScheme + " Encoding", MARGIN, MARGIN);
        
        // Draw original binary data
        g2d.setFont(new Font("Arial", Font.PLAIN, 12));
        g2d.drawString("Binary Data: " + binaryData, MARGIN, MARGIN + 20);
        
        // Calculate scaling factors
        int signalLength = signal.length;
        int availableWidth = getWidth() - 2 * MARGIN;
        int bitWidth = Math.min(BIT_WIDTH, availableWidth / signalLength);
        
        // Draw time axis
        int axisY = getHeight() - MARGIN;
        g2d.drawLine(MARGIN, axisY, MARGIN + signalLength * bitWidth, axisY);
        
        // Draw signal
        int centerY = MARGIN + 80;
        drawSignal(g2d, signal, centerY, MARGIN, bitWidth, Color.BLUE);
        
        // Draw bit markers
        drawBitMarkers(g2d, signalLength, MARGIN, axisY, bitWidth);
        
        // Draw scrambled signal if available
        if (showScrambled && scrambledSignal != null) {
            int scrambledCenterY = centerY + SIGNAL_HEIGHT + 40;
            g2d.drawString("Scrambled Signal", MARGIN, scrambledCenterY - 20);
            drawSignal(g2d, scrambledSignal, scrambledCenterY, MARGIN, bitWidth, Color.RED);
        }
    }
    
    /**
     * Draws the signal waveform
     */
    private void drawSignal(Graphics2D g2d, int[] signal, int centerY, int startX, int bitWidth, Color color) {
        g2d.setColor(color);
        g2d.setStroke(new BasicStroke(2));
        
        int prevX = startX;
        int prevY = centerY - signal[0] * SIGNAL_HEIGHT / 2;
        
        // Draw zero level line
        g2d.setColor(Color.LIGHT_GRAY);
        g2d.drawLine(startX, centerY, startX + signal.length * bitWidth, centerY);
        g2d.setColor(color);
        
        // Draw the signal
        for (int i = 0; i < signal.length; i++) {
            int x = startX + i * bitWidth;
            int y = centerY - signal[i] * SIGNAL_HEIGHT / 2;
            
            // Draw vertical line (transition)
            if (i > 0 && y != prevY) {
                g2d.drawLine(x, prevY, x, y);
            }
            
            // Draw horizontal line
            g2d.drawLine(prevX, prevY, x, prevY);
            
            prevX = x;
            prevY = y;
        }
    }
    
    /**
     * Draws bit markers on the time axis
     */
    private void drawBitMarkers(Graphics2D g2d, int signalLength, int startX, int axisY, int bitWidth) {
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("Arial", Font.PLAIN, 10));
        
        for (int i = 0; i <= signalLength; i++) {
            int x = startX + i * bitWidth;
            g2d.drawLine(x, axisY - 5, x, axisY + 5);
            
            if (i < signalLength) {
                g2d.drawString(String.valueOf(i), x + bitWidth / 2 - 3, axisY + 20);
            }
        }
    }
    
    /**
     * Creates a visualizer panel with the given signal data
     */
    public static JPanel createVisualizerPanel(String binaryData, String encodingScheme, String scramblingScheme) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Signal Visualization"));
        
        SignalVisualizer visualizer = new SignalVisualizer();
        
        // Generate signal based on encoding scheme
        int[] signal = null;
        
        switch (encodingScheme) {
            case "NRZ-L":
                signal = LineCoding.encodeNRZL(binaryData);
                break;
            case "NRZ-I":
                signal = LineCoding.encodeNRZI(binaryData);
                break;
            case "Manchester":
                signal = LineCoding.encodeManchester(binaryData);
                break;
            case "Differential Manchester":
                signal = LineCoding.encodeDifferentialManchester(binaryData);
                break;
            case "AMI":
                signal = LineCoding.encodeAMI(binaryData);
                
                // Apply scrambling if needed
                if (scramblingScheme != null && !scramblingScheme.isEmpty()) {
                    int[] scrambledSignal = null;
                    
                    if ("B8ZS".equals(scramblingScheme)) {
                        scrambledSignal = LineCoding.applyB8ZS(signal);
                    } else if ("HDB3".equals(scramblingScheme)) {
                        scrambledSignal = LineCoding.applyHDB3(signal);
                    }
                    
                    if (scrambledSignal != null) {
                        visualizer.setScrambledSignalData(scrambledSignal);
                    }
                }
                break;
        }
        
        if (signal != null) {
            visualizer.setSignalData(signal, binaryData, encodingScheme);
        }
        
        panel.add(visualizer, BorderLayout.CENTER);
        return panel;
    }
}