# Digital Signal Generator

This Java application implements a digital signal generator with various line coding schemes and modulation techniques.

## Features

- **Line Coding Schemes**:
  - NRZ-L (Non-Return to Zero - Level)
  - NRZ-I (Non-Return to Zero - Invert)
  - Manchester
  - Differential Manchester
  - AMI (Alternate Mark Inversion)

- **Scrambling Schemes** (for AMI):
  - B8ZS (Bipolar with 8 Zeros Substitution)
  - HDB3 (High Density Bipolar 3 zeros)

- **Modulation Techniques**:
  - PCM (Pulse Code Modulation)
  - DM (Delta Modulation)

- **Additional Features**:
  - Finding the longest palindrome in the data stream
  - Signal visualization
  - Decoding functionality

## Requirements

- Java Development Kit (JDK) 8 or higher
- Java Swing (included in JDK)

## How to Compile and Run

1. Navigate to the project directory:
   ```
   cd "path/to/dc project"
   ```

2. Compile all Java files:
   ```
   javac *.java
   ```

3. Run the application:
   ```
   java DigitalSignalGenerator
   ```

## Usage Instructions

1. **Select Input Type**:
   - Choose between Digital Input or Analog Input

2. **For Digital Input**:
   - Enter binary data (0s and 1s)
   - Select a line coding scheme
   - If AMI is selected, choose whether to use scrambling and select a scrambling type

3. **For Analog Input**:
   - Enter comma-separated analog values
   - Select a modulation technique (PCM or Delta Modulation)
   - Configure modulation parameters
   - Select a line coding scheme for the digital output
   - If AMI is selected, choose whether to use scrambling

4. **View Results**:
   - The application will display:
     - Input data
     - Longest palindrome in the data stream
     - Visualization of the digital signal
     - Scrambled signal (if applicable)

5. **Decode Signal** (Optional):
   - Click the "Decode Signal" button to decode the signal back to binary data

## Implementation Details

- The application uses Java Swing for the user interface
- Signal visualization is implemented using Java 2D graphics
- Efficient algorithms are used for finding the longest palindrome (Manacher's algorithm)
- Modulation techniques are implemented with proper quantization and sampling

## File Structure

- `DigitalSignalGenerator.java`: Main application class with UI
- `LineCoding.java`: Implementation of line coding schemes
- `Modulation.java`: Implementation of modulation techniques
- `PalindromeUtil.java`: Utility for finding palindromes
- `SignalVisualizer.java`: Signal visualization component

## Acknowledgments

This project was created as part of a digital communications course assignment.