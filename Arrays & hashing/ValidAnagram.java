import java.util.Arrays;

/*
 * LeetCode 242 - Valid Anagram (Easy)
 *
 * Given two strings s and t, return true if t is an anagram of s, and false
 * otherwise. An anagram uses the same characters with the same frequencies,
 * in any order.
 *
 * Time:  -
 * Space: -
 */
public class ValidAnagram {

    public boolean isAnagram(String s, String t) {
        if(s.length() != t.length()) return false;
        int[] count = new int[26];
        for(int i=0; i< s.length();i++) {
            count[s.charAt(i) - 'a']++;
            count[t.charAt(i) - 'a']--;
        }
        for(int c: count) {
            if(c != 0) {
                return false;
            }
        }
        return true;
    }

    // ---------- Test runner: Run / Debug this file ----------
    public static void main(String[] args) {
        ValidAnagram sol = new ValidAnagram();

        check(sol, "anagram", "nagaram", true);
        check(sol, "rat", "car", false);
        check(sol, "a", "ab", false);     // different lengths
        check(sol, "", "", true);         // empty strings
    }

    private static void check(ValidAnagram sol, String s, String t, boolean expected) {
        boolean actual = sol.isAnagram(s, t);
        String status = actual == expected ? "PASS" : "FAIL";
        System.out.printf("%s  s=\"%s\"  t=\"%s\"  expected=%b  got=%b%n",
                status, s, t, expected, actual);
    }
}
