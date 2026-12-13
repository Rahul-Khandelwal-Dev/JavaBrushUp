# DSA Patterns — Revision Notes (Java)

> 19 patterns that cover the large majority of coding-interview questions. Each pattern has: the core idea, how to recognise it, a code template, worked problems with complexity, common mistakes, a 30-second revision and a practice list.
> The goal is to **recognise the pattern from the problem statement**, not to memorise 500 problems.
> At the end: a **templates cheat sheet**, a **study plan**, and an **interview-day checklist**.

---

## Roadmap

Tick the **Done** column when you've solved the practice list without looking.

| # | Pattern | Notes | Done |
|---|---------|-------|------|
| 1 | Arrays & Hashing | ✅ | 📖 In progress |
| 2 | Two Pointers | ✅ | ⬜ |
| 3 | Sliding Window | ✅ | ⬜ |
| 4 | Prefix Sum | ✅ | ⬜ |
| 5 | Stack & Monotonic Stack | ✅ | ⬜ |
| 6 | Binary Search (incl. binary search on the answer) | ✅ | ⬜ |
| 7 | Linked List (dummy node, reversal, fast/slow) | ✅ | ⬜ |
| 8 | Trees: DFS & BFS | ✅ | ⬜ |
| 9 | Heap / Top-K | ✅ | ⬜ |
| 10 | Intervals | ✅ | ⬜ |
| 11 | Backtracking | ✅ | ⬜ |
| 12 | Graphs: BFS / DFS / grids / Dijkstra | ✅ | ⬜ |
| 13 | Topological Sort | ✅ | ⬜ |
| 14 | Union-Find | ✅ | ⬜ |
| 15 | Tries | ✅ | ⬜ |
| 16 | Dynamic Programming: 1-D | ✅ | ⬜ |
| 17 | Dynamic Programming: 2-D | ✅ | ⬜ |
| 18 | Greedy | ✅ | ⬜ |
| 19 | Bit Manipulation | ✅ | ⬜ |
| — | Templates cheat sheet, study plan, interview checklist | ✅ | ⬜ |

**Suggested pace:** one pattern a week. Patterns 1–9 come up most often; patterns 16–17 (DP) take the longest, so give them two weeks each.

---

## Toolkit (read once, refer back often)

### Big-O: what input size tells you
Read the constraints first. They tell you the complexity the interviewer expects.

| Max n | Target complexity | Usually means |
|---|---|---|
| ≤ 10 | O(n!) | Permutations, brute-force backtracking |
| ≤ 20 | O(2ⁿ) | Subsets, bitmask |
| ≤ 500 | O(n³) | Triple loop, interval DP |
| ≤ 10⁴ | O(n²) | Nested loops, 2-D DP |
| ≤ 10⁶ | O(n log n) | Sorting, heap, binary search |
| > 10⁶ | O(n) or O(log n) | Single pass, hashing, math |

### Java collections you'll use 90% of the time
| Need | Use | Key methods |
|---|---|---|
| Dynamic array | `ArrayList` | `add`, `get`, `set`, `size` |
| Lookup / count | `HashMap` | `getOrDefault`, `merge`, `computeIfAbsent`, `containsKey` |
| "Seen before?" | `HashSet` | `add` (returns false if already present), `contains` |
| Stack | `ArrayDeque` | `push`, `pop`, `peek` (don't use the old `Stack` class) |
| Queue | `ArrayDeque` | `offer`, `poll`, `peek` |
| Min-heap | `PriorityQueue` | `offer`, `poll`, `peek` |
| Max-heap | `new PriorityQueue<>(Collections.reverseOrder())` | |
| Sorted map | `TreeMap` | `floorKey`, `ceilingKey`, `firstKey`, `lastKey` |
| Sort | `Arrays.sort(arr)`, `list.sort(...)` | |

**Comparator tip:** write `(a, b) -> Integer.compare(a[0], b[0])`, not `a[0] - b[0]`. Subtraction can overflow with large or negative numbers.

### Pattern recognition cheat sheet
| If the problem says… | Try… |
|---|---|
| "find a pair / complement", "seen before", "count frequency" | Hashing |
| Sorted array, "pair with sum", "remove duplicates in place" | Two Pointers |
| "longest / shortest **contiguous** subarray / substring" | Sliding Window |
| "sum of subarray equals K", "range sum" | Prefix Sum + HashMap |
| "next greater / smaller element", matching brackets | (Monotonic) Stack |
| Sorted input, or "minimum X such that …" | Binary Search |
| Linked list cycle, middle node | Fast & slow pointers |
| "top K", "K-th largest", "K closest" | Heap |
| Overlapping ranges, meetings | Intervals (sort by start) |
| "all combinations / subsets / permutations" | Backtracking |
| Grid, islands, shortest path in steps | BFS / DFS |
| Dependencies, ordering of tasks | Topological Sort |
| "connected components", "are X and Y connected" | Union-Find |
| Prefix of words, autocomplete | Trie |
| "number of ways", "min/max cost", overlapping subproblems | DP |

### How to approach any problem in an interview
1. **Clarify:** input size, edge cases (empty, duplicates, negatives), and the expected output.
2. **Brute force first.** Say it out loud with its complexity.
3. **Find the bottleneck.** What work is repeated? That points to the pattern.
4. **Code the optimised version.** Clean names, no clever one-liners.
5. **Dry run** with a small example plus one edge case.
6. **State the time and space complexity.**

---

## #1 Arrays & Hashing

### The core idea
Trade **memory for speed**. A `HashMap` / `HashSet` answers "have I seen this?" or "how many times?" in **O(1)** on average. That usually turns an O(n²) nested loop into a single O(n) pass.

Memory trick: **"If you're searching inside a loop, put it in a map."**

### How to recognise it
- You'd naturally write a nested loop to "look for" something: a complement, a duplicate, a match.
- The problem involves **counting**, **grouping**, or **checking existence**.
- Order doesn't matter, but lookups do.

### Templates

**Frequency count**
```java
Map<Integer, Integer> freq = new HashMap<>();
for (int x : nums) {
    freq.merge(x, 1, Integer::sum);          // same as: freq.put(x, freq.getOrDefault(x, 0) + 1)
}
```

**Seen-before check**
```java
Set<Integer> seen = new HashSet<>();
for (int x : nums) {
    if (!seen.add(x)) return true;           // add() returns false if x was already there
}
```

**Grouping**
```java
Map<String, List<String>> groups = new HashMap<>();
groups.computeIfAbsent(key, k -> new ArrayList<>()).add(item);
```

**Lowercase letters only? Use an array instead of a map** (faster, simpler):
```java
int[] count = new int[26];
for (char c : s.toCharArray()) count[c - 'a']++;
```

---

### Worked problem 1: Two Sum
*Given `nums` and `target`, return the indices of the two numbers that add up to `target`.*

**Brute force:** check every pair. O(n²).
**Insight:** for each `x`, I need `target - x`. Have I already seen it? That's a map lookup.

```java
public int[] twoSum(int[] nums, int target) {
    Map<Integer, Integer> indexOf = new HashMap<>();     // value -> index
    for (int i = 0; i < nums.length; i++) {
        int need = target - nums[i];
        if (indexOf.containsKey(need)) {
            return new int[]{indexOf.get(need), i};
        }
        indexOf.put(nums[i], i);                         // put AFTER checking, so an element isn't paired with itself
    }
    return new int[0];
}
```
**Time O(n), Space O(n).**

---

### Worked problem 2: Valid Anagram
*Are `s` and `t` anagrams (same letters, same counts)?*

```java
public boolean isAnagram(String s, String t) {
    if (s.length() != t.length()) return false;
    int[] count = new int[26];
    for (int i = 0; i < s.length(); i++) {
        count[s.charAt(i) - 'a']++;
        count[t.charAt(i) - 'a']--;
    }
    for (int c : count) if (c != 0) return false;
    return true;
}
```
**Time O(n), Space O(1)** (the array is always 26 long).
Follow-up "what if Unicode?" Use a `HashMap<Character, Integer>` instead of the array.

---

### Worked problem 3: Group Anagrams
*Group words that are anagrams of each other. `["eat","tea","tan","ate","nat","bat"]` → `[[eat,tea,ate],[tan,nat],[bat]]`.*

**Insight:** anagrams share a **signature**. Use it as the map key.

```java
public List<List<String>> groupAnagrams(String[] strs) {
    Map<String, List<String>> groups = new HashMap<>();
    for (String word : strs) {
        char[] chars = word.toCharArray();
        Arrays.sort(chars);
        String key = new String(chars);                  // "eat" -> "aet"
        groups.computeIfAbsent(key, k -> new ArrayList<>()).add(word);
    }
    return new ArrayList<>(groups.values());
}
```
**Time O(n · k log k)**, where k = word length. Optimisation: build the key from a 26-count array (e.g. `"1#0#0#…"`) for **O(n · k)**.

---

### Worked problem 4: Longest Consecutive Sequence
*Unsorted array. Find the length of the longest run of consecutive numbers, in O(n). `[100,4,200,1,3,2]` → 4 (1,2,3,4).*

**Brute force:** sort, then scan. O(n log n), but the problem asks for O(n).
**Insight:** put everything in a set. Only start counting from a number that is the **start of a run** (i.e. `x - 1` is not in the set). Each number is then visited at most twice.

```java
public int longestConsecutive(int[] nums) {
    Set<Integer> set = new HashSet<>();
    for (int x : nums) set.add(x);

    int best = 0;
    for (int x : set) {
        if (!set.contains(x - 1)) {                      // x starts a run
            int length = 1;
            while (set.contains(x + length)) length++;
            best = Math.max(best, length);
        }
    }
    return best;
}
```
**Time O(n), Space O(n).** Iterate over the **set**, not the array, or duplicates cause repeated work.

---

### Common mistakes (Java-specific ones are interview favourites)
- **Comparing `Integer` objects with `==`.** `map.get(a) == map.get(b)` works for values -128 to 127 (cached) and silently fails above that. Use `.equals()`, or unbox to `int`.
- **Mutable keys.** Changing an object after using it as a `HashMap` key breaks lookups. Keys should be immutable (`String`, `Integer`, records).
- **Custom key class without `equals()` and `hashCode()`.** Lookups never match. Override both, or use a `record`.
- **Assuming order.** `HashMap` has no order. Use `LinkedHashMap` (insertion order) or `TreeMap` (sorted) if order matters.
- **Saying "always O(1)".** It's O(1) **on average**. The worst case is O(n) with many collisions (Java 8+ turns big buckets into trees, giving O(log n)). Say this if asked.

### Interview Q&A
- **How does `HashMap` work internally?** An array of buckets. `hashCode()` picks the bucket and `equals()` finds the key inside it. Collisions go into a linked list, which becomes a red-black tree after 8 entries (Java 8+). It resizes (doubles) when size exceeds capacity × load factor (0.75).
- **`HashMap` vs `HashSet`?** A `HashSet` is a `HashMap` internally, with your elements as the keys and a dummy value.
- **`HashMap` vs `Hashtable` vs `ConcurrentHashMap`?** `Hashtable` is legacy and synchronises every method. `ConcurrentHashMap` is thread-safe with fine-grained locking, so use that for concurrency. `HashMap` is not thread-safe.
- **When would you use an array instead of a map?** When keys form a small, fixed range (letters, digits, ASCII). It's faster and uses less memory.

### 30-second revision
- Searching inside a loop? Put it in a map or set to get O(n).
- **Count** → `merge(x, 1, Integer::sum)`. **Exists** → `set.add()` returns false. **Group** → `computeIfAbsent`.
- Letters only → `int[26]`.
- Two Sum: check the complement **before** inserting.
- Longest Consecutive: only start counting at run starts (`x - 1` missing).
- Watch out: `Integer ==`, mutable keys, missing `equals`/`hashCode`.

### Practice list (LeetCode)
| Problem | Difficulty | Key trick |
|---|---|---|
| Contains Duplicate | Easy | `set.add()` returns false |
| Valid Anagram | Easy | `int[26]` count |
| Two Sum | Easy | Complement lookup |
| Group Anagrams | Medium | Signature as key |
| Top K Frequent Elements | Medium | Count map + bucket sort (or heap) |
| Product of Array Except Self | Medium | Prefix × suffix products, no division |
| Longest Consecutive Sequence | Medium | Start only at run starts |
| Valid Sudoku | Medium | Sets per row / column / box |
| Encode and Decode Strings | Medium | Length-prefix each string |

**Target:** solve all 9 without looking. Re-solve any you got stuck on 3 days later.

---

## #2 Two Pointers

### The core idea
Use **two indexes** that move through the array in a coordinated way, so each element is visited about once. That turns an O(n²) "check every pair" into **O(n)**.

Two flavours:
- **Opposite ends:** `left` starts at 0, `right` at the end, and they move towards each other. Needs **sorted** input or a symmetric check (palindromes).
- **Same direction (slow/fast):** `slow` marks where to write, `fast` scans ahead. Used for in-place edits.

Memory trick: **"Sorted + pair? Squeeze from both ends."**

### How to recognise it
- The array is **sorted** (or you can sort it) and you need a pair/triplet with some sum.
- "In place", "without extra space", "remove duplicates", "move zeroes".
- Palindromes, reversing, comparing from both ends.

### Templates

**Opposite ends**
```java
int left = 0, right = nums.length - 1;
while (left < right) {
    int sum = nums[left] + nums[right];
    if (sum == target)      { /* found */ break; }
    else if (sum < target)  left++;         // need bigger -> move left up
    else                    right--;        // need smaller -> move right down
}
```

**Same direction (in-place write)**: Move Zeroes
```java
public void moveZeroes(int[] nums) {
    int slow = 0;                                  // next position to write a non-zero
    for (int fast = 0; fast < nums.length; fast++) {
        if (nums[fast] != 0) {
            int tmp = nums[slow]; nums[slow] = nums[fast]; nums[fast] = tmp;
            slow++;
        }
    }
}
```

---

### Worked problem 1: Two Sum II (sorted input)
*Sorted array; return 1-based indices of two numbers adding to `target`, using O(1) extra space.*

**Why not a HashMap?** It works, but uses O(n) space. Sorted input lets two pointers do it in O(1).
```java
public int[] twoSumSorted(int[] numbers, int target) {
    int left = 0, right = numbers.length - 1;
    while (left < right) {
        int sum = numbers[left] + numbers[right];
        if (sum == target) return new int[]{left + 1, right + 1};
        if (sum < target) left++;
        else right--;
    }
    return new int[0];
}
```
**Time O(n), Space O(1).**

---

### Worked problem 2: 3Sum
*Find all unique triplets that sum to 0.*

**Insight:** sort, fix one number `nums[i]`, then run Two Sum II on the rest. Skip duplicates to avoid repeated triplets.
```java
public List<List<Integer>> threeSum(int[] nums) {
    Arrays.sort(nums);
    List<List<Integer>> result = new ArrayList<>();
    for (int i = 0; i < nums.length - 2; i++) {
        if (i > 0 && nums[i] == nums[i - 1]) continue;          // skip duplicate first number
        if (nums[i] > 0) break;                                 // sorted: no way to reach 0
        int left = i + 1, right = nums.length - 1;
        while (left < right) {
            int sum = nums[i] + nums[left] + nums[right];
            if (sum == 0) {
                result.add(List.of(nums[i], nums[left], nums[right]));
                left++; right--;
                while (left < right && nums[left] == nums[left - 1]) left++;   // skip duplicates
            } else if (sum < 0) {
                left++;
            } else {
                right--;
            }
        }
    }
    return result;
}
```
**Time O(n²), Space O(1)** apart from the output and the sort.

---

### Worked problem 3: Container With Most Water
*Heights `h[i]`; choose two lines that hold the most water. Area = min(height) × width.*

**Insight:** start widest. The shorter line limits the area, so moving the taller one can never help. **Always move the shorter side.**
```java
public int maxArea(int[] height) {
    int left = 0, right = height.length - 1, best = 0;
    while (left < right) {
        int area = Math.min(height[left], height[right]) * (right - left);
        best = Math.max(best, area);
        if (height[left] < height[right]) left++;
        else right--;
    }
    return best;
}
```
**Time O(n), Space O(1).**

### Common mistakes
- Forgetting to **sort first** (opposite-ends only works on sorted data).
- `while (left <= right)` when the two pointers must be different elements. Use `<`.
- Not skipping duplicates in 3Sum, so the same triplet appears more than once.
- Moving the wrong pointer: think "which move could possibly improve the answer?"

### 30-second revision
- Sorted + pair/triplet → opposite ends; move based on sum vs target.
- In-place edits → slow (write) / fast (read).
- 3Sum = sort + fix one + Two Sum II + skip duplicates.
- Container: always move the shorter wall.

### Practice list
| Problem | Difficulty | Key trick |
|---|---|---|
| Valid Palindrome | Easy | Skip non-alphanumerics, compare ends |
| Move Zeroes | Easy | Slow/fast swap |
| Remove Duplicates from Sorted Array | Easy | Slow = write position |
| Two Sum II | Medium | Opposite ends |
| 3Sum | Medium | Sort + fix one + skip duplicates |
| Container With Most Water | Medium | Move the shorter side |
| Sort Colors | Medium | Three pointers (Dutch national flag) |
| Trapping Rain Water | Hard | Track leftMax / rightMax while squeezing |

---

## #3 Sliding Window

### The core idea
Keep a **window** `[left, right]` over a contiguous part of the array or string. Grow it by moving `right`; shrink it by moving `left`. Update the answer as you go. Each element enters and leaves the window at most once, so it's **O(n)**.

Memory trick: **"Contiguous + longest/shortest? Grow right, shrink left."**

### How to recognise it
- **Contiguous** subarray or substring (not subsequence).
- "Longest / shortest / maximum / minimum … such that …".
- "Of size k" → fixed window. "At most k distinct", "without repeating" → variable window.

### Templates

**Fixed size k**
```java
int windowSum = 0, best = Integer.MIN_VALUE;
for (int right = 0; right < nums.length; right++) {
    windowSum += nums[right];                       // add the new element
    if (right >= k - 1) {                           // window is size k
        best = Math.max(best, windowSum);
        windowSum -= nums[right - k + 1];           // remove the element leaving
    }
}
```

**Variable size (the one you'll use most)**
```java
int left = 0, best = 0;
for (int right = 0; right < n; right++) {
    // 1. add element at right to the window state
    while (/* window is invalid */) {
        // 2. remove element at left from the state
        left++;
    }
    // 3. window [left, right] is valid -> update answer
    best = Math.max(best, right - left + 1);
}
```

---

### Worked problem 1: Longest Substring Without Repeating Characters
*`"abcabcbb"` → 3 (`"abc"`).*
```java
public int lengthOfLongestSubstring(String s) {
    Map<Character, Integer> lastSeen = new HashMap<>();
    int left = 0, best = 0;
    for (int right = 0; right < s.length(); right++) {
        char c = s.charAt(right);
        if (lastSeen.containsKey(c) && lastSeen.get(c) >= left) {
            left = lastSeen.get(c) + 1;            // jump left past the previous copy
        }
        lastSeen.put(c, right);
        best = Math.max(best, right - left + 1);
    }
    return best;
}
```
**Time O(n), Space O(min(n, alphabet)).**

---

### Worked problem 2: Minimum Size Subarray Sum
*Positive integers; shortest subarray with sum ≥ target. Return 0 if none.*

**Shortest** → shrink **while the window is valid**, recording the answer inside the loop.
```java
public int minSubArrayLen(int target, int[] nums) {
    int left = 0, sum = 0, best = Integer.MAX_VALUE;
    for (int right = 0; right < nums.length; right++) {
        sum += nums[right];
        while (sum >= target) {                    // valid -> try to shrink
            best = Math.min(best, right - left + 1);
            sum -= nums[left++];
        }
    }
    return best == Integer.MAX_VALUE ? 0 : best;
}
```
**Time O(n), Space O(1).**

---

### Worked problem 3: Permutation in String
*Does `s2` contain a permutation of `s1`?* Fixed window of size `s1.length()` with letter counts.
```java
public boolean checkInclusion(String s1, String s2) {
    if (s1.length() > s2.length()) return false;
    int[] need = new int[26], window = new int[26];
    for (char c : s1.toCharArray()) need[c - 'a']++;

    int k = s1.length();
    for (int right = 0; right < s2.length(); right++) {
        window[s2.charAt(right) - 'a']++;
        if (right >= k) window[s2.charAt(right - k) - 'a']--;   // drop the char leaving
        if (Arrays.equals(need, window)) return true;
    }
    return false;
}
```
**Time O(26 · n) = O(n), Space O(1).**

### Common mistakes
- Using sliding window when the array has **negative numbers** and you need a sum: shrinking no longer guarantees the sum drops. Use **Prefix Sum + HashMap** instead (#4).
- Longest → update the answer **after** the while loop. Shortest → update **inside** it.
- Off-by-one on window length: it's `right - left + 1`.
- Forgetting to undo state when moving `left`.

### 30-second revision
- Contiguous + longest/shortest → sliding window.
- Grow with `right` in a `for`; shrink with `left` in a `while`.
- Fixed size k: add right, remove `right - k`.
- Negative numbers + target sum → not a window problem; use prefix sum.

### Practice list
| Problem | Difficulty | Key trick |
|---|---|---|
| Best Time to Buy and Sell Stock | Easy | Track min so far (window of buy → sell) |
| Maximum Average Subarray I | Easy | Fixed window |
| Longest Substring Without Repeating Characters | Medium | Last-seen map |
| Longest Repeating Character Replacement | Medium | Valid if `len - maxFreq <= k` |
| Permutation in String | Medium | Fixed window + `int[26]` |
| Minimum Size Subarray Sum | Medium | Shrink while valid |
| Fruit Into Baskets | Medium | At most 2 distinct |
| Minimum Window Substring | Hard | Need-count + "formed" counter |
| Sliding Window Maximum | Hard | Monotonic deque (see #5) |

---

## #4 Prefix Sum

### The core idea
Precompute `prefix[i]` = sum of the first `i` elements. Then the sum of any range `[l, r]` is `prefix[r + 1] - prefix[l]`, in **O(1)**.
Combined with a HashMap, it answers "how many subarrays sum to K?" in **O(n)**, **even with negative numbers**.

Memory trick: **"Range sum = big prefix minus small prefix."**

### How to recognise it
- Many range-sum queries on an unchanging array.
- "Number of subarrays with sum = K" / "divisible by K" / "equal 0s and 1s".
- Sliding window fails because of negative numbers.

### Templates

**Build and query**
```java
int[] prefix = new int[nums.length + 1];             // prefix[0] = 0 makes the maths clean
for (int i = 0; i < nums.length; i++) {
    prefix[i + 1] = prefix[i] + nums[i];
}
int rangeSum = prefix[r + 1] - prefix[l];             // sum of nums[l..r]
```

**Prefix sum + HashMap (count subarrays)**
```java
Map<Integer, Integer> seen = new HashMap<>();
seen.put(0, 1);                                       // empty prefix: handles subarrays starting at 0
int sum = 0, count = 0;
for (int x : nums) {
    sum += x;
    count += seen.getOrDefault(sum - k, 0);           // earlier prefix that makes the gap = k
    seen.merge(sum, 1, Integer::sum);
}
```

---

### Worked problem 1: Range Sum Query – Immutable
```java
class NumArray {
    private final int[] prefix;

    public NumArray(int[] nums) {
        prefix = new int[nums.length + 1];
        for (int i = 0; i < nums.length; i++) prefix[i + 1] = prefix[i] + nums[i];
    }

    public int sumRange(int left, int right) {
        return prefix[right + 1] - prefix[left];
    }
}
```
**Build O(n), each query O(1).**

---

### Worked problem 2: Subarray Sum Equals K
*Count subarrays whose sum is exactly `k`. Numbers may be negative.*

**Insight:** if `prefix[j] - prefix[i] = k`, then `nums[i..j-1]` sums to k. So at each point ask: "how many earlier prefixes equal `currentSum - k`?"
```java
public int subarraySum(int[] nums, int k) {
    Map<Integer, Integer> seen = new HashMap<>();
    seen.put(0, 1);
    int sum = 0, count = 0;
    for (int x : nums) {
        sum += x;
        count += seen.getOrDefault(sum - k, 0);
        seen.merge(sum, 1, Integer::sum);
    }
    return count;
}
```
**Time O(n), Space O(n).**

---

### Worked problem 3: Contiguous Array
*Binary array; longest subarray with equal numbers of 0s and 1s.*

**Insight:** treat 0 as -1. Equal counts means the subarray sums to 0, which means the **same prefix sum appeared before**. Store the **first index** each sum appears.
```java
public int findMaxLength(int[] nums) {
    Map<Integer, Integer> firstIndex = new HashMap<>();
    firstIndex.put(0, -1);                            // sum 0 "before" the array starts
    int sum = 0, best = 0;
    for (int i = 0; i < nums.length; i++) {
        sum += nums[i] == 0 ? -1 : 1;
        if (firstIndex.containsKey(sum)) {
            best = Math.max(best, i - firstIndex.get(sum));
        } else {
            firstIndex.put(sum, i);                   // only store the FIRST time (longest range)
        }
    }
    return best;
}
```
**Time O(n), Space O(n).**

### Common mistakes
- Forgetting `seen.put(0, 1)` (or `firstIndex.put(0, -1)`), which misses subarrays starting at index 0.
- Off-by-one: with a size `n + 1` array, the range `[l, r]` is `prefix[r + 1] - prefix[l]`.
- Integer overflow on big sums: use `long`.
- "Longest" → store the first index. "Count" → store frequencies.

### 30-second revision
- `prefix[i + 1] = prefix[i] + nums[i]`; range = `prefix[r + 1] - prefix[l]`.
- Count subarrays with sum K → map of prefix counts, start with `{0: 1}`.
- Longest with sum K / balance → map of first index, start with `{0: -1}`.
- Works with negatives, unlike sliding window.
- 2-D version: `sum = P[r2+1][c2+1] - P[r1][c2+1] - P[r2+1][c1] + P[r1][c1]`.

### Practice list
| Problem | Difficulty | Key trick |
|---|---|---|
| Running Sum of 1d Array | Easy | Basic prefix |
| Find Pivot Index | Easy | Left sum vs total − left − current |
| Range Sum Query – Immutable | Easy | Prefix array |
| Subarray Sum Equals K | Medium | Prefix + count map |
| Continuous Subarray Sum | Medium | Map of `sum % k` → first index |
| Contiguous Array | Medium | 0 → −1, first index |
| Product of Array Except Self | Medium | Prefix × suffix products |
| Range Sum Query 2D – Immutable | Medium | 2-D prefix |

---

## #5 Stack & Monotonic Stack

### The core idea
A **stack** (last in, first out) remembers things you still need to come back to: open brackets, pending operations, undo history.
A **monotonic stack** keeps its elements in increasing or decreasing order. When a new element breaks the order, you pop, and **each pop is the moment you've found the "next greater/smaller" element** for the popped item. Every element is pushed and popped once: **O(n)**.

Memory trick: **"Waiting for something bigger? Wait on a stack."**

### How to recognise it
- Matching pairs: brackets, tags, nested structures.
- "Next greater / smaller element", "days until warmer", "how far can it see".
- Histogram / largest rectangle, stock span.
- Evaluating expressions (Reverse Polish Notation, calculators).

### Templates

**Basic stack (use `ArrayDeque`, not `Stack`)**
```java
Deque<Character> stack = new ArrayDeque<>();
stack.push('(');
char top = stack.peek();
stack.pop();
```

**Monotonic decreasing stack → next greater element**
```java
int[] nextGreater = new int[n];
Arrays.fill(nextGreater, -1);
Deque<Integer> stack = new ArrayDeque<>();            // holds INDEXES, values decreasing
for (int i = 0; i < n; i++) {
    while (!stack.isEmpty() && nums[i] > nums[stack.peek()]) {
        nextGreater[stack.pop()] = nums[i];           // nums[i] is the answer for the popped index
    }
    stack.push(i);
}
```
Store **indexes**, not values: you usually need distances or positions.

---

### Worked problem 1: Valid Parentheses
```java
public boolean isValid(String s) {
    Deque<Character> stack = new ArrayDeque<>();
    Map<Character, Character> pairs = Map.of(')', '(', ']', '[', '}', '{');
    for (char c : s.toCharArray()) {
        if (pairs.containsKey(c)) {                       // closing bracket
            if (stack.isEmpty() || stack.pop() != pairs.get(c)) return false;
        } else {
            stack.push(c);                                // opening bracket
        }
    }
    return stack.isEmpty();                               // leftovers = unclosed
}
```
**Time O(n), Space O(n).**

---

### Worked problem 2: Daily Temperatures
*For each day, how many days until a warmer temperature? 0 if never.*
```java
public int[] dailyTemperatures(int[] temps) {
    int[] answer = new int[temps.length];
    Deque<Integer> stack = new ArrayDeque<>();            // indexes of days still waiting
    for (int i = 0; i < temps.length; i++) {
        while (!stack.isEmpty() && temps[i] > temps[stack.peek()]) {
            int day = stack.pop();
            answer[day] = i - day;
        }
        stack.push(i);
    }
    return answer;
}
```
**Time O(n), Space O(n).**

---

### Worked problem 3: Largest Rectangle in Histogram (Hard, but a classic)
*Bars of width 1; find the largest rectangle.*

**Insight:** keep an **increasing** stack. When a shorter bar arrives, each popped bar can't extend further right. Its rectangle spans from the new stack top + 1 up to `i - 1`.
```java
public int largestRectangleArea(int[] heights) {
    Deque<Integer> stack = new ArrayDeque<>();
    int best = 0, n = heights.length;
    for (int i = 0; i <= n; i++) {
        int h = (i == n) ? 0 : heights[i];                // sentinel 0 flushes the stack at the end
        while (!stack.isEmpty() && h < heights[stack.peek()]) {
            int height = heights[stack.pop()];
            int leftBoundary = stack.isEmpty() ? -1 : stack.peek();
            best = Math.max(best, height * (i - leftBoundary - 1));
        }
        stack.push(i);
    }
    return best;
}
```
**Time O(n), Space O(n).**

### Common mistakes
- Using `java.util.Stack`: it's synchronized and legacy. Use `ArrayDeque`.
- Calling `pop()` / `peek()` on an empty stack. Always check `isEmpty()` first.
- Storing values when you need indexes (for distances or widths).
- Choosing the wrong order: next **greater** → decreasing stack; next **smaller** → increasing stack.

### 30-second revision
- Matching / nesting → stack.
- Next greater → decreasing stack of indexes; pop when the current value is bigger.
- Next smaller → increasing stack.
- Each element is pushed and popped once → O(n).
- Histogram: increasing stack + sentinel 0 at the end.

### Practice list
| Problem | Difficulty | Key trick |
|---|---|---|
| Valid Parentheses | Easy | Map closing → opening |
| Next Greater Element I | Easy | Monotonic stack + map |
| Min Stack | Medium | Second stack holding the min so far |
| Evaluate Reverse Polish Notation | Medium | Push numbers, pop 2 on an operator |
| Daily Temperatures | Medium | Decreasing stack of indexes |
| Next Greater Element II | Medium | Loop twice (`i % n`) for a circular array |
| Car Fleet | Medium | Sort by position, stack of arrival times |
| Largest Rectangle in Histogram | Hard | Increasing stack + sentinel |
| Sliding Window Maximum | Hard | Monotonic **deque** (pop from both ends) |

---

## #6 Binary Search

### The core idea
On **sorted** data (or anything with a yes/no boundary), check the middle and throw away the half that can't contain the answer. **O(log n)**: 1 billion items need only about 30 steps.

The big upgrade: **binary search on the answer**. If you can check "is answer X good enough?" and the answers look like `no no no YES YES YES`, binary search finds the first YES, even when there's no array at all.

Memory trick: **"Sorted, or no→yes boundary? Halve it."**

### How to recognise it
- Sorted array, rotated sorted array, sorted matrix.
- "Find first / last position", "insert position", "smallest element ≥ x".
- "Minimum speed / capacity / days such that …", "maximise the minimum …" → binary search on the answer.
- Constraint like n up to 10⁹, or an O(log n) requirement.

### Templates

**1. Find exact value**
```java
int lo = 0, hi = nums.length - 1;
while (lo <= hi) {
    int mid = lo + (hi - lo) / 2;                 // avoids int overflow of (lo + hi)
    if (nums[mid] == target) return mid;
    if (nums[mid] < target) lo = mid + 1;
    else hi = mid - 1;
}
return -1;
```

**2. Lower bound: first index where condition is true (most useful)**
```java
int lo = 0, hi = nums.length;                     // hi = n: "not found" means n
while (lo < hi) {
    int mid = lo + (hi - lo) / 2;
    if (nums[mid] >= target) hi = mid;            // condition true -> answer is mid or left of it
    else lo = mid + 1;
}
return lo;                                        // first index with nums[i] >= target
```

**3. Binary search on the answer**
```java
int lo = MIN_POSSIBLE, hi = MAX_POSSIBLE;
while (lo < hi) {
    int mid = lo + (hi - lo) / 2;
    if (isFeasible(mid)) hi = mid;                // mid works; try smaller
    else lo = mid + 1;                            // mid fails; need bigger
}
return lo;
```

---

### Worked problem 1: Find First and Last Position of Element
*Sorted array with duplicates; return `[first, last]` index of `target`, or `[-1, -1]`.*

**Insight:** two lower bounds. First = lower bound of `target`; last = lower bound of `target + 1`, minus 1.
```java
public int[] searchRange(int[] nums, int target) {
    int first = lowerBound(nums, target);
    if (first == nums.length || nums[first] != target) return new int[]{-1, -1};
    int last = lowerBound(nums, target + 1) - 1;
    return new int[]{first, last};
}

private int lowerBound(int[] nums, int target) {
    int lo = 0, hi = nums.length;
    while (lo < hi) {
        int mid = lo + (hi - lo) / 2;
        if (nums[mid] >= target) hi = mid;
        else lo = mid + 1;
    }
    return lo;
}
```
**Time O(log n).**

---

### Worked problem 2: Search in Rotated Sorted Array
*`[4,5,6,7,0,1,2]`, find `target`. No duplicates.*

**Insight:** at any `mid`, **one half is always sorted**. Check if the target lies in that sorted half; if not, go to the other half.
```java
public int search(int[] nums, int target) {
    int lo = 0, hi = nums.length - 1;
    while (lo <= hi) {
        int mid = lo + (hi - lo) / 2;
        if (nums[mid] == target) return mid;

        if (nums[lo] <= nums[mid]) {                          // left half is sorted
            if (nums[lo] <= target && target < nums[mid]) hi = mid - 1;
            else lo = mid + 1;
        } else {                                              // right half is sorted
            if (nums[mid] < target && target <= nums[hi]) lo = mid + 1;
            else hi = mid - 1;
        }
    }
    return -1;
}
```
**Time O(log n).**

---

### Worked problem 3: Koko Eating Bananas (binary search on the answer)
*Piles of bananas, `h` hours. Find the minimum eating speed `k` (bananas/hour) to finish in time. Each hour she eats from one pile only.*

**Insight:** speeds run from 1 to max(pile). Feasibility is monotonic: if speed k works, any faster speed works too.
```java
public int minEatingSpeed(int[] piles, int h) {
    int lo = 1, hi = Arrays.stream(piles).max().getAsInt();
    while (lo < hi) {
        int mid = lo + (hi - lo) / 2;
        if (hoursNeeded(piles, mid) <= h) hi = mid;            // fast enough, try slower
        else lo = mid + 1;
    }
    return lo;
}

private long hoursNeeded(int[] piles, int speed) {
    long hours = 0;
    for (int p : piles) hours += (p + speed - 1) / speed;      // ceiling division
    return hours;
}
```
**Time O(n log max).**

### Common mistakes
- `(lo + hi) / 2` overflows for large values. Use `lo + (hi - lo) / 2`.
- Mixing templates: `lo <= hi` goes with `hi = mid - 1`; `lo < hi` goes with `hi = mid`. Mixing them causes infinite loops.
- Wrong `hi` for lower bound: use `nums.length`, not `length - 1`, so "not found" is representable.
- Not spotting "binary search on the answer". The words "minimum … such that" are the clue.

### 30-second revision
- Sorted / monotonic → halve the search space, O(log n).
- `mid = lo + (hi - lo) / 2`.
- Lower bound (`lo < hi`, `hi = mid`) solves most variants.
- Rotated array: one half is always sorted.
- "Min X such that feasible(X)" → binary search on the answer.

### Practice list
| Problem | Difficulty | Key trick |
|---|---|---|
| Binary Search | Easy | Template 1 |
| Search Insert Position | Easy | Lower bound |
| First Bad Version | Easy | Lower bound on a boolean |
| Find First and Last Position | Medium | Two lower bounds |
| Search a 2D Matrix | Medium | Treat as a 1-D array: `row = mid / cols` |
| Find Minimum in Rotated Sorted Array | Medium | Compare `mid` with `hi` |
| Search in Rotated Sorted Array | Medium | One half is sorted |
| Koko Eating Bananas | Medium | Search on speed |
| Capacity To Ship Packages Within D Days | Medium | Search on capacity |
| Median of Two Sorted Arrays | Hard | Binary search on the partition |

---

## #7 Linked List

### The core idea
Linked list problems are about **rewiring pointers carefully**. Four techniques cover almost everything:
1. **Dummy (sentinel) node:** avoids special cases when the head might change.
2. **Reversal:** three pointers `prev`, `curr`, `next`.
3. **Fast & slow pointers:** slow moves 1, fast moves 2. Finds the middle and detects cycles.
4. **Gap pointers:** move one pointer k steps ahead, then move both. Finds the k-th from the end.

Memory trick: **"Draw it, dummy it, then rewire."** Always draw boxes and arrows on paper first.

```java
public class ListNode {
    int val;
    ListNode next;
    ListNode(int val) { this.val = val; }
}
```

### How to recognise it
- Input is a `ListNode head`.
- "Reverse", "middle", "cycle", "k-th from end", "merge", "reorder", "palindrome list".

---

### Worked problem 1: Reverse Linked List (memorise this)
```java
public ListNode reverseList(ListNode head) {
    ListNode prev = null, curr = head;
    while (curr != null) {
        ListNode next = curr.next;      // 1. save the rest
        curr.next = prev;               // 2. flip the arrow
        prev = curr;                    // 3. move prev forward
        curr = next;                    // 4. move curr forward
    }
    return prev;                        // new head
}
```
**Time O(n), Space O(1).**

---

### Worked problem 2: Linked List Cycle (and where it starts)
**Floyd's algorithm:** if there's a cycle, fast eventually laps slow and they meet.
```java
public boolean hasCycle(ListNode head) {
    ListNode slow = head, fast = head;
    while (fast != null && fast.next != null) {
        slow = slow.next;
        fast = fast.next.next;
        if (slow == fast) return true;
    }
    return false;
}

// Follow-up: where does the cycle start?
public ListNode detectCycle(ListNode head) {
    ListNode slow = head, fast = head;
    while (fast != null && fast.next != null) {
        slow = slow.next;
        fast = fast.next.next;
        if (slow == fast) {                       // they met inside the cycle
            ListNode p = head;
            while (p != slow) { p = p.next; slow = slow.next; }
            return p;                             // both move 1 step: they meet at the start
        }
    }
    return null;
}
```
**Time O(n), Space O(1).** The middle node uses the same loop: when `fast` reaches the end, `slow` is in the middle.

---

### Worked problem 3: Remove Nth Node From End
**Gap pointers + dummy node** (the dummy handles removing the head itself).
```java
public ListNode removeNthFromEnd(ListNode head, int n) {
    ListNode dummy = new ListNode(0);
    dummy.next = head;
    ListNode fast = dummy, slow = dummy;
    for (int i = 0; i <= n; i++) fast = fast.next;      // gap of n + 1
    while (fast != null) {
        fast = fast.next;
        slow = slow.next;
    }
    slow.next = slow.next.next;                         // slow is just before the target
    return dummy.next;
}
```
**Time O(n), Space O(1).**

---

### Worked problem 4: Merge Two Sorted Lists
```java
public ListNode mergeTwoLists(ListNode a, ListNode b) {
    ListNode dummy = new ListNode(0), tail = dummy;
    while (a != null && b != null) {
        if (a.val <= b.val) { tail.next = a; a = a.next; }
        else                { tail.next = b; b = b.next; }
        tail = tail.next;
    }
    tail.next = (a != null) ? a : b;                    // attach the leftover
    return dummy.next;
}
```
**Time O(n + m), Space O(1).**

### Common mistakes
- Losing the rest of the list: save `next` **before** changing `curr.next`.
- `NullPointerException` in fast/slow: check `fast != null && fast.next != null`.
- Returning `head` when the head was removed or changed. Return `dummy.next`.
- Not handling empty lists or single-node lists.

### 30-second revision
- Head may change → dummy node, return `dummy.next`.
- Reverse: save next → flip → move prev → move curr.
- Middle / cycle → slow 1 step, fast 2 steps.
- K-th from end → gap pointers.
- Many problems combine them: Reorder List = middle + reverse + merge.

### Practice list
| Problem | Difficulty | Key trick |
|---|---|---|
| Reverse Linked List | Easy | prev / curr / next |
| Merge Two Sorted Lists | Easy | Dummy + tail |
| Linked List Cycle | Easy | Floyd |
| Middle of the Linked List | Easy | Fast / slow |
| Palindrome Linked List | Easy | Middle + reverse second half |
| Remove Nth Node From End | Medium | Gap + dummy |
| Reorder List | Medium | Middle + reverse + merge |
| Add Two Numbers | Medium | Carry |
| Copy List with Random Pointer | Medium | Map old → new (or interleave) |
| LRU Cache | Medium | HashMap + doubly linked list (very common!) |
| Merge k Sorted Lists | Hard | Min-heap (see #9) |

---

## #8 Trees: DFS & BFS

### The core idea
Two ways to visit a tree:
- **DFS (depth-first):** go as deep as possible, usually with **recursion**. Ask: "if my children give me their answers, how do I combine them?"
- **BFS (breadth-first):** visit **level by level** with a **queue**. Use it for anything about levels or the shortest path.

Memory trick: **"Depth → recursion. Levels → queue."**

```java
public class TreeNode {
    int val;
    TreeNode left, right;
    TreeNode(int val) { this.val = val; }
}
```

### How to recognise it
- Input is a `TreeNode root`.
- Height, depth, diameter, path sums, subtree checks → **DFS**.
- "Level order", "right side view", "minimum depth", "zigzag" → **BFS**.
- BST → in-order traversal gives **sorted** order; use bounds to validate.

### Templates

**DFS: the recursive shape of almost every tree problem**
```java
int dfs(TreeNode node) {
    if (node == null) return 0;          // base case
    int left = dfs(node.left);           // trust recursion for the children
    int right = dfs(node.right);
    return combine(node, left, right);   // decide using the children's answers
}
```
Traversal orders: **pre-order** (node, left, right), **in-order** (left, node, right; sorted for a BST), **post-order** (left, right, node).

**BFS: level by level**
```java
Queue<TreeNode> queue = new ArrayDeque<>();
queue.offer(root);
while (!queue.isEmpty()) {
    int levelSize = queue.size();             // freeze the size = one level
    for (int i = 0; i < levelSize; i++) {
        TreeNode node = queue.poll();
        // process node
        if (node.left != null) queue.offer(node.left);
        if (node.right != null) queue.offer(node.right);
    }
}
```

---

### Worked problem 1: Maximum Depth of Binary Tree
```java
public int maxDepth(TreeNode root) {
    if (root == null) return 0;
    return 1 + Math.max(maxDepth(root.left), maxDepth(root.right));
}
```
**Time O(n), Space O(h)**, where h = height (recursion stack).

---

### Worked problem 2: Binary Tree Level Order Traversal
```java
public List<List<Integer>> levelOrder(TreeNode root) {
    List<List<Integer>> result = new ArrayList<>();
    if (root == null) return result;
    Queue<TreeNode> queue = new ArrayDeque<>();
    queue.offer(root);
    while (!queue.isEmpty()) {
        int size = queue.size();
        List<Integer> level = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            TreeNode node = queue.poll();
            level.add(node.val);
            if (node.left != null) queue.offer(node.left);
            if (node.right != null) queue.offer(node.right);
        }
        result.add(level);
    }
    return result;
}
```
**Time O(n), Space O(n).** Right Side View = take the last node of each level.

---

### Worked problem 3: Validate Binary Search Tree
**Trap:** checking only `left.val < node.val < right.val` is wrong. Every node in the left subtree must be smaller. Pass **bounds** down.
```java
public boolean isValidBST(TreeNode root) {
    return valid(root, Long.MIN_VALUE, Long.MAX_VALUE);
}

private boolean valid(TreeNode node, long min, long max) {
    if (node == null) return true;
    if (node.val <= min || node.val >= max) return false;
    return valid(node.left, min, node.val) && valid(node.right, node.val, max);
}
```
**Time O(n).** `long` bounds handle nodes equal to `Integer.MIN_VALUE` / `MAX_VALUE`.

---

### Worked problem 4: Lowest Common Ancestor of a Binary Tree
**Insight:** search both sides. If `p` and `q` are found on different sides, the current node is the LCA.
```java
public TreeNode lowestCommonAncestor(TreeNode root, TreeNode p, TreeNode q) {
    if (root == null || root == p || root == q) return root;
    TreeNode left = lowestCommonAncestor(root.left, p, q);
    TreeNode right = lowestCommonAncestor(root.right, p, q);
    if (left != null && right != null) return root;      // one on each side
    return left != null ? left : right;
}
```
**Time O(n).** For a **BST**, it's simpler: go left if both values are smaller, right if both are larger, otherwise you're at the LCA.

### Common mistakes
- Missing the `null` base case.
- Validating a BST with only parent–child comparisons.
- Using `levelSize` from inside the loop instead of freezing `queue.size()` first.
- Very deep (skewed) trees can overflow the recursion stack. Mention an iterative version with an explicit stack.

### 30-second revision
- DFS = recursion: base case, solve children, combine.
- BFS = queue + freeze the level size.
- In-order traversal of a BST = sorted.
- Validate BST with min/max bounds.
- "Global answer" problems (diameter, max path sum): return one thing, update a field with another.

### Practice list
| Problem | Difficulty | Key trick |
|---|---|---|
| Maximum Depth of Binary Tree | Easy | 1 + max(left, right) |
| Invert Binary Tree | Easy | Swap children recursively |
| Same Tree | Easy | Compare both recursively |
| Diameter of Binary Tree | Easy | Return height, track left + right |
| Balanced Binary Tree | Easy | Return −1 for unbalanced |
| Subtree of Another Tree | Easy | `sameTree` at each node |
| Level Order Traversal | Medium | BFS template |
| Right Side View | Medium | Last node per level |
| Validate BST | Medium | Bounds |
| Kth Smallest Element in a BST | Medium | In-order, stop at k |
| Lowest Common Ancestor | Medium | Found on both sides → root |
| Construct Tree from Preorder & Inorder | Medium | Map value → in-order index |
| Binary Tree Maximum Path Sum | Hard | Return one branch, track both |
| Serialize and Deserialize Binary Tree | Hard | Pre-order with null markers |

---

## #9 Heap / Top-K

### The core idea
A **heap** (`PriorityQueue` in Java) always gives you the smallest (or largest) element in **O(log n)** per insert/remove, without sorting everything.
The **Top-K trick**: to find the K **largest**, keep a **min-heap of size K**. The smallest of your current top K sits at the top, ready to be kicked out. That's **O(n log k)** instead of O(n log n).

Memory trick: **"Top K largest → min-heap of K. Top K smallest → max-heap of K."** (It sounds backwards: the heap's top is the one you'd throw away.)

### How to recognise it
- "K largest / smallest / most frequent / closest".
- "Kth largest".
- Repeatedly take the best item: merge K sorted lists, task scheduling, Dijkstra.
- Running median from a stream → **two heaps**.

### Templates
```java
PriorityQueue<Integer> minHeap = new PriorityQueue<>();
PriorityQueue<Integer> maxHeap = new PriorityQueue<>(Collections.reverseOrder());
PriorityQueue<int[]> byFirst  = new PriorityQueue<>((a, b) -> Integer.compare(a[0], b[0]));

// Top K largest
PriorityQueue<Integer> heap = new PriorityQueue<>();
for (int x : nums) {
    heap.offer(x);
    if (heap.size() > k) heap.poll();          // evict the smallest
}
// heap now holds the k largest; heap.peek() is the kth largest
```

---

### Worked problem 1: Kth Largest Element in an Array
```java
public int findKthLargest(int[] nums, int k) {
    PriorityQueue<Integer> heap = new PriorityQueue<>();
    for (int x : nums) {
        heap.offer(x);
        if (heap.size() > k) heap.poll();
    }
    return heap.peek();
}
```
**Time O(n log k), Space O(k).** Follow-up: **Quickselect** gives O(n) average.

---

### Worked problem 2: K Closest Points to Origin
**K smallest distances → max-heap of size K.** Compare squared distances (no `sqrt` needed).
```java
public int[][] kClosest(int[][] points, int k) {
    PriorityQueue<int[]> maxHeap = new PriorityQueue<>(
            (a, b) -> Integer.compare(b[0] * b[0] + b[1] * b[1], a[0] * a[0] + a[1] * a[1]));
    for (int[] p : points) {
        maxHeap.offer(p);
        if (maxHeap.size() > k) maxHeap.poll();      // evict the farthest
    }
    return maxHeap.toArray(new int[0][]);
}
```
**Time O(n log k).**

---

### Worked problem 3: Find Median from Data Stream (two heaps)
**Insight:** keep the smaller half in a **max-heap** and the larger half in a **min-heap**, balanced in size. The median sits at the tops.
```java
class MedianFinder {
    private final PriorityQueue<Integer> low = new PriorityQueue<>(Collections.reverseOrder()); // smaller half
    private final PriorityQueue<Integer> high = new PriorityQueue<>();                          // larger half

    public void addNum(int num) {
        low.offer(num);
        high.offer(low.poll());                  // move the largest of low to high
        if (high.size() > low.size()) {
            low.offer(high.poll());              // keep low the same size or one bigger
        }
    }

    public double findMedian() {
        if (low.size() > high.size()) return low.peek();
        return (low.peek() + high.peek()) / 2.0;
    }
}
```
**addNum O(log n), findMedian O(1).**

### Common mistakes
- Using a max-heap for K largest (it works, but costs O(n log n)).
- Comparator `(a, b) -> b - a` can overflow. Use `Integer.compare(b, a)` or `Collections.reverseOrder()`.
- Expecting a `PriorityQueue` to iterate in sorted order. Only `poll()` gives sorted order.
- Forgetting that `PriorityQueue.remove(Object)` is O(n).

### 30-second revision
- K largest → min-heap of size K; K smallest → max-heap of size K.
- O(n log k) beats sorting at O(n log n).
- Running median → max-heap (low half) + min-heap (high half).
- Merge K sorted things → min-heap holding one element from each.

### Practice list
| Problem | Difficulty | Key trick |
|---|---|---|
| Kth Largest Element in a Stream | Easy | Min-heap of size k |
| Last Stone Weight | Easy | Max-heap simulation |
| Kth Largest Element in an Array | Medium | Min-heap of k (or quickselect) |
| K Closest Points to Origin | Medium | Max-heap of k |
| Top K Frequent Elements | Medium | Count map + heap (or bucket sort) |
| Task Scheduler | Medium | Max-heap by count + cooldown queue |
| Design Twitter | Medium | Merge recent tweets with a heap |
| Find Median from Data Stream | Hard | Two heaps |
| Merge k Sorted Lists | Hard | Min-heap of list heads |

---

## #10 Intervals

### The core idea
Almost every interval problem starts the same way: **sort by start time**, then sweep left to right comparing each interval with the last one you kept. Two intervals `[a, b]` and `[c, d]` (sorted, so a ≤ c) **overlap if c ≤ b**.

Memory trick: **"Sort by start, then compare with the last one."**

### How to recognise it
- Input is a list of `[start, end]` pairs: meetings, bookings, ranges.
- "Merge overlapping", "insert", "minimum rooms", "remove fewest to avoid overlap", "free time".

### Template
```java
Arrays.sort(intervals, (a, b) -> Integer.compare(a[0], b[0]));
List<int[]> result = new ArrayList<>();
for (int[] cur : intervals) {
    if (result.isEmpty() || result.get(result.size() - 1)[1] < cur[0]) {
        result.add(cur);                                   // no overlap
    } else {
        int[] last = result.get(result.size() - 1);
        last[1] = Math.max(last[1], cur[1]);               // overlap -> extend
    }
}
```

---

### Worked problem 1: Merge Intervals
*`[[1,3],[2,6],[8,10],[15,18]]` → `[[1,6],[8,10],[15,18]]`.*
```java
public int[][] merge(int[][] intervals) {
    Arrays.sort(intervals, (a, b) -> Integer.compare(a[0], b[0]));
    List<int[]> merged = new ArrayList<>();
    for (int[] cur : intervals) {
        if (merged.isEmpty() || merged.get(merged.size() - 1)[1] < cur[0]) {
            merged.add(cur);
        } else {
            merged.get(merged.size() - 1)[1] = Math.max(merged.get(merged.size() - 1)[1], cur[1]);
        }
    }
    return merged.toArray(new int[0][]);
}
```
**Time O(n log n)** for the sort.

---

### Worked problem 2: Non-overlapping Intervals
*Minimum number of intervals to remove so the rest don't overlap.*

**Insight (greedy):** sort by **end** time. Always keep the interval that finishes earliest; it leaves the most room for the rest.
```java
public int eraseOverlapIntervals(int[][] intervals) {
    Arrays.sort(intervals, (a, b) -> Integer.compare(a[1], b[1]));
    int removed = 0, lastEnd = Integer.MIN_VALUE;
    for (int[] cur : intervals) {
        if (cur[0] >= lastEnd) lastEnd = cur[1];     // keep it
        else removed++;                              // overlaps -> remove
    }
    return removed;
}
```
**Time O(n log n).**

---

### Worked problem 3: Meeting Rooms II
*Minimum number of meeting rooms needed.*

**Insight:** sort by start; keep a **min-heap of end times** of meetings in progress. If the earliest-ending meeting is over, reuse its room.
```java
public int minMeetingRooms(int[][] intervals) {
    Arrays.sort(intervals, (a, b) -> Integer.compare(a[0], b[0]));
    PriorityQueue<Integer> endTimes = new PriorityQueue<>();
    for (int[] meeting : intervals) {
        if (!endTimes.isEmpty() && endTimes.peek() <= meeting[0]) {
            endTimes.poll();                         // a room has freed up
        }
        endTimes.offer(meeting[1]);
    }
    return endTimes.size();                          // rooms in use at the peak
}
```
**Time O(n log n).** Alternative: sort starts and ends separately and sweep with two pointers.

### Common mistakes
- Forgetting to sort.
- Getting the touching case wrong: is `[1,2]` and `[2,3]` an overlap? Read the problem. Usually meetings that touch don't clash.
- Sorting by start when the greedy needs end (Non-overlapping, Minimum Arrows).
- Comparator overflow with `a[0] - b[0]`. Use `Integer.compare`.

### 30-second revision
- Sort by start; overlap if `cur.start <= last.end`.
- Merge → extend the last end with `max`.
- Remove fewest / most non-overlapping → sort by **end**, greedy.
- Rooms needed → min-heap of end times.

### Practice list
| Problem | Difficulty | Key trick |
|---|---|---|
| Meeting Rooms | Easy | Sort, check neighbours |
| Merge Intervals | Medium | Sort by start + extend |
| Insert Interval | Medium | Add before, merge overlapping, add after |
| Non-overlapping Intervals | Medium | Sort by end, greedy |
| Minimum Number of Arrows to Burst Balloons | Medium | Sort by end |
| Meeting Rooms II | Medium | Min-heap of end times |
| Interval List Intersections | Medium | Two pointers |
| Employee Free Time | Hard | Merge all, then gaps |

---

## #11 Backtracking

### The core idea
Build a solution **one choice at a time**. After each choice, explore further; when done (or stuck), **undo the choice** and try the next one. It's DFS over a tree of decisions.

Memory trick: **"Choose → explore → un-choose."**

### How to recognise it
- "**All** subsets / permutations / combinations / partitions".
- "Generate all valid …" (parentheses, IP addresses).
- Puzzles: N-Queens, Sudoku, word search in a grid.
- Small input (n ≤ 15–20), because the output itself is exponential.

### Template
```java
void backtrack(List<List<Integer>> result, List<Integer> path, /* state */ int start) {
    if (/* path is a complete answer */) {
        result.add(new ArrayList<>(path));        // COPY it: path keeps changing
        return;
    }
    for (int i = start; i < n; i++) {
        if (/* choice i is invalid */) continue;
        path.add(choice(i));                      // choose
        backtrack(result, path, i + 1);           // explore
        path.remove(path.size() - 1);             // un-choose
    }
}
```

---

### Worked problem 1: Subsets
*All subsets of distinct numbers. `[1,2,3]` → 8 subsets.*
```java
public List<List<Integer>> subsets(int[] nums) {
    List<List<Integer>> result = new ArrayList<>();
    build(nums, 0, new ArrayList<>(), result);
    return result;
}

private void build(int[] nums, int start, List<Integer> path, List<List<Integer>> result) {
    result.add(new ArrayList<>(path));                   // every node is a valid subset
    for (int i = start; i < nums.length; i++) {
        path.add(nums[i]);
        build(nums, i + 1, path, result);
        path.remove(path.size() - 1);
    }
}
```
**Time O(n · 2ⁿ).** With duplicates (Subsets II): sort first, then `if (i > start && nums[i] == nums[i - 1]) continue;`.

---

### Worked problem 2: Permutations
*All orderings. Order matters, so loop from 0 every time and track what's used.*
```java
public List<List<Integer>> permute(int[] nums) {
    List<List<Integer>> result = new ArrayList<>();
    permuteHelper(nums, new boolean[nums.length], new ArrayList<>(), result);
    return result;
}

private void permuteHelper(int[] nums, boolean[] used, List<Integer> path, List<List<Integer>> result) {
    if (path.size() == nums.length) {
        result.add(new ArrayList<>(path));
        return;
    }
    for (int i = 0; i < nums.length; i++) {
        if (used[i]) continue;
        used[i] = true;
        path.add(nums[i]);
        permuteHelper(nums, used, path, result);
        path.remove(path.size() - 1);
        used[i] = false;
    }
}
```
**Time O(n · n!).**

---

### Worked problem 3: Combination Sum
*Distinct candidates, each usable **unlimited** times; all combinations summing to target.*
```java
public List<List<Integer>> combinationSum(int[] candidates, int target) {
    List<List<Integer>> result = new ArrayList<>();
    Arrays.sort(candidates);                              // lets us stop early
    combine(candidates, target, 0, new ArrayList<>(), result);
    return result;
}

private void combine(int[] c, int remaining, int start, List<Integer> path, List<List<Integer>> result) {
    if (remaining == 0) {
        result.add(new ArrayList<>(path));
        return;
    }
    for (int i = start; i < c.length; i++) {
        if (c[i] > remaining) break;                      // sorted: the rest are too big (pruning)
        path.add(c[i]);
        combine(c, remaining - c[i], i, path, result);    // i, not i + 1: reuse allowed
        path.remove(path.size() - 1);
    }
}
```

### Subsets vs combinations vs permutations: the one-line differences
| Problem | Loop starts at | Recurse with | Extra |
|---|---|---|---|
| Subsets | `start` | `i + 1` | Record at every node |
| Combinations (each once) | `start` | `i + 1` | Record when size/sum reached |
| Combinations (reuse allowed) | `start` | `i` | Record when sum reached |
| Permutations | `0` | — | `used[]` array |
| With duplicates | — | — | Sort + skip `nums[i] == nums[i-1]` |

### Common mistakes
- Adding `path` itself instead of `new ArrayList<>(path)`, so every result ends up empty.
- Forgetting to un-choose (remove the last element / reset `used[i]`).
- Duplicate results: sort and skip equal neighbours at the same level.
- No pruning: always cut branches that can't succeed (`c[i] > remaining`).

### 30-second revision
- Choose → explore → un-choose.
- Copy the path when recording an answer.
- Subsets/combinations: `start` index. Permutations: `used[]`.
- Duplicates: sort + skip. Prune early.

### Practice list
| Problem | Difficulty | Key trick |
|---|---|---|
| Subsets | Medium | Record at every node |
| Subsets II | Medium | Sort + skip duplicates |
| Permutations | Medium | `used[]` |
| Combination Sum | Medium | Recurse with `i` (reuse) |
| Combination Sum II | Medium | Recurse with `i + 1` + skip duplicates |
| Letter Combinations of a Phone Number | Medium | One digit per level |
| Generate Parentheses | Medium | Track open/close counts |
| Palindrome Partitioning | Medium | Cut only at palindromes |
| Word Search | Medium | Grid DFS, mark visited, unmark after |
| N-Queens | Hard | Sets for columns and both diagonals |

---

## #12 Graphs: BFS / DFS / Grids / Dijkstra

### The core idea
A graph is nodes + edges. Almost every graph problem is:
1. **Build** an adjacency list (or treat a grid as a graph: each cell has 4 neighbours).
2. **Traverse** with DFS or BFS, using a `visited` set so you never process a node twice.

- **DFS:** explore everything reachable: connected components, islands, cycle detection.
- **BFS:** **shortest path in an unweighted graph** (fewest steps). Multi-source BFS spreads from many starts at once.
- **Dijkstra:** shortest path with **non-negative weights** (BFS + min-heap).

Memory trick: **"Reachable → DFS. Fewest steps → BFS. Weighted → Dijkstra."**

### How to recognise it
- Grid of cells (islands, rooms, mazes, oranges).
- Explicit nodes and edges (cities, flights, friends, courses).
- "Minimum steps / moves / transformations" → BFS.
- "Cheapest / shortest time with weights" → Dijkstra.

### Templates

**Build adjacency list**
```java
List<List<Integer>> graph = new ArrayList<>();
for (int i = 0; i < n; i++) graph.add(new ArrayList<>());
for (int[] e : edges) {
    graph.get(e[0]).add(e[1]);
    graph.get(e[1]).add(e[0]);                 // omit for a directed graph
}
```

**Grid neighbours**
```java
int[][] DIRS = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
for (int[] d : DIRS) {
    int nr = r + d[0], nc = c + d[1];
    if (nr < 0 || nc < 0 || nr >= rows || nc >= cols) continue;   // bounds check first
    // visit (nr, nc)
}
```

**BFS shortest path (unweighted)**
```java
Queue<Integer> queue = new ArrayDeque<>();
boolean[] visited = new boolean[n];
queue.offer(start);
visited[start] = true;                         // mark when ADDING, not when polling
int steps = 0;
while (!queue.isEmpty()) {
    for (int size = queue.size(); size > 0; size--) {
        int node = queue.poll();
        if (node == target) return steps;
        for (int next : graph.get(node)) {
            if (!visited[next]) { visited[next] = true; queue.offer(next); }
        }
    }
    steps++;
}
return -1;
```

---

### Worked problem 1: Number of Islands (grid DFS)
```java
public int numIslands(char[][] grid) {
    int count = 0;
    for (int r = 0; r < grid.length; r++) {
        for (int c = 0; c < grid[0].length; c++) {
            if (grid[r][c] == '1') {
                count++;
                sink(grid, r, c);                        // remove the whole island
            }
        }
    }
    return count;
}

private void sink(char[][] grid, int r, int c) {
    if (r < 0 || c < 0 || r >= grid.length || c >= grid[0].length || grid[r][c] != '1') return;
    grid[r][c] = '0';                                    // mark visited by changing the grid
    sink(grid, r + 1, c);
    sink(grid, r - 1, c);
    sink(grid, r, c + 1);
    sink(grid, r, c - 1);
}
```
**Time O(rows × cols).** (Say you'd use a separate `visited` array if modifying the input isn't allowed.)

---

### Worked problem 2: Rotting Oranges (multi-source BFS)
*0 = empty, 1 = fresh, 2 = rotten. Each minute rot spreads to neighbours. Minutes until all rot, or -1.*
```java
public int orangesRotting(int[][] grid) {
    int rows = grid.length, cols = grid[0].length, fresh = 0;
    Queue<int[]> queue = new ArrayDeque<>();
    for (int r = 0; r < rows; r++) {
        for (int c = 0; c < cols; c++) {
            if (grid[r][c] == 2) queue.offer(new int[]{r, c});   // ALL rotten oranges start together
            else if (grid[r][c] == 1) fresh++;
        }
    }
    int minutes = 0;
    int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
    while (!queue.isEmpty() && fresh > 0) {
        for (int size = queue.size(); size > 0; size--) {
            int[] cell = queue.poll();
            for (int[] d : dirs) {
                int nr = cell[0] + d[0], nc = cell[1] + d[1];
                if (nr < 0 || nc < 0 || nr >= rows || nc >= cols || grid[nr][nc] != 1) continue;
                grid[nr][nc] = 2;
                fresh--;
                queue.offer(new int[]{nr, nc});
            }
        }
        minutes++;
    }
    return fresh == 0 ? minutes : -1;
}
```
**Time O(rows × cols).**

---

### Worked problem 3: Network Delay Time (Dijkstra)
*Directed weighted edges `[u, v, w]`, nodes 1..n. How long until a signal from `k` reaches all nodes?*
```java
public int networkDelayTime(int[][] times, int n, int k) {
    Map<Integer, List<int[]>> graph = new HashMap<>();
    for (int[] t : times) graph.computeIfAbsent(t[0], x -> new ArrayList<>()).add(new int[]{t[1], t[2]});

    int[] dist = new int[n + 1];
    Arrays.fill(dist, Integer.MAX_VALUE);
    dist[k] = 0;
    PriorityQueue<int[]> heap = new PriorityQueue<>((a, b) -> Integer.compare(a[1], b[1]));  // {node, dist}
    heap.offer(new int[]{k, 0});

    while (!heap.isEmpty()) {
        int[] top = heap.poll();
        int node = top[0], d = top[1];
        if (d > dist[node]) continue;                        // stale entry, skip
        for (int[] edge : graph.getOrDefault(node, List.of())) {
            int next = edge[0], nd = d + edge[1];
            if (nd < dist[next]) {
                dist[next] = nd;
                heap.offer(new int[]{next, nd});
            }
        }
    }

    int max = 0;
    for (int i = 1; i <= n; i++) {
        if (dist[i] == Integer.MAX_VALUE) return -1;         // unreachable
        max = Math.max(max, dist[i]);
    }
    return max;
}
```
**Time O(E log V).** Dijkstra fails with **negative** weights. Then use Bellman-Ford.

### Common mistakes
- Marking visited when **polling** instead of when **adding** in BFS, so nodes get queued many times.
- Forgetting a visited check on graphs with cycles → infinite loop.
- Bounds check after accessing the grid cell (do it first).
- Using DFS for "fewest steps". DFS doesn't guarantee the shortest path; BFS does.

### 30-second revision
- Build adjacency list; always track visited.
- Grid = graph with 4 neighbours; check bounds first.
- DFS → components, islands. BFS → fewest steps (freeze level size).
- Many starting points → put them all in the queue first (multi-source BFS).
- Weighted, non-negative → Dijkstra (min-heap, skip stale entries).

### Practice list
| Problem | Difficulty | Key trick |
|---|---|---|
| Flood Fill | Easy | Grid DFS |
| Number of Islands | Medium | DFS + sink |
| Max Area of Island | Medium | DFS returns size |
| Clone Graph | Medium | Map old → new + DFS |
| Rotting Oranges | Medium | Multi-source BFS |
| Pacific Atlantic Water Flow | Medium | DFS inward from both oceans |
| Surrounded Regions | Medium | Mark border-connected cells first |
| Shortest Path in Binary Matrix | Medium | BFS with 8 directions |
| Network Delay Time | Medium | Dijkstra |
| Cheapest Flights Within K Stops | Medium | Bellman-Ford / BFS with k levels |
| Word Ladder | Hard | BFS over word transformations |

---

## #13 Topological Sort

### The core idea
Order tasks so that **every task comes after its prerequisites**. Only possible in a **directed acyclic graph** (DAG). If there's a cycle, no valid order exists.

**Kahn's algorithm (BFS):** count each node's incoming edges (**in-degree**). Start with nodes that have in-degree 0 (no prerequisites). Each time you take one, reduce its neighbours' in-degrees; any that hit 0 join the queue. If you processed fewer than n nodes, there's a cycle.

Memory trick: **"Start with no prerequisites; peel the layers off."**

### How to recognise it
- Prerequisites, dependencies, build order, course schedules.
- "Is it possible to finish all…?" (cycle detection in a directed graph).
- "Find an order such that…" given pairwise ordering rules (Alien Dictionary).

### Template: Kahn's algorithm
```java
List<List<Integer>> graph = new ArrayList<>();
int[] indegree = new int[n];
for (int i = 0; i < n; i++) graph.add(new ArrayList<>());
for (int[] e : edges) {                    // e = {from, to}
    graph.get(e[0]).add(e[1]);
    indegree[e[1]]++;
}

Queue<Integer> queue = new ArrayDeque<>();
for (int i = 0; i < n; i++) if (indegree[i] == 0) queue.offer(i);

List<Integer> order = new ArrayList<>();
while (!queue.isEmpty()) {
    int node = queue.poll();
    order.add(node);
    for (int next : graph.get(node)) {
        if (--indegree[next] == 0) queue.offer(next);
    }
}
// order.size() < n  ->  cycle, no valid ordering
```

---

### Worked problem 1: Course Schedule II
*`n` courses; `prerequisites[i] = [a, b]` means take b before a. Return a valid order, or an empty array if impossible.*
```java
public int[] findOrder(int numCourses, int[][] prerequisites) {
    List<List<Integer>> graph = new ArrayList<>();
    int[] indegree = new int[numCourses];
    for (int i = 0; i < numCourses; i++) graph.add(new ArrayList<>());
    for (int[] p : prerequisites) {
        graph.get(p[1]).add(p[0]);               // b -> a
        indegree[p[0]]++;
    }

    Queue<Integer> queue = new ArrayDeque<>();
    for (int i = 0; i < numCourses; i++) if (indegree[i] == 0) queue.offer(i);

    int[] order = new int[numCourses];
    int idx = 0;
    while (!queue.isEmpty()) {
        int course = queue.poll();
        order[idx++] = course;
        for (int next : graph.get(course)) {
            if (--indegree[next] == 0) queue.offer(next);
        }
    }
    return idx == numCourses ? order : new int[0];
}
```
**Time O(V + E).** Course Schedule I (just "possible?") = return `idx == numCourses`.

### DFS alternative: three colours
Mark nodes WHITE (unvisited), GRAY (in the current path) and BLACK (done). Reaching a GRAY node means a **cycle**. Add each node to the order when it turns BLACK, then reverse the list.

### Common mistakes
- Getting the edge direction backwards (`[a, b]` usually means b → a).
- Forgetting nodes that have no edges at all: they still have in-degree 0.
- Not checking `order.size() == n` for cycles.

### 30-second revision
- Dependencies → topological sort.
- Kahn: in-degree counts → queue of zeros → peel → decrement neighbours.
- Fewer than n processed → cycle.
- DFS version: white/gray/black; gray hit = cycle.

### Practice list
| Problem | Difficulty | Key trick |
|---|---|---|
| Course Schedule | Medium | Kahn, check count |
| Course Schedule II | Medium | Kahn, return order |
| Minimum Height Trees | Medium | Peel leaves layer by layer |
| Parallel Courses | Medium | Kahn by levels = semesters |
| Alien Dictionary | Hard | Build edges from adjacent words, then Kahn |

---

## #14 Union-Find (Disjoint Set Union)

### The core idea
Keep track of which items belong to the **same group**, with two near-O(1) operations:
- `find(x)`: which group (root) is x in?
- `union(a, b)`: merge the groups of a and b.

Two optimisations make it almost constant time: **path compression** (point nodes straight at the root) and **union by rank/size** (attach the smaller tree under the bigger one).

Memory trick: **"Everyone points to a leader; merge leaders."**

### How to recognise it
- "Connected components", "number of provinces/friend circles".
- "Are a and b connected?" with edges arriving over time.
- "Which edge creates a cycle?" in an undirected graph.
- Grouping by shared attributes (Accounts Merge).

### Template
```java
class UnionFind {
    private final int[] parent, rank;
    private int components;

    UnionFind(int n) {
        parent = new int[n];
        rank = new int[n];
        components = n;
        for (int i = 0; i < n; i++) parent[i] = i;        // everyone starts as their own leader
    }

    int find(int x) {
        if (parent[x] != x) parent[x] = find(parent[x]);  // path compression
        return parent[x];
    }

    boolean union(int a, int b) {
        int ra = find(a), rb = find(b);
        if (ra == rb) return false;                       // already in the same group
        if (rank[ra] < rank[rb]) { int t = ra; ra = rb; rb = t; }
        parent[rb] = ra;                                  // attach the shorter tree under the taller
        if (rank[ra] == rank[rb]) rank[ra]++;
        components--;
        return true;
    }

    int components() { return components; }
}
```

---

### Worked problem 1: Number of Connected Components in an Undirected Graph
```java
public int countComponents(int n, int[][] edges) {
    UnionFind uf = new UnionFind(n);
    for (int[] e : edges) uf.union(e[0], e[1]);
    return uf.components();
}
```
**Time O(E · α(n))**, where α is the inverse Ackermann function, effectively constant.

---

### Worked problem 2: Redundant Connection
*A tree plus one extra edge. Return the edge that creates the cycle.*
```java
public int[] findRedundantConnection(int[][] edges) {
    UnionFind uf = new UnionFind(edges.length + 1);       // nodes are 1..n
    for (int[] e : edges) {
        if (!uf.union(e[0], e[1])) return e;              // already connected -> this edge makes a cycle
    }
    return new int[0];
}
```

### Union-Find vs DFS/BFS
| Use Union-Find when… | Use DFS/BFS when… |
|---|---|
| Edges arrive one at a time (dynamic connectivity) | The graph is fixed and given up front |
| You only need "same group?" answers | You need paths, distances or the order of visits |
| Detecting cycles in **undirected** graphs | Detecting cycles in **directed** graphs (use topo sort / colours) |

### Common mistakes
- Comparing `parent[a] == parent[b]` instead of `find(a) == find(b)`.
- Forgetting path compression (it becomes O(n) per find on long chains).
- Off-by-one when nodes are numbered 1..n.

### 30-second revision
- `find` with path compression; `union` by rank; both near O(1).
- `union` returns false → already connected → that edge closes a cycle.
- Track a `components` counter.
- Great for dynamic connectivity and undirected cycle detection.

### Practice list
| Problem | Difficulty | Key trick |
|---|---|---|
| Number of Provinces | Medium | Union neighbours, count components |
| Number of Connected Components | Medium | Same |
| Redundant Connection | Medium | First failed union |
| Graph Valid Tree | Medium | n − 1 edges and no failed union |
| Accounts Merge | Medium | Union by shared email |
| Longest Consecutive Sequence | Medium | Union x with x + 1 (alternative to #1) |
| Number of Islands II | Hard | Add land one cell at a time |

---

## #15 Tries (Prefix Trees)

### The core idea
A tree where each edge is a **character**. Words that share a prefix share a path. Insert, search and "any word starting with…" each take **O(length of the word)**, no matter how many words are stored.

Memory trick: **"Shared prefixes share a path."**

### How to recognise it
- Prefix questions: "starts with", autocomplete, search suggestions.
- Searching **many words at once** in a grid or text (Word Search II).
- Wildcard search (`.` matches any letter).
- Longest common prefix, word dictionaries.

### Template
```java
class Trie {
    private static class Node {
        Node[] children = new Node[26];
        boolean isWord;
    }

    private final Node root = new Node();

    public void insert(String word) {
        Node node = root;
        for (char c : word.toCharArray()) {
            int i = c - 'a';
            if (node.children[i] == null) node.children[i] = new Node();
            node = node.children[i];
        }
        node.isWord = true;                           // mark the end of a complete word
    }

    public boolean search(String word) {
        Node node = walk(word);
        return node != null && node.isWord;
    }

    public boolean startsWith(String prefix) {
        return walk(prefix) != null;
    }

    private Node walk(String s) {
        Node node = root;
        for (char c : s.toCharArray()) {
            node = node.children[c - 'a'];
            if (node == null) return null;
        }
        return node;
    }
}
```
**Each operation O(L)**, where L = word length. For a bigger alphabet, use `Map<Character, Node>` instead of an array.

---

### Worked problem: Design Add and Search Words (wildcard `.`)
**Insight:** a normal walk, but at a `.` try **every** child (DFS).
```java
class WordDictionary {
    private static class Node {
        Node[] children = new Node[26];
        boolean isWord;
    }

    private final Node root = new Node();

    public void addWord(String word) {
        Node node = root;
        for (char c : word.toCharArray()) {
            if (node.children[c - 'a'] == null) node.children[c - 'a'] = new Node();
            node = node.children[c - 'a'];
        }
        node.isWord = true;
    }

    public boolean search(String word) {
        return dfs(word, 0, root);
    }

    private boolean dfs(String word, int i, Node node) {
        if (node == null) return false;
        if (i == word.length()) return node.isWord;
        char c = word.charAt(i);
        if (c == '.') {
            for (Node child : node.children) {
                if (dfs(word, i + 1, child)) return true;
            }
            return false;
        }
        return dfs(word, i + 1, node.children[c - 'a']);
    }
}
```

### Common mistakes
- Forgetting `isWord`, so "app" is reported found just because "apple" exists.
- `search` vs `startsWith`: only `search` checks `isWord`.
- Using a Trie when a `HashSet` would do (exact-match only, no prefixes).

### 30-second revision
- Node = 26 children + `isWord`.
- Insert/search/startsWith in O(word length).
- Wildcard → DFS over all children at `.`.
- Word Search II = put all words in a Trie, then DFS the grid once.

### Practice list
| Problem | Difficulty | Key trick |
|---|---|---|
| Implement Trie | Medium | Template |
| Design Add and Search Words | Medium | DFS on `.` |
| Longest Common Prefix | Easy | Trie or vertical scan |
| Search Suggestions System | Medium | Trie or sort + binary search |
| Replace Words | Medium | Shortest root prefix |
| Word Search II | Hard | Trie + grid backtracking |

---

## #16 Dynamic Programming: 1-D

### The core idea
DP = **recursion + remembering answers**. If a problem can be broken into smaller versions of itself, and those smaller versions **repeat**, store each answer once and reuse it. This turns exponential time into polynomial.

**The 4-step recipe (say this in interviews):**
1. **State:** what does `dp[i]` mean? (e.g. "max money robbing houses 0..i")
2. **Recurrence:** how does `dp[i]` come from smaller states?
3. **Base cases:** the smallest answers you know directly.
4. **Order / answer:** fill from small to large; where's the final answer?

Two styles:
- **Top-down (memoisation):** write the recursion, cache results in a map/array. Easiest to come up with.
- **Bottom-up (tabulation):** fill an array in a loop. No recursion stack; often reducible to O(1) space.

Memory trick: **"What's my state, and where did I come from?"**

### How to recognise it
- "**Number of ways** to…", "**minimum / maximum** cost / profit / length".
- "Can you reach / make / partition…?"
- Choices at each step whose results depend on earlier choices.
- The brute-force recursion recomputes the same subproblems.

---

### Worked problem 1: Climbing Stairs (see all three styles once)
*1 or 2 steps at a time; how many ways to reach step n?* State: `ways(i) = ways(i-1) + ways(i-2)`.
```java
// 1. Top-down with memo
public int climbStairsMemo(int n) {
    return ways(n, new HashMap<>());
}
private int ways(int n, Map<Integer, Integer> memo) {
    if (n <= 2) return n;
    if (memo.containsKey(n)) return memo.get(n);
    int result = ways(n - 1, memo) + ways(n - 2, memo);
    memo.put(n, result);
    return result;
}

// 2. Bottom-up table
public int climbStairsTable(int n) {
    if (n <= 2) return n;
    int[] dp = new int[n + 1];
    dp[1] = 1; dp[2] = 2;
    for (int i = 3; i <= n; i++) dp[i] = dp[i - 1] + dp[i - 2];
    return dp[n];
}

// 3. O(1) space: only the last two values matter
public int climbStairs(int n) {
    if (n <= 2) return n;
    int prev2 = 1, prev1 = 2;
    for (int i = 3; i <= n; i++) {
        int cur = prev1 + prev2;
        prev2 = prev1;
        prev1 = cur;
    }
    return prev1;
}
```
**Time O(n).** Without memo, the plain recursion is O(2ⁿ).

---

### Worked problem 2: House Robber
*Can't rob two adjacent houses. Maximum money?*
**State:** best up to house i. **Choice:** skip it (`dp[i-1]`) or rob it (`dp[i-2] + nums[i]`).
```java
public int rob(int[] nums) {
    int prev2 = 0, prev1 = 0;                     // best up to i-2, best up to i-1
    for (int x : nums) {
        int cur = Math.max(prev1, prev2 + x);
        prev2 = prev1;
        prev1 = cur;
    }
    return prev1;
}
```
**Time O(n), Space O(1).**

---

### Worked problem 3: Coin Change
*Fewest coins to make `amount`; -1 if impossible.*
**State:** `dp[a]` = fewest coins for amount a. **Recurrence:** `dp[a] = 1 + min(dp[a - coin])`.
```java
public int coinChange(int[] coins, int amount) {
    int[] dp = new int[amount + 1];
    Arrays.fill(dp, amount + 1);                  // "infinity" (more than any real answer)
    dp[0] = 0;
    for (int a = 1; a <= amount; a++) {
        for (int coin : coins) {
            if (coin <= a) dp[a] = Math.min(dp[a], dp[a - coin] + 1);
        }
    }
    return dp[amount] > amount ? -1 : dp[amount];
}
```
**Time O(amount × coins).** Greedy (biggest coin first) fails here: coins [1,3,4], amount 6 → greedy gives 4+1+1, but 3+3 is better.

---

### Worked problem 4: Longest Increasing Subsequence
**State:** `dp[i]` = length of the longest increasing subsequence **ending at i**.
```java
public int lengthOfLIS(int[] nums) {
    int[] dp = new int[nums.length];
    Arrays.fill(dp, 1);
    int best = 1;
    for (int i = 1; i < nums.length; i++) {
        for (int j = 0; j < i; j++) {
            if (nums[j] < nums[i]) dp[i] = Math.max(dp[i], dp[j] + 1);
        }
        best = Math.max(best, dp[i]);
    }
    return best;
}
```
**Time O(n²).** Follow-up: **O(n log n)** with patience sorting: keep a `tails` list and binary-search where each number goes.

### Common mistakes
- Not defining the state precisely in words before coding.
- Wrong base cases (`dp[0]`), or forgetting "impossible" values (use infinity, not 0).
- `Integer.MAX_VALUE + 1` overflow: use `amount + 1` as infinity.
- Jumping straight to bottom-up. Write the recursion first, add a memo, then convert if needed.

### 30-second revision
- Overlapping subproblems + "count / min / max" → DP.
- Recipe: state → recurrence → base cases → order.
- Top-down (memo) is easiest to derive; bottom-up saves stack space.
- Only the last few states used → reduce to O(1) variables.
- Classic recurrences: stairs `dp[i-1] + dp[i-2]`; robber `max(dp[i-1], dp[i-2] + x)`; coins `min(dp[a - c] + 1)`.

### Practice list
| Problem | Difficulty | Key trick |
|---|---|---|
| Climbing Stairs | Easy | Fibonacci |
| Min Cost Climbing Stairs | Easy | `cost[i] + min(prev two)` |
| House Robber | Medium | Skip vs rob |
| House Robber II | Medium | Circle: run twice (exclude first / last) |
| Decode Ways | Medium | One-digit + two-digit options |
| Coin Change | Medium | Min over coins |
| Word Break | Medium | `dp[i]` = prefix breakable |
| Longest Increasing Subsequence | Medium | Ending-at-i state |
| Maximum Product Subarray | Medium | Track both max and min |
| Partition Equal Subset Sum | Medium | 0/1 knapsack (see #17) |

---

## #17 Dynamic Programming: 2-D

### The core idea
Same recipe as 1-D, but the state needs **two variables**: a grid position `(r, c)`, two string indexes `(i, j)`, or an item and a capacity `(item, capacity)`. Draw the table, fill it row by row, and each cell depends on its neighbours (above, left, diagonal).

Memory trick: **"Two inputs or a grid? Draw the table."**

### How to recognise it
- Grid paths: "number of paths", "minimum path sum".
- **Two strings**: common subsequence, edit distance, interleaving, matching.
- **Knapsack**: choose items under a capacity / reach a target sum.
- Palindromic substrings (`dp[i][j]` = is `s[i..j]` a palindrome).

---

### Worked problem 1: Unique Paths
*Robot moves only right or down in an m × n grid. How many paths?*
```java
public int uniquePaths(int m, int n) {
    int[][] dp = new int[m][n];
    for (int r = 0; r < m; r++) {
        for (int c = 0; c < n; c++) {
            if (r == 0 || c == 0) dp[r][c] = 1;               // first row/column: one way
            else dp[r][c] = dp[r - 1][c] + dp[r][c - 1];      // from above + from left
        }
    }
    return dp[m - 1][n - 1];
}
```
**Time O(m·n).** Space can drop to one row: `row[c] += row[c - 1]`.

---

### Worked problem 2: Longest Common Subsequence (the two-strings template)
*`"abcde"`, `"ace"` → 3.*
**State:** `dp[i][j]` = LCS of the first i chars of a and the first j chars of b.
```java
public int longestCommonSubsequence(String a, String b) {
    int m = a.length(), n = b.length();
    int[][] dp = new int[m + 1][n + 1];                       // extra row/col of 0s = empty prefix
    for (int i = 1; i <= m; i++) {
        for (int j = 1; j <= n; j++) {
            if (a.charAt(i - 1) == b.charAt(j - 1)) {
                dp[i][j] = dp[i - 1][j - 1] + 1;              // match: extend the diagonal
            } else {
                dp[i][j] = Math.max(dp[i - 1][j], dp[i][j - 1]);   // skip a char from one string
            }
        }
    }
    return dp[m][n];
}
```
**Time O(m·n).** **Edit Distance** uses the same table: on a mismatch take `1 + min(insert, delete, replace)` = `1 + min(dp[i][j-1], dp[i-1][j], dp[i-1][j-1])`.

---

### Worked problem 3: Partition Equal Subset Sum (0/1 knapsack)
*Can the array be split into two subsets with equal sums?* → Is there a subset summing to `total / 2`?
**State:** `dp[s]` = can some subset of the items seen so far make sum s.
```java
public boolean canPartition(int[] nums) {
    int total = Arrays.stream(nums).sum();
    if (total % 2 != 0) return false;
    int target = total / 2;

    boolean[] dp = new boolean[target + 1];
    dp[0] = true;                                             // empty subset makes 0
    for (int x : nums) {
        for (int s = target; s >= x; s--) {                   // go BACKWARDS so each item is used once
            dp[s] = dp[s] || dp[s - x];
        }
    }
    return dp[target];
}
```
**Time O(n × target).** This is the 2-D knapsack table `dp[item][sum]` squashed into one row.
- **0/1 knapsack** (each item once) → loop sums **backwards**.
- **Unbounded knapsack** (reuse items, e.g. Coin Change II) → loop sums **forwards**.

### Common mistakes
- Off-by-one with string DP: `dp` is size `(m+1) × (n+1)` and compares `charAt(i - 1)`.
- 0/1 knapsack looping forwards (silently reuses items).
- Forgetting to initialise the first row/column.
- Not checking parity before a "split into two equal halves" problem.

### 30-second revision
- Grid → `dp[r][c]` from above and left.
- Two strings → `(m+1) × (n+1)` table; match → diagonal + 1; mismatch → max/min of neighbours.
- Knapsack → `dp[sum]`; backwards for 0/1, forwards for unbounded.
- If a row only depends on the previous row, keep one row.

### Practice list
| Problem | Difficulty | Key trick |
|---|---|---|
| Unique Paths | Medium | Above + left |
| Minimum Path Sum | Medium | `grid + min(above, left)` |
| Longest Common Subsequence | Medium | Two-strings template |
| Longest Palindromic Substring | Medium | Expand around centre (or `dp[i][j]`) |
| Coin Change II | Medium | Unbounded knapsack, count ways |
| Target Sum | Medium | Reduce to subset sum |
| Partition Equal Subset Sum | Medium | 0/1 knapsack, backwards |
| Edit Distance | Medium | Insert / delete / replace |
| Interleaving String | Medium | `dp[i][j]` from a or b |
| Distinct Subsequences | Hard | Count matches |
| Regular Expression Matching | Hard | Handle `*` as zero or more |

---

## #18 Greedy

### The core idea
At each step, make the choice that looks **best right now**, and never go back. It's fast (often O(n) or O(n log n)), but it **only works when local best leads to global best**. Always sanity-check with a counterexample before trusting it.

Memory trick: **"Take the best now, if now never hurts later."**

### How to recognise it
- Scheduling and intervals (earliest end time first).
- "Can you reach the end?", "minimum jumps", "minimum number of …".
- Sorting first makes the right choice obvious.
- If greedy fails on a small counterexample, it's probably DP.

---

### Worked problem 1: Maximum Subarray (Kadane's algorithm)
*Largest sum of a contiguous subarray.*
**Insight:** if the running sum goes negative, it can only hurt what follows, so drop it and start fresh.
```java
public int maxSubArray(int[] nums) {
    int current = nums[0], best = nums[0];
    for (int i = 1; i < nums.length; i++) {
        current = Math.max(nums[i], current + nums[i]);    // extend, or start again here
        best = Math.max(best, current);
    }
    return best;
}
```
**Time O(n), Space O(1).** (Kadane is also viewed as DP; either label is fine.)

---

### Worked problem 2: Jump Game
*`nums[i]` = max jump from i. Can you reach the last index?*
```java
public boolean canJump(int[] nums) {
    int farthest = 0;
    for (int i = 0; i < nums.length; i++) {
        if (i > farthest) return false;                    // can't even reach i
        farthest = Math.max(farthest, i + nums[i]);
    }
    return true;
}
```
**Time O(n).**

---

### Worked problem 3: Gas Station
*Circular route; `gas[i]` available, `cost[i]` to reach the next station. Find the start index, or -1.*
**Insights:** if total gas < total cost, it's impossible. Otherwise, whenever the tank goes negative, no station between the start and here can work, so restart from the next one.
```java
public int canCompleteCircuit(int[] gas, int[] cost) {
    int total = 0, tank = 0, start = 0;
    for (int i = 0; i < gas.length; i++) {
        int diff = gas[i] - cost[i];
        total += diff;
        tank += diff;
        if (tank < 0) {
            start = i + 1;
            tank = 0;
        }
    }
    return total < 0 ? -1 : start;
}
```
**Time O(n).**

### Common mistakes
- Using greedy without checking it: try a small counterexample (Coin Change with [1,3,4] breaks greedy).
- Sorting by the wrong key (intervals: often end time, not start).
- Kadane with all-negative arrays: initialise with `nums[0]`, not 0.

### 30-second revision
- Best local choice, no going back. Prove it, or find a counterexample.
- Kadane: `cur = max(x, cur + x)`.
- Reachability: track `farthest`.
- Gas station: total ≥ 0 means a solution exists; reset the start when the tank goes negative.
- Intervals: sort by end.

### Practice list
| Problem | Difficulty | Key trick |
|---|---|---|
| Best Time to Buy and Sell Stock II | Medium | Take every upward step |
| Maximum Subarray | Medium | Kadane |
| Jump Game | Medium | Farthest reach |
| Jump Game II | Medium | BFS-style levels of reach |
| Gas Station | Medium | Reset start on a negative tank |
| Hand of Straights | Medium | TreeMap, start from the smallest |
| Partition Labels | Medium | Last occurrence of each char |
| Valid Parenthesis String | Medium | Track min/max open count |
| Task Scheduler | Medium | Count the most frequent task |

---

## #19 Bit Manipulation

### The core idea
Work directly on the binary form of numbers. A few tricks solve whole problems in O(1) space.

### Operators
| Op | Name | Example (5 = `0101`, 3 = `0011`) |
|---|---|---|
| `&` | AND | `5 & 3 = 1` (`0001`) |
| `\|` | OR | `5 \| 3 = 7` (`0111`) |
| `^` | XOR | `5 ^ 3 = 6` (`0110`) |
| `~` | NOT | `~5 = -6` |
| `<<` | left shift | `5 << 1 = 10` (× 2) |
| `>>` | right shift (keeps sign) | `-8 >> 1 = -4` |
| `>>>` | unsigned right shift | fills with 0s; use for "treat as unsigned" |

### Tricks worth memorising
| Trick | What it does |
|---|---|
| `x ^ x = 0`, `x ^ 0 = x` | XOR cancels pairs → find the unique element |
| `x & (x - 1)` | Removes the lowest set bit → count bits, check power of 2 |
| `x & -x` | Isolates the lowest set bit |
| `(x >> i) & 1` | Reads bit i |
| `x \| (1 << i)` | Sets bit i |
| `x & ~(1 << i)` | Clears bit i |
| `x > 0 && (x & (x - 1)) == 0` | x is a power of 2 |

Memory trick: **"XOR cancels pairs; `x & (x-1)` drops the last 1."**

### How to recognise it
- "Every element appears twice except one".
- "Without extra space", "without using + or −".
- Counting 1-bits, powers of 2, reversing bits.
- Subsets of a small set (n ≤ 20): each subset is a bitmask from `0` to `(1 << n) - 1`.

---

### Worked problem 1: Single Number
*Every number appears twice except one. Find it in O(n) time, O(1) space.*
```java
public int singleNumber(int[] nums) {
    int result = 0;
    for (int x : nums) result ^= x;        // pairs cancel to 0; the single one remains
    return result;
}
```

---

### Worked problem 2: Number of 1 Bits
```java
public int hammingWeight(int n) {
    int count = 0;
    while (n != 0) {
        n &= (n - 1);                      // drop the lowest set bit
        count++;
    }
    return count;
}
```
Loops once per set bit. `Integer.bitCount(n)` is the built-in.

---

### Worked problem 3: Counting Bits (bits + DP)
*For every i from 0 to n, count its 1-bits.*
```java
public int[] countBits(int n) {
    int[] bits = new int[n + 1];
    for (int i = 1; i <= n; i++) {
        bits[i] = bits[i >> 1] + (i & 1);  // i = (i/2 shifted left) + its last bit
    }
    return bits;
}
```
**Time O(n).**

---

### Worked problem 4: Missing Number
*Numbers 0..n with one missing.* XOR every index and every value; matching pairs cancel.
```java
public int missingNumber(int[] nums) {
    int result = nums.length;
    for (int i = 0; i < nums.length; i++) result ^= i ^ nums[i];
    return result;
}
```
(The sum formula `n(n+1)/2 − sum` also works; XOR can't overflow.)

### Common mistakes
- Operator precedence: `x & 1 == 0` means `x & (1 == 0)`. Write `(x & 1) == 0`.
- Using `>>` where unsigned behaviour is needed (`>>>`).
- Forgetting that Java `int` is 32-bit signed; use `long` and `1L << i` for i ≥ 31.

### 30-second revision
- XOR cancels pairs → single / missing number.
- `x & (x - 1)` drops the lowest 1 → count bits, power of two.
- Read/set/clear bit i with shifts.
- Bitmask from 0 to `2ⁿ − 1` = all subsets.
- Always bracket bit expressions.

### Practice list
| Problem | Difficulty | Key trick |
|---|---|---|
| Single Number | Easy | XOR all |
| Number of 1 Bits | Easy | `n & (n - 1)` |
| Counting Bits | Easy | `bits[i >> 1] + (i & 1)` |
| Reverse Bits | Easy | Shift out right, shift in left |
| Missing Number | Easy | XOR indexes and values |
| Power of Two | Easy | `n > 0 && (n & (n - 1)) == 0` |
| Sum of Two Integers | Medium | XOR = sum without carry, AND << 1 = carry |
| Single Number II | Medium | Count each bit mod 3 |

---

## Templates cheat sheet (one page)

| # | Pattern | Clue in the problem | Core move | Typical complexity |
|---|---|---|---|---|
| 1 | Hashing | Pair, duplicate, count, group | Map / set lookup | O(n) |
| 2 | Two Pointers | Sorted, pair sum, in place | Squeeze ends / slow-fast | O(n) |
| 3 | Sliding Window | Contiguous longest/shortest | Grow right, shrink left | O(n) |
| 4 | Prefix Sum | Subarray sum = K, range sums | `prefix[r+1] - prefix[l]`, map `{0:1}` | O(n) |
| 5 | Monotonic Stack | Next greater/smaller | Pop while the order breaks | O(n) |
| 6 | Binary Search | Sorted, min X such that | `lo < hi`, `hi = mid` | O(log n) |
| 7 | Linked List | `ListNode head` | Dummy, reverse, fast/slow | O(n) |
| 8 | Trees | `TreeNode root` | Recurse on children / BFS by level | O(n) |
| 9 | Heap | Top K, Kth, median | Min-heap of size K | O(n log k) |
| 10 | Intervals | `[start, end]` pairs | Sort by start, compare with last | O(n log n) |
| 11 | Backtracking | All combinations/permutations | Choose, explore, un-choose | Exponential |
| 12 | Graphs | Grid, nodes/edges, min steps | DFS / BFS / Dijkstra + visited | O(V + E) |
| 13 | Topological Sort | Prerequisites, order | In-degree queue (Kahn) | O(V + E) |
| 14 | Union-Find | Connected groups, dynamic edges | `find` + `union` | ~O(1) per op |
| 15 | Trie | Prefix, autocomplete, many words | Char-by-char tree | O(word length) |
| 16 | 1-D DP | Ways / min / max, one index | `dp[i]` from `dp[i-1]`, `dp[i-2]` | O(n) – O(n²) |
| 17 | 2-D DP | Grid, two strings, knapsack | `dp[i][j]` from neighbours | O(m·n) |
| 18 | Greedy | Local best works | Sort + single pass | O(n log n) |
| 19 | Bits | Unique element, no extra space | XOR, `x & (x-1)` | O(n) / O(1) |

### Quick decision flow
1. **Sorted input?** → Two Pointers or Binary Search.
2. **Contiguous subarray/substring?** → Sliding Window (positives) or Prefix Sum (negatives / exact sum).
3. **Top / Kth / median?** → Heap.
4. **Tree or graph?** → DFS (explore) / BFS (fewest steps) / Topological Sort (dependencies) / Union-Find (groups).
5. **All possibilities?** → Backtracking.
6. **Count / min / max with repeated subproblems?** → DP (check greedy against a counterexample first).
7. **Need O(1) lookups?** → Hashing.

---

## Study plan

**How to practise each pattern:**
1. Read the section and type out the template from memory.
2. Solve the **worked problems** without looking. Compare with the notes.
3. Do the **practice list**: give each problem 25–30 minutes. If stuck, read only the hint ("Key trick" column), then try again.
4. **Spaced repetition:** re-solve every problem you got stuck on after **3 days**, then after **1 week**. Keep a simple list of "problems to redo".
5. At the end of each week, explain one problem out loud as if in an interview (clarify → brute force → optimise → code → dry run → complexity).

**Suggested order (one pattern a week, ~20 weeks):**
- **Weeks 1–5:** Hashing, Two Pointers, Sliding Window, Prefix Sum, Stack. These build speed and confidence.
- **Weeks 6–9:** Binary Search, Linked List, Trees, Heap.
- **Weeks 10–14:** Intervals, Backtracking, Graphs, Topological Sort, Union-Find + Tries.
- **Weeks 15–18:** 1-D DP (2 weeks), 2-D DP (2 weeks).
- **Weeks 19–20:** Greedy + Bits, then **mixed practice**: random problems where you have to identify the pattern yourself.

**Well-known problem lists** to follow after these notes: **Blind 75** (core set) and **NeetCode 150** (Blind 75 plus more, grouped by these same patterns).

---

## Interview-day checklist

- [ ] Repeat the problem in your own words; confirm input/output with an example.
- [ ] Ask about constraints (size of n, negatives, duplicates, empty input, sorted?).
- [ ] State the brute force and its complexity before optimising.
- [ ] Name the pattern out loud and say *why* it fits.
- [ ] Write clean code: meaningful names, small helper methods.
- [ ] Dry run with the example, then an edge case (empty, one element, all same, negative).
- [ ] State time and space complexity, and mention a possible follow-up improvement.
- [ ] Think aloud the whole time. Silence is the most common reason good candidates get marked down.

---

**You've covered all 19 patterns.** Next step: start mixed practice, picking random problems from NeetCode 150 and naming the pattern before you write any code.
