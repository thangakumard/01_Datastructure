package algorithms.array.binarySearch;

import org.assertj.core.api.Assertions;
import org.testng.annotations.Test;

/***
 * <a href="https://leetcode.com/problems/search-in-rotated-sorted-array">search-in-rotated-sorted-array</a>
 * There is an integer array nums sorted in ascending order (with distinct values).
 * Prior to being passed to your function, nums is possibly left rotated at an unknown index k (1 <= k < nums.length) such that the resulting array is [nums[k], nums[k+1], ..., nums[n-1], nums[0], nums[1], ..., nums[k-1]] (0-indexed). For example, [0,1,2,4,5,6,7] might be left rotated by 3 indices and become [4,5,6,7,0,1,2].
 * Given the array nums after the possible rotation and an integer target, return the index of target if it is in nums, or -1 if it is not in nums.
 * You must write an algorithm with O(log n) runtime complexity.
 *
 * Example 1:
 * Input: nums = [4,5,6,7,0,1,2], target = 0
 * Output: 4
 *
 * Example 2:
 * Input: nums = [4,5,6,7,0,1,2], target = 3
 * Output: -1
 *
 * Example 3:
 * Input: nums = [1], target = 0
 * Output: -1
 *
 * Constraints:
 * 1 <= nums.length <= 5000
 * -104 <= nums[i] <= 104
 * All values of nums are unique.
 * nums is an ascending array that is possibly rotated.
 * -104 <= target <= 104
 */
public class BinarySearch01_SearchInRotatedSortedArray {
    @Test
    private void test() {
        int[] input = { 4, 5, 6, 7, 0, 1, 2 };
        Assertions.assertThat(search(input, 0)).isEqualTo(4);

    }

    /*
     * Time complexity O(log n)
     * Space complexity O(1)
     * Approach : Binary search
     */
    private int search(int[] input, int target) {

        int start = 0, end = input.length - 1;

        while (start <= end) {
            int mid = start + (end - start) / 2;

            if (input[mid] == target)
                return mid;
            else if(input[mid] >= input[start]){
                if(input[start] <= target && target < input[mid]){
                    end = mid-1;
                }else{
                    start = mid+1;
                }
            }else{
                if(input[mid] < target && target <= input[end]){
                    start = mid+1;
                }else{
                    end = mid-1;
                }
            }
        }

        return -1;
    }
}
