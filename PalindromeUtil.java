/**
 * Utility class for finding palindromes in binary data streams
 */
public class PalindromeUtil {
    
    /**
     * Finds the longest palindrome in a binary data stream using Manacher's algorithm
     * Time complexity: O(n)
     * 
     * @param s The binary data stream
     * @return The longest palindrome substring
     */
    public static String findLongestPalindrome(String s) {
        if (s == null || s.length() < 1) return "";
        
        // Preprocess the string to handle even length palindromes
        String processed = preprocess(s);
        
        int n = processed.length();
        int[] p = new int[n]; // p[i] = radius of palindrome centered at i
        int center = 0, right = 0;
        
        for (int i = 1; i < n - 1; i++) {
            if (right > i) {
                p[i] = Math.min(right - i, p[2 * center - i]);
            }
            
            // Expand around center i
            while (i + p[i] + 1 < n && i - p[i] - 1 >= 0 && 
                   processed.charAt(i + p[i] + 1) == processed.charAt(i - p[i] - 1)) {
                p[i]++;
            }
            
            // If palindrome centered at i expands past right,
            // adjust center and right boundary
            if (i + p[i] > right) {
                center = i;
                right = i + p[i];
            }
        }
        
        // Find the maximum element in p
        int maxLen = 0;
        int centerIndex = 0;
        for (int i = 1; i < n - 1; i++) {
            if (p[i] > maxLen) {
                maxLen = p[i];
                centerIndex = i;
            }
        }
        
        // Extract the palindrome
        return s.substring((centerIndex - maxLen) / 2, (centerIndex + maxLen) / 2);
    }
    
    /**
     * Preprocesses the string by adding special characters
     * This allows the algorithm to handle both odd and even length palindromes
     */
    private static String preprocess(String s) {
        if (s == null || s.length() == 0) return "^$";
        
        StringBuilder sb = new StringBuilder();
        sb.append("^"); // Start sentinel
        
        for (char c : s.toCharArray()) {
            sb.append("#").append(c);
        }
        
        sb.append("#$"); // End sentinel
        return sb.toString();
    }
    
    /**
     * Alternative implementation using expand around center technique
     * Time complexity: O(n²)
     */
    public static String findLongestPalindromeSimple(String s) {
        if (s == null || s.length() < 1) return "";
        
        int start = 0, maxLength = 1;
        
        // Expand around center technique
        for (int i = 0; i < s.length(); i++) {
            // Odd length palindromes
            int len1 = expandAroundCenter(s, i, i);
            // Even length palindromes
            int len2 = expandAroundCenter(s, i, i + 1);
            
            int len = Math.max(len1, len2);
            if (len > maxLength) {
                maxLength = len;
                start = i - (len - 1) / 2;
            }
        }
        
        return s.substring(start, start + maxLength);
    }
    
    private static int expandAroundCenter(String s, int left, int right) {
        while (left >= 0 && right < s.length() && s.charAt(left) == s.charAt(right)) {
            left--;
            right++;
        }
        return right - left - 1;
    }
}