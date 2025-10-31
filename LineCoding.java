/**
 * This class implements various line coding schemes:
 * - NRZ-L (Non-Return to Zero - Level)
 * - NRZ-I (Non-Return to Zero - Invert)
 * - Manchester
 * - Differential Manchester
 * - AMI (Alternate Mark Inversion)
 * - B8ZS (Bipolar with 8 Zeros Substitution)
 * - HDB3 (High Density Bipolar 3 zeros)
 */
public class LineCoding {
    
    // Constants for signal levels
    public static final int HIGH = 1;
    public static final int LOW = -1;
    public static final int ZERO = 0;
    
    /**
     * Applies NRZ-L (Non-Return to Zero - Level) encoding
     * In NRZ-L, binary 1 is represented by one voltage level and binary 0 by another level
     * 
     * @param binaryData The binary data to encode
     * @return An array of signal levels representing the encoded data
     */
    public static int[] encodeNRZL(String binaryData) {
        int[] signal = new int[binaryData.length()];
        
        for (int i = 0; i < binaryData.length(); i++) {
            signal[i] = (binaryData.charAt(i) == '1') ? HIGH : LOW;
        }
        
        return signal;
    }
    
    /**
     * Applies NRZ-I (Non-Return to Zero - Invert) encoding
     * In NRZ-I, a transition occurs at the beginning of a bit interval for binary 1,
     * and no transition occurs for binary 0
     * 
     * @param binaryData The binary data to encode
     * @return An array of signal levels representing the encoded data
     */
    public static int[] encodeNRZI(String binaryData) {
        int[] signal = new int[binaryData.length()];
        
        // Start with HIGH level
        signal[0] = (binaryData.charAt(0) == '1') ? LOW : HIGH;
        
        for (int i = 1; i < binaryData.length(); i++) {
            if (binaryData.charAt(i) == '1') {
                // Invert the signal for binary 1
                signal[i] = (signal[i-1] == HIGH) ? LOW : HIGH;
            } else {
                // Keep the same level for binary 0
                signal[i] = signal[i-1];
            }
        }
        
        return signal;
    }
    
    /**
     * Applies Manchester encoding
     * In Manchester encoding, binary 1 is represented by a transition from LOW to HIGH,
     * and binary 0 is represented by a transition from HIGH to LOW at the middle of the bit interval
     * 
     * @param binaryData The binary data to encode
     * @return An array of signal levels representing the encoded data
     */
    public static int[] encodeManchester(String binaryData) {
        // Manchester encoding has two transitions per bit
        int[] signal = new int[binaryData.length() * 2];
        
        for (int i = 0; i < binaryData.length(); i++) {
            if (binaryData.charAt(i) == '1') {
                // For binary 1: LOW to HIGH transition
                signal[i*2] = LOW;
                signal[i*2 + 1] = HIGH;
            } else {
                // For binary 0: HIGH to LOW transition
                signal[i*2] = HIGH;
                signal[i*2 + 1] = LOW;
            }
        }
        
        return signal;
    }
    
    /**
     * Applies Differential Manchester encoding
     * In Differential Manchester, a transition always occurs at the middle of the bit interval,
     * and binary 0 is represented by an additional transition at the beginning of the bit interval
     * 
     * @param binaryData The binary data to encode
     * @return An array of signal levels representing the encoded data
     */
    public static int[] encodeDifferentialManchester(String binaryData) {
        // Differential Manchester encoding has at least two transitions per bit
        int[] signal = new int[binaryData.length() * 2];
        
        // Start with a transition from LOW to HIGH for the first bit
        int currentLevel = LOW;
        
        for (int i = 0; i < binaryData.length(); i++) {
            if (binaryData.charAt(i) == '0') {
                // For binary 0: Additional transition at the beginning
                signal[i*2] = (currentLevel == HIGH) ? LOW : HIGH;
            } else {
                // For binary 1: No additional transition at the beginning
                signal[i*2] = currentLevel;
            }
            
            // Always transition at the middle of the bit interval
            signal[i*2 + 1] = (signal[i*2] == HIGH) ? LOW : HIGH;
            
            // Update current level for the next bit
            currentLevel = signal[i*2 + 1];
        }
        
        return signal;
    }
    
    /**
     * Applies AMI (Alternate Mark Inversion) encoding
     * In AMI, binary 0 is represented by no line signal (zero voltage),
     * and binary 1 is represented by alternating positive and negative voltages
     * 
     * @param binaryData The binary data to encode
     * @return An array of signal levels representing the encoded data
     */
    public static int[] encodeAMI(String binaryData) {
        int[] signal = new int[binaryData.length()];
        
        // Start with positive polarity
        boolean positivePolarity = true;
        
        for (int i = 0; i < binaryData.length(); i++) {
            if (binaryData.charAt(i) == '0') {
                signal[i] = ZERO;
            } else {
                // Alternate between positive and negative for binary 1
                signal[i] = positivePolarity ? HIGH : LOW;
                positivePolarity = !positivePolarity;
            }
        }
        
        return signal;
    }
    
    /**
     * Applies B8ZS (Bipolar with 8 Zeros Substitution) scrambling
     * B8ZS replaces sequences of 8 consecutive zeros with a special pattern 000vb0vb
     * that intentionally violates the AMI rule to maintain synchronization
     * 
     * @param amiSignal The AMI encoded signal to apply B8ZS scrambling to
     * @return An array of signal levels with B8ZS scrambling applied
     */
    public static int[] applyB8ZS(int[] amiSignal) {
        int[] scrambledSignal = amiSignal.clone();
        
        // Last polarity used for a binary 1 (start with positive)
        boolean lastPolarityPositive = true;
        
        for (int i = 0; i < scrambledSignal.length - 7; i++) {
            // Check for 8 consecutive zeros
            if (isEightConsecutiveZeros(scrambledSignal, i)) {
                // Determine the polarity of the last non-zero pulse
                for (int j = i - 1; j >= 0; j--) {
                    if (scrambledSignal[j] != ZERO) {
                        lastPolarityPositive = (scrambledSignal[j] == HIGH);
                        break;
                    }
                }
                
                // Apply B8ZS substitution pattern: 000vb0vb
                // Where v violates the AMI rule (same polarity as previous pulse)
                // and b follows the AMI rule (opposite polarity)
                if (lastPolarityPositive) {
                    // Last pulse was positive
                    // 000vb0vb pattern: 000+−0+−
                    scrambledSignal[i+3] = HIGH;   // v (violates AMI - same as last pulse)
                    scrambledSignal[i+4] = LOW;    // b (follows AMI)
                    scrambledSignal[i+6] = HIGH;   // v (violates AMI)
                    scrambledSignal[i+7] = LOW;    // b (follows AMI)
                } else {
                    // Last pulse was negative
                    // 000vb0vb pattern: 000−+0−+
                    scrambledSignal[i+3] = LOW;    // v (violates AMI - same as last pulse)
                    scrambledSignal[i+4] = HIGH;   // b (follows AMI)
                    scrambledSignal[i+6] = LOW;    // v (violates AMI)
                    scrambledSignal[i+7] = HIGH;   // b (follows AMI)
                }
                
                // Skip the processed zeros
                i += 7;
            }
            
            // Update last polarity for non-zero values
            if (scrambledSignal[i] != ZERO) {
                lastPolarityPositive = (scrambledSignal[i] == HIGH);
            }
        }
        
        return scrambledSignal;
    }
    
    /**
     * Applies HDB3 (High Density Bipolar 3 zeros) scrambling
     * HDB3 replaces sequences of 4 consecutive zeros with special patterns:
     * - 000v for odd number of non-zero pulses
     * - b00v for even number of non-zero pulses
     * 
     * @param amiSignal The AMI encoded signal to apply HDB3 scrambling to
     * @return An array of signal levels with HDB3 scrambling applied
     */
    public static int[] applyHDB3(int[] amiSignal) {
        int[] scrambledSignal = amiSignal.clone();
        
        // Last polarity used for a binary 1 (start with positive)
        boolean lastPolarityPositive = true;
        
        // Count of non-zero pulses since last substitution
        int nonZeroPulseCount = 0;
        
        for (int i = 0; i < scrambledSignal.length - 3; i++) {
            // Check for 4 consecutive zeros
            if (isFourConsecutiveZeros(scrambledSignal, i)) {
                // Determine the polarity of the last non-zero pulse
                for (int j = i - 1; j >= 0; j--) {
                    if (scrambledSignal[j] != ZERO) {
                        lastPolarityPositive = (scrambledSignal[j] == HIGH);
                        break;
                    }
                }
                
                // Apply HDB3 substitution pattern based on non-zero pulse count
                if (nonZeroPulseCount % 2 == 1) {
                    // Odd number of non-zero pulses: use 000v pattern
                    // v violates AMI rule (same polarity as previous pulse)
                    scrambledSignal[i+3] = lastPolarityPositive ? HIGH : LOW;  // v (violates AMI)
                } else {
                    // Even number of non-zero pulses: use b00v pattern
                    // b follows AMI rule (opposite polarity from previous pulse)
                    // v has same polarity as b
                    int bPolarity = lastPolarityPositive ? LOW : HIGH;  // b (follows AMI)
                    scrambledSignal[i] = bPolarity;                     // b
                    scrambledSignal[i+3] = bPolarity;                   // v (same as b)
                }
                
                // Reset non-zero pulse count and update last polarity
                nonZeroPulseCount = 0;
                lastPolarityPositive = !lastPolarityPositive;
                
                // Skip the processed zeros
                i += 3;
            }
            
            // Update non-zero pulse count and last polarity for non-zero values
            if (scrambledSignal[i] != ZERO) {
                nonZeroPulseCount++;
                lastPolarityPositive = (scrambledSignal[i] == HIGH);
            }
        }
        
        return scrambledSignal;
    }
    
    /**
     * Checks if there are 8 consecutive zeros starting at the given index
     */
    private static boolean isEightConsecutiveZeros(int[] signal, int startIndex) {
        if (startIndex + 7 >= signal.length) {
            return false;
        }
        
        for (int i = 0; i < 8; i++) {
            if (signal[startIndex + i] != ZERO) {
                return false;
            }
        }
        
        return true;
    }
    
    /**
     * Checks if there are 4 consecutive zeros starting at the given index
     */
    private static boolean isFourConsecutiveZeros(int[] signal, int startIndex) {
        if (startIndex + 3 >= signal.length) {
            return false;
        }
        
        for (int i = 0; i < 4; i++) {
            if (signal[startIndex + i] != ZERO) {
                return false;
            }
        }
        
        return true;
    }
    
    /**
     * Decodes an NRZ-L signal back to binary data
     */
    public static String decodeNRZL(int[] signal) {
        StringBuilder binaryData = new StringBuilder();
        
        for (int level : signal) {
            binaryData.append(level == HIGH ? "1" : "0");
        }
        
        return binaryData.toString();
    }
    
    /**
     * Decodes an NRZ-I signal back to binary data
     */
    public static String decodeNRZI(int[] signal) {
        StringBuilder binaryData = new StringBuilder();
        
        // First bit is special case
        binaryData.append("0"); // Assume first bit is 0
        
        for (int i = 1; i < signal.length; i++) {
            // If there's a transition, it's a 1, otherwise it's a 0
            binaryData.append(signal[i] != signal[i-1] ? "1" : "0");
        }
        
        return binaryData.toString();
    }
    
    /**
     * Decodes a Manchester signal back to binary data
     */
    public static String decodeManchester(int[] signal) {
        StringBuilder binaryData = new StringBuilder();
        
        // Manchester encoding has two transitions per bit
        for (int i = 0; i < signal.length; i += 2) {
            if (i + 1 < signal.length) {
                if (signal[i] == LOW && signal[i+1] == HIGH) {
                    binaryData.append("1");
                } else if (signal[i] == HIGH && signal[i+1] == LOW) {
                    binaryData.append("0");
                }
            }
        }
        
        return binaryData.toString();
    }
    
    /**
     * Decodes a Differential Manchester signal back to binary data
     */
    public static String decodeDifferentialManchester(int[] signal) {
        StringBuilder binaryData = new StringBuilder();
        
        // Differential Manchester has at least two transitions per bit
        for (int i = 0; i < signal.length - 2; i += 2) {
            // Check if there's a transition at the beginning of the bit
            boolean transitionAtStart = (i == 0) || (signal[i] != signal[i-1]);
            
            // In Differential Manchester, a transition at the start means 0
            binaryData.append(transitionAtStart ? "0" : "1");
        }
        
        return binaryData.toString();
    }
    
    /**
     * Decodes an AMI signal back to binary data
     */
    public static String decodeAMI(int[] signal) {
        StringBuilder binaryData = new StringBuilder();
        
        for (int level : signal) {
            binaryData.append(level == ZERO ? "0" : "1");
        }
        
        return binaryData.toString();
    }
    
    /**
     * Decodes a B8ZS scrambled signal back to binary data
     */
    public static String decodeB8ZS(int[] signal) {
        // First, identify B8ZS patterns and replace them with 8 zeros
        int[] unscrambledSignal = signal.clone();
        
        for (int i = 0; i < signal.length - 7; i++) {
            // Check for B8ZS pattern: 000+-0-+ or 000-+0+-
            if ((i >= 3 && signal[i-3] != ZERO && signal[i] == ZERO && signal[i+1] == ZERO && signal[i+2] == ZERO &&
                 ((signal[i+3] == HIGH && signal[i+4] == LOW && signal[i+5] == ZERO && signal[i+6] == HIGH && signal[i+7] == LOW) ||
                  (signal[i+3] == LOW && signal[i+4] == HIGH && signal[i+5] == ZERO && signal[i+6] == LOW && signal[i+7] == HIGH)))) {
                
                // Replace the pattern with 8 zeros
                for (int j = 0; j < 8; j++) {
                    unscrambledSignal[i+j] = ZERO;
                }
                
                // Skip the processed pattern
                i += 7;
            }
        }
        
        // Then decode the unscrambled AMI signal
        return decodeAMI(unscrambledSignal);
    }
    
    /**
     * Decodes an HDB3 scrambled signal back to binary data
     */
    public static String decodeHDB3(int[] signal) {
        // First, identify HDB3 patterns and replace them with 4 zeros
        int[] unscrambledSignal = signal.clone();
        
        for (int i = 0; i < signal.length - 3; i++) {
            // Check for HDB3 B00V pattern (B and V have the same polarity)
            if (i + 3 < signal.length && 
                signal[i] != ZERO && signal[i+1] == ZERO && signal[i+2] == ZERO && signal[i+3] == signal[i]) {
                
                // Replace the pattern with 4 zeros
                for (int j = 0; j < 4; j++) {
                    unscrambledSignal[i+j] = ZERO;
                }
                
                // Skip the processed pattern
                i += 3;
            }
            // Check for HDB3 000V pattern (V violates AMI rule)
            else if (i > 0 && i + 3 < signal.length && 
                     signal[i] == ZERO && signal[i+1] == ZERO && signal[i+2] == ZERO && 
                     signal[i+3] != ZERO && 
                     ((signal[i-1] == HIGH && signal[i+3] == HIGH) || (signal[i-1] == LOW && signal[i+3] == LOW))) {
                
                // Replace the pattern with 4 zeros
                for (int j = 0; j < 4; j++) {
                    unscrambledSignal[i+j] = ZERO;
                }
                
                // Skip the processed pattern
                i += 3;
            }
        }
        
        // Then decode the unscrambled AMI signal
        return decodeAMI(unscrambledSignal);
    }
}