package algorithms.array.intervals.startByEndTime;

import java.util.Arrays;

public class MinArrowToBurstBollons {
    /***
     * Time complexity: O (n log n)
     * Space Complexity: O (log n)
     */
    public int findMinArrowShots(int[][] points) {
        if(points == null || points.length == 0) return 0;
        int arrows = 1;
        Arrays.sort(points, (a, b) -> Integer.compare(a[1],b[1]));
        int lastArrowPos = points[0][1];

        for(int i=1; i < points.length; i++){
            if(lastArrowPos < points[i][0]){
                arrows++;
                lastArrowPos = points[i][1];
            }
        }

        return arrows;
    }
}
