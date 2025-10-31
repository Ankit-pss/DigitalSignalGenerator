/**
 * This class implements modulation techniques:
 * - Pulse Code Modulation (PCM)
 * - Delta Modulation (DM)
 */
public class Modulation {
    
    /**
     * Applies Pulse Code Modulation (PCM) to analog values
     * 
     * @param analogValues The analog values to encode
     * @param quantizationBits The number of bits for quantization
     * @return A binary string representing the PCM encoded data
     */
    public static String applyPCM(double[] analogValues, int quantizationBits) {
        StringBuilder binaryData = new StringBuilder();
        
        // Find min and max values for normalization
        double min = Double.MAX_VALUE;
        double max = Double.MIN_VALUE;
        for (double value : analogValues) {
            min = Math.min(min, value);
            max = Math.max(max, value);
        }
        
        // Number of quantization levels
        int levels = (int) Math.pow(2, quantizationBits);
        
        // Quantize each value
        for (double value : analogValues) {
            // Normalize to [0, 1]
            double normalized = (value - min) / (max - min);
            
            // Quantize to levels
            int quantized = (int) Math.round(normalized * (levels - 1));
            
            // Convert to binary
            String binary = Integer.toBinaryString(quantized);
            
            // Pad with leading zeros
            while (binary.length() < quantizationBits) {
                binary = "0" + binary;
            }
            
            binaryData.append(binary);
        }
        
        return binaryData.toString();
    }
    
    /**
     * Applies Delta Modulation (DM) to analog values
     * 
     * @param analogValues The analog values to encode
     * @param stepSize The step size for delta modulation
     * @return A binary string representing the DM encoded data
     */
    public static String applyDeltaModulation(double[] analogValues, double stepSize) {
        StringBuilder binaryData = new StringBuilder();
        
        double approximation = 0;
        
        for (double value : analogValues) {
            if (value > approximation) {
                binaryData.append("1");
                approximation += stepSize;
            } else {
                binaryData.append("0");
                approximation -= stepSize;
            }
        }
        
        return binaryData.toString();
    }
    
    /**
     * Decodes PCM data back to analog values
     * 
     * @param binaryData The PCM encoded binary data
     * @param quantizationBits The number of bits used for quantization
     * @return An array of decoded analog values
     */
    public static double[] decodePCM(String binaryData, int quantizationBits) {
        int samples = binaryData.length() / quantizationBits;
        double[] analogValues = new double[samples];
        
        int levels = (int) Math.pow(2, quantizationBits);
        
        for (int i = 0; i < samples; i++) {
            String binarySample = binaryData.substring(i * quantizationBits, (i + 1) * quantizationBits);
            int quantized = Integer.parseInt(binarySample, 2);
            
            // Denormalize from [0, levels-1] to [0, 1]
            double normalized = (double) quantized / (levels - 1);
            
            // For simplicity, we're returning normalized values [0,1]
            // In a real application, you would denormalize to the original range
            analogValues[i] = normalized;
        }
        
        return analogValues;
    }
    
    /**
     * Decodes Delta Modulation data back to analog values
     * 
     * @param binaryData The DM encoded binary data
     * @param stepSize The step size used for delta modulation
     * @return An array of decoded analog values
     */
    public static double[] decodeDeltaModulation(String binaryData, double stepSize) {
        double[] analogValues = new double[binaryData.length()];
        
        double approximation = 0;
        
        for (int i = 0; i < binaryData.length(); i++) {
            if (binaryData.charAt(i) == '1') {
                approximation += stepSize;
            } else {
                approximation -= stepSize;
            }
            
            analogValues[i] = approximation;
        }
        
        return analogValues;
    }
}