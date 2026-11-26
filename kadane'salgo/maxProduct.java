// 152. Maximum Product Subarray
// Medium
//
// Given an integer array nums, find a subarray that has the largest product,
// and return the product.
//
// Example 1:
// Input:  nums = [2,3,-2,4]
// Output: 6
// Explanation: [2,3] has the largest product 6.
//
// Example 2:
// Input:  nums = [-2,0,-1]
// Output: 0
// Explanation: The result cannot be 2, because [-2,-1] is not a subarray.
//
// Constraints:
// 1 <= nums.length <= 2 * 10^4
// -10 <= nums[i] <= 10
// The product of any subarray of nums is guaranteed to fit in a 32-bit integer.

class Solution {

    private static int max(int a, int b, int c) {
        return Math.max(a, Math.max(b, c));
    }

    private static int min(int a, int b, int c) {
        return Math.min(a, Math.min(b, c));
    }

    // Kadane's, but the state is a pair instead of a single value.
    //
    // For sums one running value is enough, because addition is monotonic: the
    // best prefix stays the best prefix. Multiplication is not - multiplying
    // by a negative flips the ordering, so the most negative running product
    // is one negative element away from being the most positive. A large
    // negative prefix is not garbage to discard, it is a liability that can
    // flip into an asset, so both ends of the range are carried and the next
    // element decides which one matters.
    //
    // Three candidates per step, not two. nums[i] on its own is the restart
    // branch, and it is what makes zeros work: at a zero every product
    // candidate collapses to 0, correctly ending any subarray that crosses it,
    // and the run restarts cleanly at the next element because nums[i] alone
    // is in the running. Zero-separated blocks need no special casing.
    //
    // temp is load-bearing: both new values must be computed from the OLD
    // currMax and currMin. Assigning currMax first and then reusing it in the
    // currMin line feeds a fresh value into a stale formula, and is wrong on
    // any input with negatives.
    //
    // ─── Complexity ─────────────────────────────────────────────────────────
    // Time:  O(n) - one pass, constant work per element.
    // Space: O(1) - three scalars.
    //
    // int is safe here only because of the stated guarantee: currMax and
    // currMin are by construction products of subarrays, so if every subarray
    // product fits in 32 bits then so do the intermediates. Without that
    // guarantee the intermediates are what overflow first, and they need long.
    public int maxProduct(int[] nums) {

        int currMax = nums[0]; // largest product of a subarray ending at i
        int currMin = nums[0]; // smallest - kept because a negative flips them
        int best = nums[0];

        for (int i = 1; i < nums.length; i++) {

            int temp = max(nums[i], nums[i] * currMax, nums[i] * currMin);
            currMin = min(nums[i], nums[i] * currMax, nums[i] * currMin);
            currMax = temp;

            best = Math.max(best, currMax);
        }

        return best;
    }

    public static void main(String[] args) {
        Solution s = new Solution();

        System.out.println(s.maxProduct(new int[] { 2, 3, -2, 4 }));          // 6
        System.out.println(s.maxProduct(new int[] { -2, 0, -1 }));            // 0

        // 6 * -3 * -10. The winner comes out of currMin twice on the way,
        // which is the trace walked through in INSIGHTS.md.
        System.out.println(s.maxProduct(new int[] { -2, 6, -3, -10, 0, 2 })); // 180

        // Odd count of negatives, and a single element.
        System.out.println(s.maxProduct(new int[] { -2, 3, -4 }));            // 24
        System.out.println(s.maxProduct(new int[] { -3 }));                   // -3
    }
}
