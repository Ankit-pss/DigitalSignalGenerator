# Digital Signal Generator - Specification Report

## Language and Libraries Used

- **Programming Language**: Java
- **Libraries**:
  - Java Swing (for GUI)
  - Java AWT (for graphics and visualization)
  - Java Standard Library

## Assumptions

1. **Input Assumptions**:
   - Digital input consists of valid binary data (0s and 1s only)
   - Analog input consists of comma-separated decimal values
   - Input size is limited to reasonable amounts that can be processed and displayed

2. **Visualization Assumptions**:
   - Signal visualization is scaled to fit the display area
   - Voltage levels are represented as: +1 (high), 0 (neutral), -1 (low)
   - Time axis is uniformly divided based on the number of bits

3. **Processing Assumptions**:
   - For PCM, quantization levels are powers of 2 based on the number of bits
   - For Delta Modulation, the step size remains constant throughout the process
   - For scrambling schemes, standard B8ZS and HDB3 rules are followed

## How to Run the Code

1. **Prerequisites**:
   - Java Development Kit (JDK) 8 or higher installed

2. **Compilation**:
   ```
   javac *.java
   ```

3. **Execution**:
   ```
   java DigitalSignalGenerator
   ```

4. **User Interface Navigation**:
   - The application starts with a welcome screen
   - Choose between digital or analog input
   - Follow the on-screen instructions to configure parameters
   - View the results including signal visualization
   - Optionally decode the signal

## Implementation Details

### Time Complexity Optimizations

1. **Palindrome Finding**:
   - Implemented Manacher's algorithm for O(n) time complexity
   - Also provided a simpler O(n²) implementation for comparison

2. **Scrambling Detection**:
   - Optimized B8ZS and HDB3 detection with linear time complexity
   - Used efficient pattern matching for consecutive zeros

### Modulation Techniques

1. **Pulse Code Modulation (PCM)**:
   - Implemented with configurable sampling rate and quantization bits
   - Normalization of analog values to fit within quantization levels

2. **Delta Modulation (DM)**:
   - Implemented with configurable step size
   - Tracks changes in the analog signal rather than absolute values

### Line Coding Schemes

All standard line coding schemes are implemented with proper voltage level transitions:
- NRZ-L: Direct mapping of bits to voltage levels
- NRZ-I: Transition-based encoding with changes for 1s
- Manchester: Mid-bit transitions with phase encoding
- Differential Manchester: Transition-based with guaranteed mid-bit transitions
- AMI: Three-level coding with alternating polarity for 1s

### Scrambling Schemes

- B8ZS: Substitutes eight consecutive zeros with a specific pattern
- HDB3: Substitutes four consecutive zeros with violation patterns

## References

1. Sklar, B. (2001). Digital Communications: Fundamentals and Applications (2nd ed.). Prentice Hall.
2. Proakis, J. G., & Salehi, M. (2008). Digital Communications (5th ed.). McGraw-Hill.
3. Oracle. (n.d.). Java Swing Tutorial. https://docs.oracle.com/javase/tutorial/uiswing/
4. Manacher, G. (1975). A New Linear-Time "On-Line" Algorithm for Finding the Smallest Initial Palindrome of a String. Journal of the ACM, 22(3), 346-351.
5. Stallings, W. (2014). Data and Computer Communications (10th ed.). Pearson.