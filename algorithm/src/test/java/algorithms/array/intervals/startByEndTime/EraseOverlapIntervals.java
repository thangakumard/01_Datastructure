package algorithms.array.intervals.startByEndTime;

import java.util.Arrays;

/**
 * https://leetcode.com/problems/non-overlapping-intervals/
 * Given an array of intervals where intervals[i] = [starti, endi], return the minimum number of intervals you need to remove to make the rest of the intervals non-overlapping.
 * Note that intervals which only touch at a point are non-overlapping. For example, [1, 2] and [2, 3] are non-overlapping.
 *
 * Example 1:
 * Input: intervals = [[1,2],[2,3],[3,4],[1,3]]
 * Output: 1
 * Explanation: [1,3] can be removed and the rest of the intervals are non-overlapping.
 *
 * Example 2:
 * Input: intervals = [[1,2],[1,2],[1,2]]
 * Output: 2
 * Explanation: You need to remove two [1,2] to make the rest of the intervals non-overlapping.
 *
 * Example 3:
 * Input: intervals = [[1,2],[2,3]]
 * Output: 0
 * Explanation: You don't need to remove any of the intervals since they're already non-overlapping.
 *
 * Constraints:
 * 1 <= intervals.length <= 105
 * intervals[i].length == 2
 * -5 * 104 <= starti < endi <= 5 * 104
 */
public class EraseOverlapIntervals {
     /***
     * Time complexity: O (n log n)
     * Space Complexity: O (log n)
     */
     public int eraseOverlapIntervals(int[][] intervals) {
         if (intervals == null || intervals.length == 0) {
             return 0;
         }

         // 1. Sort intervals by end time in ascending order
         Arrays.sort(intervals, (a, b) -> Integer.compare(a[1], b[1]));

         int count = 0; // Number of intervals to remove
         int prevEnd = intervals[0][1]; // End time of the first kept interval

         // 2. Iterate through the rest of the intervals
         for (int i = 1; i < intervals.length; i++) {
             int currentStart = intervals[i][0];
             int currentEnd = intervals[i][1];

             if (currentStart < prevEnd) {
                 // Overlap detected: remove current interval
                 count++;
             } else {
                 // No overlap: keep current interval and update end time boundary
                 prevEnd = currentEnd;
             }
         }

         return count;
     }
}
