package algorithms.array.binarySearch;

import org.assertj.core.api.Assertions;
import org.testng.annotations.Test;

/***
 * https://leetcode.com/problems/search-in-rotated-sorted-array-ii
 There is an integer array nums sorted in non-decreasing order (not necessarily with distinct values).

 Before being passed to your function, nums is rotated at an unknown pivot index k (0 <= k < nums.length) such that the resulting array is [nums[k], nums[k+1], ..., nums[n-1], nums[0], nums[1], ..., nums[k-1]] (0-indexed). For example, [0,1,2,4,4,4,5,6,6,7] might be rotated at pivot index 5 and become [4,5,6,6,7,0,1,2,4,4].

 Given the array nums after the rotation and an integer target, return true if target is in nums, or false if it is not in nums.

 You must decrease the overall operation steps as much as possible.



 Example 1:

 Input: nums = [2,5,6,0,0,1,2], target = 0
 Output: true
 Example 2:

 Input: nums = [2,5,6,0,0,1,2], target = 3
 Output: false


 Constraints:

 1 <= nums.length <= 5000
 -104 <= nums[i] <= 104
 nums is guaranteed to be rotated at some pivot.
 -104 <= target <= 104


 Follow up: This problem is similar to Search in Rotated Sorted Array, but nums may contain duplicates. Would this affect the runtime complexity? How and why?
 */
public class BinarySearch01_SearchInRotatedSortedArray_II {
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
    public boolean search(int[] nums, int target) {
            int left = 0;
            int right = nums.length - 1;

            while (left <= right) {
                int mid = left + (right - left) / 2;

                // If target is found, return true
                if (nums[mid] == target) {
                    return true;
                }

                // Handle duplicates: shrink boundaries if we can't determine the sorted half
                if (nums[left] == nums[mid] && nums[mid] == nums[right]) {
                    left++;
                    right--;
                }
                // Check if the left half is sorted
                else if (nums[left] <= nums[mid]) {
                    // Check if target lies within the sorted left half
                    if (nums[left] <= target && target < nums[mid]) {
                        right = mid - 1;
                    } else {
                        left = mid + 1;
                    }
                }
                // Otherwise, the right half must be sorted
                else {
                    // Check if target lies within the sorted right half
                    if (nums[mid] < target && target <= nums[right]) {
                        left = mid + 1;
                    } else {
                        right = mid - 1;
                    }
                }
            }

            return false;
        }
}
