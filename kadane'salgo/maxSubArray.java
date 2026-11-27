// 53. Maximum Subarray
// Medium
//
// Given an integer array nums, find the subarray with the largest sum, and
// return its sum.
//
// A subarray is a contiguous non-empty sequence of elements within an array.
//
// Example 1:
// Input:  nums = [-2,1,-3,4,-1,2,1,-5,4]
// Output: 6
// Explanation: The subarray [4,-1,2,1] has the largest sum 6.
//
// Example 2:
// Input:  nums = [1]
// Output: 1
// Explanation: The subarray [1] has the largest sum 1.
//
// Example 3:
// Input:  nums = [5,4,-1,7,8]
// Output: 23
// Explanation: The subarray [5,4,-1,7,8] has the largest sum 23.
//
// Constraints:
// 1 <= nums.length <= 10^5
// -10^4 <= nums[i] <= 10^4

class Solution {

    // Kadane's algorithm. The DP state is the best subarray that ends exactly
    // at i, which is what makes the recurrence local: such a subarray either
    // starts at i, or it is the best one ending at i - 1 extended by nums[i].
    // There is no third option, so one comparison settles each step.
    //
    // curr is that running "ending here" value and is allowed to fall; best is
    // the maximum ever seen and only grows. Keeping them separate is the whole
    // algorithm - curr + nums[i] losing to nums[i] alone is the same as saying
    // a negative prefix is a liability, so the subarray restarts at i.
    //
    // Both are seeded from nums[0] rather than 0. Seeding best = 0 returns 0
    // on an all-negative array, where the answer is the largest single element.
    //
    // ─── Complexity ─────────────────────────────────────────────────────────
    // Time:  O(n) - one pass, constant work per element.
    // Space: O(1) - two scalars; no dp[] table, though this is still DP.
    //
    // int is enough for the running sum: 10^5 elements of magnitude 10^4 cap
    // any subarray sum at 10^9, inside int's 2.1 * 10^9 range.
    public int maxSubArray(int[] nums) {

        int curr = nums[0];
        int best = nums[0];

        for (int i = 1; i < nums.length; i++) {
            curr = Math.max(nums[i], curr + nums[i]); // restart or extend
            best = Math.max(best, curr);
        }

        return best;
    }

    // Same scan, reporting where the winning subarray sits. The only addition
    // is that the restart branch is also where the start index moves: when the
    // prefix is dropped, the candidate window begins at i.
    //
    // Returns { sum, startIndex, endIndex }.
    //
    // ─── Complexity ─────────────────────────────────────────────────────────
    // Time:  O(n) - unchanged.
    // Space: O(1) - three more ints, plus the 3-element result.
    public int[] maxSubArrayRange(int[] nums) {

        int curr = nums[0];
        int best = nums[0];
        int start = 0, bestStart = 0, bestEnd = 0;

        for (int i = 1; i < nums.length; i++) {

            if (nums[i] > curr + nums[i]) {
                curr = nums[i];
                start = i; // prefix dropped, so the window restarts here
            } else {
                curr = curr + nums[i];
            }

            if (curr > best) {
                best = curr;
                bestStart = start;
                bestEnd = i;
            }
        }

        return new int[] { best, bestStart, bestEnd };
    }

    public static void main(String[] args) {
        Solution s = new Solution();

        System.out.println(s.maxSubArray(new int[] { -2, 1, -3, 4, -1, 2, 1, -5, 4 })); // 6
        System.out.println(s.maxSubArray(new int[] { 1 }));                             // 1
        System.out.println(s.maxSubArray(new int[] { 5, 4, -1, 7, 8 }));                // 23

        // All negative - the case that catches a `best = 0` seed.
        System.out.println(s.maxSubArray(new int[] { -5, -2, -9 }));                    // -2

        int[] range = s.maxSubArrayRange(new int[] { -2, 1, -3, 4, -1, 2, 1, -5, 4 });
        System.out.println(range[0] + " at [" + range[1] + ", " + range[2] + "]");      // 6 at [3, 6]
    }
}


class Solution {
    public int maxSubArray(int[] nums) {
        int maxSum = nums[0];
        int res = nums[0];

        for(int i = 1; i < nums.length; i++){
            maxSum = Math.max(nums[i], maxSum + nums[i]);
            res = Math.max(maxSum,res);
        }
        return res;
    }
}