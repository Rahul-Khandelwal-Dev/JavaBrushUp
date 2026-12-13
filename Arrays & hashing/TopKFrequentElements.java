import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

/*
 * LeetCode 347 - Top K Frequent Elements (Medium)
 *
 * Given an integer array nums and an integer k, return the k most frequent
 * elements. You may return the answer in any order.
 *
 * Approach: count each number with a HashMap, then sort the map entries by
 * count (highest first) and take the first k keys.
 *
 * Time:  O(n + m log m)   m = number of distinct values (m <= n)
 * Space: O(m)             for the map and the sorted entry list
 */
public class TopKFrequentElements {

    public int[] topKFrequent(int[] nums, int k) {
        Map<Integer, Integer> group = new HashMap<>();
        for(int n : nums) {
            group.put(n, group.getOrDefault(n, 0) +1);
        }

        ArrayList<Map.Entry<Integer,Integer>> arrayList = new ArrayList<>(group.entrySet());
        arrayList.sort((a,b) -> b.getValue() - a.getValue() );
    
        int[] results = new int[k];
        for(int i = 0; i < k; i++) {
            
            results[i] = arrayList.get(i).getKey();
        }
        return results;
    }

    


    // ---------- Test runner: Run / Debug this file ----------
    public static void main(String[] args) {
        TopKFrequentElements sol = new TopKFrequentElements();

        check(sol, new int[]{1, 1, 1, 2, 2, 3}, 2, new int[]{1, 2});
        check(sol, new int[]{1}, 1, new int[]{1});
        check(sol, new int[]{4, 4, 4, 5, 5, 6, 6, 6, 6}, 1, new int[]{6});
        check(sol, new int[]{7, 7, 8, 8, 9}, 2, new int[]{7, 8});
    }

    // The answer may come back in any order, so compare sorted copies.
    private static void check(TopKFrequentElements sol, int[] nums, int k, int[] expected) {
        int[] actual = sol.topKFrequent(nums, k);
        int[] a = actual.clone();
        int[] e = expected.clone();
        Arrays.sort(a);
        Arrays.sort(e);
        boolean pass = Arrays.equals(a, e);
        System.out.printf("%s  nums=%s  k=%d  expected=%s  got=%s%n",
                pass ? "PASS" : "FAIL", Arrays.toString(nums), k,
                Arrays.toString(expected), Arrays.toString(actual));
    }
}
