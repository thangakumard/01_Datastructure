package algorithms.array.binarySearch;

import org.testng.annotations.Test;

/***
 * https://leetcode.com/problems/search-insert-position
 * Given a sorted array of distinct integers and a target value, return the index if the target is found. If not, return the index where it would be if it were inserted in order.
 * You must write an algorithm with O(log n) runtime complexity.
 *
 *
 *
 * Example 1:
 * Input: nums = [1,3,5,6], target = 5
 * Output: 2
 *
 * Example 2:
 * Input: nums = [1,3,5,6], target = 2
 * Output: 1
 *
 * Example 3:
 * Input: nums = [1,3,5,6], target = 7
 * Output: 4
 *
 * Constraints:
 * 1 <= nums.length <= 104
 * -104 <= nums[i] <= 104
 * nums contains distinct values sorted in ascending order.
 * -104 <= target <= 104
 */
public class BinarySearch04_FloorOfaNumber {

	 @Test
	  public void main() {
	    System.out.println(this.searchFloorOfANumber(new int[] { 4, 6, 10 }, 6));
	    System.out.println(this.searchFloorOfANumber(new int[] { 1, 3, 8, 10, 15, 15 }, 12));
	    System.out.println(this.searchFloorOfANumber(new int[] { 4, 6, 10 }, 17));
	    System.out.println(this.searchFloorOfANumber(new int[] { 4, 6, 10 }, -1));
	  }
	 
	 private int searchFloorOfANumber(int[] input, int key) {
		 if(input[0] > key) {
			 return -1;
		 }
		 int start = 0, end = input.length-1;
		 
		 while(start <= end) {
			 int mid = start + (end - start)/2;
			 if(input[mid] > key) {
				 end = mid - 1;
			 }
			 else if(input[mid] < key) {
				 start = mid + 1;
			 }else {
				 return input[mid];
			 }
		 }
		 return input[end];
	 }
	 
}
