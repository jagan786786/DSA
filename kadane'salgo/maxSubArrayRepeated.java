// Largest sum subarray in an array repeated k times (GfG)
//
// Given an array and a number k, find the largest sum of a contiguous subarray
// in the modified array, which is formed by repeating the given array k times.
//
// Example 1:
// Input:  arr[] = {-1, 10, 20}, k = 2
// Output: 59
// Explanation: After concatenating the array twice we get
// {-1, 10, 20, -1, 10, 20}, whose maximum subarray sum is 59
// (10 + 20 - 1 + 10 + 20).
//
// Example 2:
// Input:  arr[] = {-1, -2, -3}, k = 3
// Output: -1
// Explanation: The whole array sums to a negative, so crossing a seam never
// pays. The best window is the single element -1.

class Solution {

    // Kadane's over a window that may cross the seam between copies.
    //
    // A window in the k-copy array is pinned down by three parts: a suffix of
    // some copy, then m whole copies, then a prefix of a later copy. So its
    // sum is suffix + m * total + prefix, with m from 0 to k - 2 - and that
    // decomposition is the whole problem, because it makes m the only real
    // choice. The sign of total settles it:
    //
    //   total <= 0  ->  extra copies only subtract, so take m = 0. The answer
    //                   is Kadane over two copies: that already contains both
    //                   the windows living inside one copy and the best
    //                   seam-crossing suffix + prefix.
    //   total >  0  ->  take every copy going, m = k - 2, which is Kadane over
    //                   two copies plus (k - 2) * total.
    //
    // Running Kadane over min(k, 2) copies therefore answers both cases, and
    // adding (k - 2) * total is correct in the second one for a reason worth
    // seeing: maxSuffix + maxPrefix >= best1 + total. Split the best
    // single-copy window [l, r] and the leftovers around it sum to
    // total - best1, so suffix[l..n-1] + prefix[0..r] = best1 + (total -
    // best1) + best1. With total > 0 that makes the seam-crossing window
    // strictly better than any window inside one copy, so the best2 we found
    // IS maxSuffix + maxPrefix - exactly the pair the m whole copies slot
    // between. Were best2 some window inside a single copy, padding it with
    // (k - 2) * total would be counting sums no window can actually collect.
    //
    // Only min(k, 2) copies are ever walked, so k barely costs anything; the
    // modulo index avoids materialising the concatenation at all.
    //
    // ─── Complexity ─────────────────────────────────────────────────────────
    // Time:  O(n) - at most 2n elements scanned, whatever k is. Building the
    //               k-copy array instead would be O(n * k), and for a large k
    //               it does not fit in memory.
    // Space: O(1) - three running longs; the concatenation is never built.
    //
    // long is load-bearing here, not defensive: (k - 2) * total grows without
    // bound in k even when every element is tiny, so the result overruns int
    // for inputs that look perfectly small.
    public long maxSubArrayRepeated(int[] arr, int k) {

        int n = arr.length;

        long total = 0;
        for (int x : arr) {
            total += x;
        }

        // Two copies are enough to expose every seam-crossing window; a third
        // would only repeat what the first two already show.
        int copies = Math.min(k, 2);

        long curr = arr[0];
        long best = arr[0];

        for (int i = 1; i < n * copies; i++) {
            int v = arr[i % n]; // walk the concatenation without building it
            curr = Math.max(v, curr + v); // restart or extend
            best = Math.max(best, curr);
        }

        if (k > 2 && total > 0) {
            best += (k - 2) * total; // k widens to long against total
        }

        return best;
    }

    public static void main(String[] args) {
        Solution s = new Solution();

        System.out.println(s.maxSubArrayRepeated(new int[] { -1, 10, 20 }, 2));  // 59
        System.out.println(s.maxSubArrayRepeated(new int[] { -1, -2, -3 }, 3));  // -1

        // k = 1 - no seam exists, so this is plain LC 53.
        System.out.println(s.maxSubArrayRepeated(new int[] { -1, 10, 20 }, 1));  // 30

        // total > 0 with k > 2: 5 - 1 + 5 - 1 + 5.
        System.out.println(s.maxSubArrayRepeated(new int[] { 5, -1 }, 3));       // 13

        // All negative, k = 1 - the single largest element.
        System.out.println(s.maxSubArrayRepeated(new int[] { -5, -2, -9 }, 1));  // -2

        // Why the return type is long: 6 + 999999998 * 3 overruns int.
        System.out.println(s.maxSubArrayRepeated(new int[] { 1, 2 }, 1000000000)); // 3000000000
    }
}
