import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/*
 * LeetCode 49 - Group Anagrams (Medium)
 *
 * Given an array of strings strs, group the anagrams together. You can return
 * the answer in any order.
 *
 * Approach: anagrams have the same letters, so their sorted form is identical.
 * Use the sorted word as a key in a HashMap and collect the words under it.
 *
 * Time:  O(n * k log k)  n = number of words, k = max word length
 * Space: O(n * k)        for the map and the output
 */
public class GroupAnagrams {

    public List<List<String>> groupAnagrams(String[] strs) {
        HashMap<String, List<String>> count = new HashMap<>();
        for(String str : strs) {
            char[] charArray = str.toCharArray();
            Arrays.sort(charArray);
            String key = new String(charArray);
            count.computeIfAbsent(key, k -> new ArrayList<>()).add(str);
        }
        return new ArrayList<>(count.values());
    }

    // ---------- Test runner: Run / Debug this file ----------
    public static void main(String[] args) {
        GroupAnagrams sol = new GroupAnagrams();

        check(sol,
              new String[]{"eat", "tea", "tan", "ate", "nat", "bat"},
              List.of(List.of("bat"), List.of("nat", "tan"), List.of("ate", "eat", "tea")));
        check(sol,
              new String[]{""},
              List.of(List.of("")));
        check(sol,
              new String[]{"a"},
              List.of(List.of("a")));
        check(sol,
              new String[]{"abc", "bca", "xyz"},
              List.of(List.of("abc", "bca"), List.of("xyz")));
    }

    // Groups can come back in any order, and words inside a group can too,
    // so compare after normalising both sides.
    private static void check(GroupAnagrams sol, String[] input, List<List<String>> expected) {
        List<List<String>> actual = sol.groupAnagrams(input);
        boolean pass = normalise(actual).equals(normalise(expected));
        System.out.printf("%s  input=%s  got=%s%n",
                pass ? "PASS" : "FAIL", Arrays.toString(input), actual);
    }

    private static List<String> normalise(List<List<String>> groups) {
        List<String> out = new ArrayList<>();
        for (List<String> g : groups) {
            List<String> copy = new ArrayList<>(g);
            copy.sort(null);
            out.add(copy.toString());
        }
        out.sort(null);
        return out;
    }
}
