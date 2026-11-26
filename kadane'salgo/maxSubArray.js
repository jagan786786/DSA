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
//
// Example 3:
// Input:  nums = [5,4,-1,7,8]
// Output: 23
//
// Constraints:
// 1 <= nums.length <= 10^5
// -10^4 <= nums[i] <= 10^4

/**
 * Kadane's algorithm. The DP state is the best subarray that ends exactly at
 * i, which is what makes the recurrence local: such a subarray either starts
 * at i, or it is the best one ending at i - 1 extended by nums[i]. There is no
 * third option, so one comparison settles each step.
 *
 * curr is that running "ending here" value and is allowed to fall; best is the
 * maximum ever seen and only grows. curr + nums[i] losing to nums[i] alone is
 * the same as saying a negative prefix is a liability, so the subarray
 * restarts at i.
 *
 * Both are seeded from nums[0] rather than 0. Seeding best = 0 returns 0 on an
 * all-negative array, where the answer is the largest single element.
 *
 * ─── Complexity ─────────────────────────────────────────────────────────────
 * Time:  O(n) - one pass, constant work per element.
 * Space: O(1) - two scalars; no dp[] table, though this is still DP.
 *
 * No overflow concern here at all: the Java twin leans on a subarray sum
 * capping at 10^9, while doubles hold every value these inputs can produce
 * exactly.
 *
 * @param {number[]} nums
 * @return {number}
 */
var maxSubArray = function (nums) {
    let curr = nums[0];
    let best = nums[0];

    for (let i = 1; i < nums.length; i++) {
        curr = Math.max(nums[i], curr + nums[i]); // restart or extend
        best = Math.max(best, curr);
    }

    return best;
};

/**
 * Same scan, reporting where the winning subarray sits. The only addition is
 * that the restart branch is also where the start index moves: when the prefix
 * is dropped, the candidate window begins at i.
 *
 * ─── Complexity ─────────────────────────────────────────────────────────────
 * Time:  O(n) - unchanged.
 * Space: O(1) - three more numbers, plus the returned object.
 *
 * @param {number[]} nums
 * @return {{sum: number, start: number, end: number}}
 */
var maxSubArrayRange = function (nums) {
    let curr = nums[0];
    let best = nums[0];
    let start = 0;
    let bestStart = 0;
    let bestEnd = 0;

    for (let i = 1; i < nums.length; i++) {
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

    return { sum: best, start: bestStart, end: bestEnd };
};

// ─── Examples from the statement, run only with `node maxSubArray.js` ───────
if (typeof require !== "undefined" && require.main === module) {
    console.log(maxSubArray([-2, 1, -3, 4, -1, 2, 1, -5, 4])); // 6
    console.log(maxSubArray([1]));                             // 1
    console.log(maxSubArray([5, 4, -1, 7, 8]));                // 23

    // All negative - the case that catches a `best = 0` seed.
    console.log(maxSubArray([-5, -2, -9]));                    // -2

    console.log(maxSubArrayRange([-2, 1, -3, 4, -1, 2, 1, -5, 4])); // { sum: 6, start: 3, end: 6 }
}
