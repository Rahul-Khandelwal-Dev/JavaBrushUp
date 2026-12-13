import java.util.HashSet;
import java.util.Set;

/*
 * LeetCode 128 - Longest Consecutive Sequence (Medium)
 *
 * Given an unsorted array of integers nums, return the length of the longest
 * sequence of consecutive integers. The sequence does not need to be
 * contiguous in the array. Must run in O(n) time.
 *
 * Approach: put all numbers in a HashSet for O(1) lookups. For each number,
 * only start counting if num - 1 is NOT in the set, meaning num is the start
 * of a sequence. Then keep adding 1 while the next number exists. Each number
 * is counted at most once from its sequence start, so the total work is O(n).
 *
 * Time:  O(n)
 * Space: O(n)  for the set
 */
public class LongestConsecutiveSequence {

    public int longestConsecutive(int[] nums) {
        Set<Integer> sett = new HashSet<>();
        for(int n : nums) {
            sett.add(n);
        }

        int best = 0 ; 
        for(int num : sett) {
            if(sett.contains(num - 1)) continue;

            int length = 1;
            while(sett.contains(num + length)) {
                length++;
            }

            best = Math.max(length, best);

        }
        return best;
    }

    // ---------- Test runner: Run / Debug this file ----------
    public static void main(String[] args) {
        LongestConsecutiveSequence sol = new LongestConsecutiveSequence();

        check(sol, new int[]{100, 4, 200, 1, 3, 2}, 4);
        check(sol, new int[]{0, 3, 7, 2, 5, 8, 4, 6, 0, 1}, 9);
        check(sol, new int[]{}, 0);
        check(sol, new int[]{1, 2, 0, 1}, 3);
        check(sol, new int[]{5, 5, 5}, 1);
    }

    private static void check(LongestConsecutiveSequence sol, int[] nums, int expected) {
        int actual = sol.longestConsecutive(nums);
        String status = actual == expected ? "PASS" : "FAIL";
        System.out.printf("%s  nums=%s  expected=%d  got=%d%n",
                status, java.util.Arrays.toString(nums), expected, actual);
    }
}
