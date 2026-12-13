import java.util.Arrays;
import java.util.HashMap;

/*
 * LeetCode 220 - Contains Duplicate III (Hard)
 *
 * Given an integer array nums and two integers indexDiff and valueDiff, return
 * true if there are two distinct indices i and j such that:
 *   abs(i - j) <= indexDiff   and   abs(nums[i] - nums[j]) <= valueDiff
 *
 * Time:  -
 * Space: -
 */
public class ContainsDuplicateIII {

    public boolean containsNearbyAlmostDuplicate(int[] nums, int indexDiff, int valueDiff) {
        HashMap<Integer, Integer> seen = new HashMap<>();
        for(int i =0; i < nums.length; i++) {
            Integer previous = seen.put(nums[i], i);
            
        }
        return false;
    }

    // ---------- Test runner: Run / Debug this file ----------
    public static void main(String[] args) {
        ContainsDuplicateIII sol = new ContainsDuplicateIII();

        check(sol, new int[] {1, 2, 3, 1}, 3, 0, true);
        check(sol, new int[] {1, 5, 9, 1, 5, 9}, 2, 3, false);
        check(sol, new int[] {1, 2, 3, 1}, 2, 0, false);
        check(sol, new int[] {2147483647, -2147483648}, 1, 1, false);   // overflow check
    }

    private static void check(ContainsDuplicateIII sol, int[] nums, int indexDiff, int valueDiff, boolean expected) {
        boolean actual = sol.containsNearbyAlmostDuplicate(nums, indexDiff, valueDiff);
        String status = actual == expected ? "PASS" : "FAIL";
        System.out.printf("%s  nums=%s  indexDiff=%d  valueDiff=%d  expected=%b  got=%b%n",
                status, Arrays.toString(nums), indexDiff, valueDiff, expected, actual);
    }
}
