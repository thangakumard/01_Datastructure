package myInterviews.Apple;

import java.util.*;
import java.util.stream.Collectors;
/***
Problem

Design a RunningAverage class:

add(int x) adds a value to the stream and returns the new average.
getCurrent() returns the current average without changing anything.

The key trap is the last line, ra.add(Integer.MAX_VALUE). If you keep the running sum in an int, it overflows and the average becomes negative.

Algorithm / Pattern

This is a streaming aggregate, also called an online algorithm. It is not BFS, DFS, sliding window or backtracking.

Instead of storing every element, keep two numbers, the running sum and the count. Each add updates both in O(1), and the average is just sum / count. You never need to look at past elements again.
*/
class RunningAverage {
    private long sum;   // long, not int: avoids overflow on large inputs
    private long count;

    /** Adds a value to the stream and returns the updated average. */
    public double add(int value) {
        sum += value;
        count++;
        return getCurrent();
    }

    /** Returns the current average, or 0.0 if no values have been added. */
    public double getCurrent() {
        if (count == 0) {
            return 0.0;               // avoid divide-by-zero
        }
        return (double) sum / count;  // cast before dividing: avoids integer division
    }
}

class Solution {
    public static void main(String[] args) {
        RunningAverage ra = new RunningAverage();

        System.out.println(ra.getCurrent());              // 0.0

        System.out.println(ra.add(1));                    // 1.0
        System.out.println(ra.add(2));                    // 1.5
        System.out.println(ra.add(3));                    // 2.0
        System.out.println(ra.add(78));                   // 21.0
        System.out.println(ra.add(11));                   // 19.0
        System.out.println(ra.getCurrent());              // 19.0

        System.out.println(ra.add(Integer.MAX_VALUE));    // 3.57913957E8
    }
}
