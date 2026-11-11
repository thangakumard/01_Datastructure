package algorithms.google;

import java.util.HashSet;
import java.util.Set;

public class LockCombinationSolver {

    public static int countNumberCombinations(int[] user, int[] bypass, int tolerance, int numOptions) {
        int n = user.length;
        int userCount = 1;
        int bypassCount = 1;
        int intersectionCount = 1;

        for (int i = 0; i < n; i++) {
            // Get valid digits for the current position for both user and bypass
            Set<Integer> userValid = getValidDigits(user[i], tolerance, numOptions);
            Set<Integer> bypassValid = getValidDigits(bypass[i], tolerance, numOptions);

            userCount *= userValid.size();
            bypassCount *= bypassValid.size();

            // Find the intersection of valid digits for this position
            Set<Integer> intersection = new HashSet<>(userValid);
            intersection.retainAll(bypassValid);
            intersectionCount *= intersection.size();
        }

        // Inclusion-Exclusion Principle: Total = User + Bypass - Intersection
        return userCount + bypassCount - intersectionCount;
    }

    private static Set<Integer> getValidDigits(int target, int tolerance, int numOptions) {
        Set<Integer> valid = new HashSet<>();
        for (int i = 0; i < numOptions; i++) {
            int dist = Math.abs(i - target);
            int circularDist = Math.min(dist, numOptions - dist);
            if (circularDist <= tolerance) {
                valid.add(i);
            }
        }
        return valid;
    }

    public static void main(String[] args) {
        int[] user = {0, 1, 2};
        int[] bypass = {3, 4, 5};
        int tolerance = 2;
        int numOptions = 10;

        int result = countNumberCombinations(user, bypass, tolerance, numOptions);
        System.out.println("Total distinct combinations: " + result); // Output: 242
    }
}
