import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;

/*
 * LeetCode 217 - Contains Duplicate (Easy)
 *
 * Given an integer array nums, return true if any value appears at least
 * twice, and false if every element is distinct.
 *
 * Pattern: HashSet "seen before?" check.
 *   Walk the array; if the number is already in the set we found a duplicate.
 *   Set.add() returns false when the value already exists, so one call does
 *   both the check and the insert.
 *
 * Time:  O(n)  - one pass, O(1) average per set operation
 * Space: O(n)  - the set can hold every element in the worst case
 *
 * Alternative: sort, then compare neighbours -> O(n log n) time, O(1) extra space.
 */
public class ContainsDuplicate {
    // FIRST ATTEMPT 
    // public boolean containsDuplicate(int[] nums) {
    //             HashMap<Integer, Integer> seen = new HashMap<>();
    //     for(int i = 0 ; i < nums.length; i++)
    //     {
    //         if(seen.containsKey(nums[i])) 
    //         {
    //             return true;
    //         }
    //         seen.put(nums[i], seen.get(nums[i] +1 ));
    //     }
    //     return false;
    // }


        public boolean containsDuplicate(int[] nums) {
            HashSet<Integer> seen = new HashSet<>();
            for(int num : nums)
            {
                if(!seen.add(num)) {
                    return true;
                }
            }
            return false;

    }

    // ---------- Test runner: Run / Debug this file ----------
    public static void main(String[] args) {
        ContainsDuplicate sol = new ContainsDuplicate();

        check(sol, new int[] {1, 2, 3, 1}, true);
        check(sol, new int[] {1, 2, 3, 4}, false);
        check(sol, new int[] {1, 1, 1, 3, 3, 4, 3, 2, 4, 2}, true);
        check(sol, new int[] {}, false);
        check(sol, new int[] {7}, false);
    }

    private static void check(ContainsDuplicate sol, int[] nums, boolean expected) {
        boolean actual = sol.containsDuplicate(nums);
        String status = actual == expected ? "PASS" : "FAIL";
        System.out.printf("%s  nums=%s  expected=%b  got=%b%n",
                status, Arrays.toString(nums), expected, actual);
    }
}
