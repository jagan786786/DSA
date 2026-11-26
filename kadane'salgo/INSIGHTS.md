# Kadane's Algorithm — Insights

Notes on the one idea behind Kadane's algorithm, and how it bends to fit the variants that
show up in interviews (max sum, max product, repeated k times, circular, 2D).

## The one idea

Kadane's is a one-dimensional DP where the state is *"the best subarray that **ends exactly
at** index `i`"*. That ending constraint is the whole trick, because it makes the recurrence
local:

```
best_ending_here(i) = combine( arr[i], arr[i] combined with best_ending_here(i-1) )
```

A subarray ending at `i` either **starts** at `i`, or it is a subarray ending at `i-1` that got
**extended** by `arr[i]`. There is no third option, so one comparison settles it. The answer is
then the max over all `i`, carried in a separate running variable.

Two variables, never a table:

- `curr` — best subarray ending at `i` (gets overwritten each step)
- `best` — best seen anywhere so far (only ever grows)

Keeping these two separate is the part people blur together. `curr` is allowed to go down;
`best` is not.

## Max sum (the canonical form)

```java
int maxSubArray(int[] arr) {
    int curr = arr[0], best = arr[0];
    for (int i = 1; i < arr.length; i++) {
        curr = Math.max(arr[i], curr + arr[i]);  // restart or extend
        best = Math.max(best, curr);
    }
    return best;
}
```

`Math.max(arr[i], curr + arr[i])` is the same as "drop the prefix if it was a liability":
whenever `curr < 0`, carrying it forward can only hurt, so the subarray restarts at `i`.

**Initialize with `arr[0]`, not `0`.** Seeding `best = 0` silently returns `0` on an
all-negative array like `{-5, -2, -9}`, where the right answer is `-2`. This is the single most
common Kadane bug, and the test case that catches it is always "all negatives".

See [maxSubArray.java](maxSubArray.java) / [maxSubArray.js](maxSubArray.js), which also carry
the index-reporting variant.

## Max product — why one variable is not enough

In [maxProduct.java](maxProduct.java) / [maxProduct.js](maxProduct.js), the combine step tracks
**two** running values:

```java
int temp    = max(arr[i], arr[i] * currMax, arr[i] * currMin);
    currMin = min(arr[i], arr[i] * currMax, arr[i] * currMin);
    currMax = temp;
```

The reason is sign. Addition is monotonic — adding to a bigger number gives a bigger number — so
for sums the best prefix stays the best prefix. Multiplication is not: multiplying by a negative
**flips the ordering**, so the most negative prefix is one negative number away from being the
most positive. A large negative running product is not garbage to be discarded, it is a
*liability that can flip into an asset*. So you carry both ends of the range and let the next
element decide which one matters.

Three candidates instead of two, because `arr[i]` alone must also be in the running — that is the
"restart" branch, and it is what handles zeros (see below).

### The `temp` variable is load-bearing

Both new values must be computed from the **old** `currMax` and `currMin`. Writing

```java
currMax = max(arr[i], arr[i] * currMax, arr[i] * currMin);
currMin = min(arr[i], arr[i] * currMax, arr[i] * currMin);  // BUG: currMax already updated
```

feeds the fresh `currMax` into the `currMin` computation and quietly produces wrong answers on
inputs with negatives. Hence `temp`. (The idiomatic alternative is to save
`int prevMax = currMax;` at the top of the loop body.)

### Walkthrough — `{-2, 6, -3, -10, 0, 2}`

| i | arr[i] | candidates (arr[i], arr[i]·max, arr[i]·min) | currMax | currMin | maxProd |
|---|--------|---------------------------------------------|---------|---------|---------|
| 0 | -2     | seed                                        | -2      | -2      | -2      |
| 1 | 6      | 6, -12, -12                                 | 6       | -12     | 6       |
| 2 | -3     | -3, -18, **36**                             | 36      | -18     | 36      |
| 3 | -10    | -10, -360, **180**                          | 180     | -360    | **180** |
| 4 | 0      | 0, 0, 0                                     | 0       | 0       | 180     |
| 5 | 2      | **2**, 0, 0                                 | 2       | 0       | 180     |

Answer `180`, from `6 · -3 · -10`. Watch rows 2 and 3: the winner comes out of `currMin` both
times. That is the two-variable idea paying for itself — the `-12` that looked worthless at i=1
became the answer two steps later.

### Zeros reset the window, they do not kill it

At i=4 every candidate is `0`, so both running values collapse to `0`. A zero correctly ends any
subarray that crosses it. The run then restarts cleanly at i=5 because `arr[i]` is one of the
candidates: `max(2, 0, 0) = 2`. Without that restart branch, `currMax` would stay pinned at `0`
and everything after the first zero would be lost. So an array of zero-separated blocks is
handled by the same two lines, with no special-casing — worth stating out loud in an interview.

### Overflow

LeetCode 152 guarantees that the product of *any* subarray fits in a 32-bit int, and both
`currMax` and `currMin` are by construction products of subarrays — so `int` is safe **there**.
Outside that guarantee the intermediates are what blow up first, and they need `long`. The
sum version has the same shape of risk at a much larger scale.

## Repeated k times — decompose at the seam

See [maxSubArrayRepeated.java](maxSubArrayRepeated.java) /
[maxSubArrayRepeated.js](maxSubArrayRepeated.js). Given `arr` repeated `k` times, the trap is
building the concatenation: that is `O(n · k)` time and, for a large `k`, does not fit in memory.

The move is to describe a window instead of constructing one. Any window in the k-copy array is
three parts — a **suffix** of some copy, then `m` **whole copies**, then a **prefix** of a later
copy:

```
sum = suffix + m · total + prefix,    0 ≤ m ≤ k - 2
```

That reduces the whole problem to picking `m`, and the sign of `total` picks it:

- `total ≤ 0` → extra copies only subtract, so `m = 0`. Kadane over **two** copies, which already
  contains both the windows inside one copy and the best seam-crossing `suffix + prefix`.
- `total > 0` → take every copy going, `m = k - 2`: Kadane over two copies, plus `(k - 2) · total`.

So one Kadane pass over `min(k, 2)` copies covers both cases, with `i % n` standing in for the
concatenation. `O(n)` regardless of `k`.

### Why adding `(k - 2) · total` is safe

It is only valid if `best2` is the seam-crossing window, since that is the pair the whole copies
slot between. Padding a window that lives inside a single copy would count sums no real window
collects. When `total > 0` it can't be that kind of window:

```
maxSuffix + maxPrefix  ≥  suffix[l..n-1] + prefix[0..r]
                       =  best1 + (total - best1) + best1
                       =  best1 + total
```

Split the best single-copy window `[l, r]`; the leftovers on either side of it sum to
`total - best1`, which is what collapses the middle line. With `total > 0` that puts the
seam-crossing window strictly above *any* single-copy window, so `best2` is `maxSuffix +
maxPrefix` and the padding is exactly right.

**`long` is load-bearing**, not defensive: `(k - 2) · total` grows without bound in `k` even when
every element is tiny, so `{1, 2}` with `k = 10⁹` already overruns `int` at `3 · 10⁹`.

## What stays the same across variants

The skeleton never changes: *fold left, keep whatever state makes the ending-at-`i` recurrence
local, track `best` separately.* Only the state changes.

| Problem | State to carry |
|---|---|
| Max sum subarray | `currMax` |
| Max product subarray | `currMax`, `currMin` — negatives flip the ordering |
| Min sum subarray | `currMin`, or Kadane on the negated array |
| Max circular sum | max-sum **and** min-sum; answer is `max(maxSum, total - minSum)`, guarded for the all-negative case where the min subarray is the whole array |
| Max sum, array repeated k times | Kadane over `min(k, 2)` copies via `i % n`; add `(k - 2) · total` when `total > 0`. Needs `long` |
| Max sum 2D submatrix | fix a pair of rows, compress columns to a 1D array, run Kadane — `O(rows² · cols)` |
| Max sum with indices | add `start` / `end`, update `start = i` on the restart branch |
| Max sum, at most one deletion | two Kadane states: best ending here with no deletion, and with one used |

## Complexity

```
Time:  O(n) — one pass, constant work per element
Space: O(1) — two or three scalars, no table
```

The `O(1)` space is the reason this beats the prefix-sum / divide-and-conquer approaches to the
same problems, and the reason the recurrence is written with running scalars rather than a `dp[]`
array even though it *is* dynamic programming.

## Interview checklist

- [ ] Seed from `arr[0]`, loop from `i = 1` — never seed `best = 0`
- [ ] Test all-negative input
- [ ] Test a single-element array
- [ ] For products: test zeros, and an odd count of negatives
- [ ] For products: compute both new values from the old pair (`temp`)
- [ ] Say which variable is "ending here" and which is "best so far" — that is the explanation
