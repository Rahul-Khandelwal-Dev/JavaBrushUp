import java.util.Arrays;

/*
 * LeetCode 238 - Product of Array Except Self (Medium)
 *
 * Given an integer array nums, return an array answer such that answer[i] is
 * equal to the product of all the elements of nums except nums[i]. You must
 * solve it in O(n) time without using division.
 *
 * Approach: prefix and suffix products.
 *   - Pass 1 (left to right): answer[i] = product of everything to the left of i.
 *   - Pass 2 (right to left): multiply each answer[i] by the product of
 *     everything to the right of i, kept in a running variable.
 * The output array is the only extra storage, so no separate prefix or
 * suffix arrays are needed.
 *
 * Time:  O(n)
 * Space: O(1) extra, not counting the output array
 */
public class ProductOfArrayExceptSelf {

    public int[] productExceptSelf(int[] nums) {
        int n = nums.length;
        int[] answer = new int[n];

        // Pass 1: answer[i] = product of nums[0..i-1]
        answer[0] = 1;
        for (int i = 1; i < n; i++) {
            answer[i] = answer[i - 1] * nums[i - 1];
        }

        // Pass 2: multiply by product of nums[i+1..n-1]
        int suffix = 1;
        for (int i = n - 1; i >= 0; i--) {
            answer[i] *= suffix;
            suffix *= nums[i];
        }
        return answer;
    }

    // ---------- Test runner: Run / Debug this file ----------
    public static void main(String[] args) {
        ProductOfArrayExceptSelf sol = new ProductOfArrayExceptSelf();

        check(sol, new int[]{1, 2, 3, 4}, new int[]{24, 12, 8, 6});
        check(sol, new int[]{-1, 1, 0, -3, 3}, new int[]{0, 0, 9, 0, 0});
        check(sol, new int[]{2, 3}, new int[]{3, 2});
        check(sol, new int[]{0, 0}, new int[]{0, 0});
    }

    private static void check(ProductOfArrayExceptSelf sol, int[] nums, int[] expected) {
        int[] actual = sol.productExceptSelf(nums);
        String status = Arrays.equals(actual, expected) ? "PASS" : "FAIL";
        System.out.printf("%s  nums=%s  expected=%s  got=%s%n",
                status, Arrays.toString(nums), Arrays.toString(expected), Arrays.toString(actual));
    }
}
