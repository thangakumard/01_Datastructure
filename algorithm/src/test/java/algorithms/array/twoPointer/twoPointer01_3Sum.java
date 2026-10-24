package algorithms.array.twoPointer;

import java.util.*;

import org.testng.annotations.Test;

/***
 * https://leetcode.com/problems/3sum/description/
 *
 * Given an array nums of n integers, are there elements a, b, c in nums
 *  such that a + b + c = 0? Find all unique triplets in the array which gives the sum of zero.
Notice that the solution set must not contain duplicate triplets.

Example 1:
Input: nums = [-1,0,1,2,-1,-4]
Output: [[-1,-1,2],[-1,0,1]]

Example 2:
Input: nums = []
Output: []

Example 3:
Input: nums = [0]
Output: []

Constraints:
0 <= nums.length <= 3000
-105 <= nums[i] <= 105
 */

public class twoPointer01_3Sum {

	@Test
	public void test() {
		int[] input = { -1, 0, 1, 2, -1, -4 };
		System.out.println(threeSum(input));
	}

	/***
	 * Time Complexity: O(n^2). twoSumII is O(n), and we call it n times.
	 * Sorting the array takes O(nlogn), so overall complexity is O(nlogn + n^2)
	 * This is asymptotically equivalent to O(n ^ 2)
	 *
	 Space Complexity: from O(logn) to O(n), depending on the implementation of the sorting algorithm.
	 For the purpose of complexity analysis, we ignore the memory required for the output.
	 */
	public List<List<Integer>> threeSum(int[] nums) {
		if(nums == null || nums.length == 0) return new ArrayList<>();

		Arrays.sort(nums); //O(n log n)
		List<List<Integer>> result = new ArrayList<>();
		for(int i=0; i < nums.length-2; i++){
			if(nums[i] > 0) break;
			if(i == 0 || nums[i] != nums[i-1]){
				twoSum(nums, i , result); //O(n)
			}
		}
		return result;
	}
	private void twoSum(int[] nums, int i, List<List<Integer>> result){
		int left = i+1, right = nums.length-1;
		while(left < right){
			int sum = nums[i] + nums[left] + nums[right];

			if(sum < 0){
				left++;
			}else if(sum > 0){
				right--;
			}else{
				result.add(Arrays.asList(nums[i], nums[left++], nums[right--]));
				while(left < right && nums[left] == nums[left-1]) left++;
				while(left < right && nums[right] == nums[right+1]) right--;
			}

		}
	}
}
