import java.util.ArrayList;
import java.util.List;

/*
 * LeetCode 271 - Encode and Decode Strings (Medium, premium)
 *
 * Design an algorithm to encode a list of strings into a single string, and
 * decode that string back into the original list. The strings may contain any
 * characters, including the ones you would use as a separator.
 *
 * Approach: length prefix. For each string, write its length, then a '#', then
 * the string itself. Example: ["hi", "a#b"] -> "2#hi3#a#b".
 *   Decoding reads digits until '#' to get the length, then takes exactly that
 *   many characters. Because the length is known, the string can contain '#'
 *   or digits without confusing the decoder.
 *
 * Time:  O(total characters) for both encode and decode
 * Space: O(total characters) for the encoded string and the output list
 */
public class EncodeAndDecodeStrings {

    public String encode(List<String> strs) {
        StringBuilder sb = new StringBuilder();
        for (String s : strs) {
            sb.append(s.length()).append('#').append(s);
        }
        return sb.toString();
    }

    public List<String> decode(String str) {
        List<String> result = new ArrayList<>();
        int i = 0;
        while (i < str.length()) {
            // Read the length: digits up to '#'
            int hash = str.indexOf('#', i);
            int length = Integer.parseInt(str.substring(i, hash));

            // The string starts right after '#' and has exactly 'length' characters
            int start = hash + 1;
            result.add(str.substring(start, start + length));
            i = start + length;
        }
        return result;
    }

    // ---------- Test runner: Run / Debug this file ----------
    public static void main(String[] args) {
        EncodeAndDecodeStrings sol = new EncodeAndDecodeStrings();

        check(sol, List.of("Hello", "World"));
        check(sol, List.of("a#b", "3#x", "#"));   // separators and digits inside strings
        check(sol, List.of("", "", "x", ""));     // empty strings
        check(sol, List.of());                    // empty list
        check(sol, List.of("12345678901234567890abcdefghijklmnopqrstuvwxyz"));
    }

    private static void check(EncodeAndDecodeStrings sol, List<String> input) {
        String encoded = sol.encode(input);
        List<String> decoded = sol.decode(encoded);
        boolean pass = decoded.equals(input);
        System.out.printf("%s  input=%s  encoded=\"%s\"  decoded=%s%n",
                pass ? "PASS" : "FAIL", input, encoded, decoded);
    }
}
