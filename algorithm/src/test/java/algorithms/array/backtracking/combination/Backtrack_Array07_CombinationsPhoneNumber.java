package algorithms.array.backtracking.combination;

import java.util.*;

import org.testng.annotations.Test;;
/***
 * https://leetcode.com/problems/letter-combinations-of-a-phone-number/
 * https://www.youtube.com/watch?v=21OuwqIC56E&list=PLi9RQVmJD2fapKJ4DnZzAn55NJfo5IM1c&index=14
 * 
 *  Given a
 * string containing digits from 2-9 inclusive, return all possible letter
 * combinations that the number could represent. Return the answer in any order.
 * 
 * A mapping of digit to letters (just like on the telephone buttons) is given
 * below. Note that 1 does not map to any letters.
 * 
 * Example 1:
 * Input: digits = "23" Output: ["ad","ae","af","bd","be","bf","cd","ce","cf"]
 *
 * Example 2:
 * Input: digits = "" Output: []
 *
 * Example 3:
 * Input: digits = "2" Output: ["a","b","c"]
 *
 * Constraints:
 * 0 <= digits.length <= 4 digits[i] is a digit in the range ['2', '9'].
 * 
 */
public class Backtrack_Array07_CombinationsPhoneNumber {

    @Test
    private void test() {
        System.out.println(letterCombinations("23"));
    }

    /**
     * ------------
     * Time complexity:
     * ------------
     * Time complexity : O(4^N * N)
     * Why ? Each digit maps to at most 4 letters:
     * 7 -> pqrs (4)
     * 9 -> wxyz (4)
     * others -> 3. Worst case assume 4 each.
     * So, we have 4 ^ N Choices.
     * Backtracking inner for loop takes O(N). So Time complexity is O(4^N * N)
     * ------------
     * Space complexity:
     * ------------
     * O(4^N * N)  (output)
     * O(N)        (recursion stack)
     * <p>
     * Total → O(4^N * N)
     * Space complexity: O(N)
     * ==================
     * Key Optimizations
     * char[] Primitive Array instead of StringBuilder / String Concatenation:
     * Using string concatenation (str + char) creates a new String instance at every step of the recursion, causing massive heap allocations and Garbage Collection (GC) overhead. Passing a mutable fixed-size char[] buffer avoids all intermediate object allocations.
     *
     * 2D char[][] Lookup Table:
     * Using a multidimensional char[][] primitive arrayindexed directly via arithmetic (digits.charAt(index) - '0') is faster than querying a String[] array and converting characters on the fly via .toCharArray().
     *
     * In-Place Mutation:
     * Instead of appending and calling .deleteCharAt() or maintaining a recursive state stack with string slices, we overwrite current[index] = c directly, eliminating backtracking cleanup overhead.
     */
    // Lookup table for digit-to-letters mapping indexed directly by (digit - '0')
    private static final char[][] MAP = {
            {},                  // 0
            {},                  // 1
            {'a', 'b', 'c'},      // 2
            {'d', 'e', 'f'},      // 3
            {'g', 'h', 'i'},      // 4
            {'j', 'k', 'l'},      // 5
            {'m', 'n', 'o'},      // 6
            {'p', 'q', 'r', 's'}, // 7
            {'t', 'u', 'v'},      // 8
            {'w', 'x', 'y', 'z'}  // 9
    };

    public List<String> letterCombinations(String digits) {
        List<String> result = new ArrayList<>();
        if (digits == null || digits.isEmpty()) {
            return result;
        }

        // Reusable character array to hold the current combination without object allocation
        char[] current = new char[digits.length()];
        backtrack(digits, 0, current, result);
        return result;
    }

    private void backtrack(String digits, int index, char[] current, List<String> result) {
        // Base case: we have formed a complete combination
        if (index == digits.length()) {
            result.add(new String(current));
            return;
        }

        char[] letters = MAP[digits.charAt(index) - '0'];
        for (char c : letters) {
            current[index] = c; // Mutate character in-place at the current depth
            backtrack(digits, index + 1, current, result);
        }
    }
}
