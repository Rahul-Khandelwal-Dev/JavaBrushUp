import java.util.Arrays;
import java.util.HashMap;

/*
 * LeetCode 219 - Contains Duplicate II (Easy)
 *
 * Given an integer array nums and an integer k, return true if there are two
 * distinct indices i and j such that nums[i] == nums[j] and abs(i - j) <= k.
 *
 * Time:  -
 * Space: -
 */
public class ContainsDuplicateII {

    // FIRST ATTEMPT
    // public boolean containsNearbyDuplicate(int[] nums, int k) {
    //     HashMap<Integer,Integer> seen = new HashMap<>();
    //     for(int i = 0; i < nums.length; i++) {
    //         if(seen.containsKey(nums[i])) {
    //             if(k >= i - seen.get(nums[i])) {
    //                 return true;
    //             }
    //         }
    //         seen.put(nums[i], i);
    //     }
    //     return false;
    // }

        public boolean containsNearbyDuplicate(int[] nums, int k) {
        HashMap<Integer,Integer> seen = new HashMap<>();
        for(int i=0; i <nums.length;i++) {
            Integer previous = seen.put(nums[i], i);
            if(previous != null && k >= i - previous) {
                return true;
            }
        }
        return false;
    }

    // ---------- Test runner: Run / Debug this file ----------
    public static void main(String[] args) {
        ContainsDuplicateII sol = new ContainsDuplicateII();

        check(sol, new int[] {1, 2, 3, 1}, 3, true);
        check(sol, new int[] {1, 0, 1, 1}, 1, true);
        check(sol, new int[] {1, 2, 3, 1, 2, 3}, 2, false);
    }

    private static void check(ContainsDuplicateII sol, int[] nums, int k, boolean expected) {
        boolean actual = sol.containsNearbyDuplicate(nums, k);
        String status = actual == expected ? "PASS" : "FAIL";
        System.out.printf("%s  nums=%s  k=%d  expected=%b  got=%b%n",
                status, Arrays.toString(nums), k, expected, actual);
    }
}
