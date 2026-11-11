package algorithms.google;

/***
 *           Internal<len=26>
 *            /            \
 *   Leaf<len=5>:ABCDE     Internal<len=21>
 *                          /               \
 *             Leaf<len=10>:FGHIJKLMNO     Leaf<len=11>:PQRSTUVWXYZ
 *
 * Had given this kind of structure where lead node will have some text along with it.
 * First I need to write the datastructure or class to represent this structure.
 * Then write a function to find the substring in the given internal with strdindex and of given length
 * String findSubstring(Internal iternal,int strIndex, int length) -> substring of internal
 *
 * Input: Internal<len=21>, 5, 10
 * Output:  KLMNOPQRST
 *
 * Input: Internal<len=21>, 11, 5
 * Output:  QRSTUV
 */

// Abstract base node for the Rope
abstract class RopeNode {
    int len; // Total length of the string represented by this node
    abstract void getSubstring(int start, int length, StringBuilder sb);
}

// Leaf Node holds the actual text
class LeafNode extends RopeNode {
    String text;

    public LeafNode(String text) {
        this.text = text;
        this.len = text.length();
    }

    @Override
    void getSubstring(int start, int length, StringBuilder sb) {
        if (length <= 0) return;
        int end = Math.min(start + length, len);
        sb.append(text, start, end);
    }
}

// Internal Node points to left and right children and stores the left subtree's length
class InternalNode extends RopeNode {
    RopeNode left;
    RopeNode right;
    int leftLen; // Length of the left subtree

    public InternalNode(RopeNode left, RopeNode right) {
        this.left = left;
        this.right = right;
        this.leftLen = (left != null) ? left.len : 0;
        this.len = this.leftLen + (right != null ? right.len : 0);
    }

    @Override
    void getSubstring(int start, int length, StringBuilder sb) {
        if (length <= 0) return;

        // Case 1: The requested start index falls within the left subtree
        if (left != null && start < leftLen) {
            int charsFromLeft = Math.min(length, leftLen - start);
            left.getSubstring(start, charsFromLeft, sb);

            // If we still need more characters, continue into the right subtree
            int remainingLength = length - charsFromLeft;
            if (remainingLength > 0 && right != null) {
                right.getSubstring(0, remainingLength, sb);
            }
        }
        // Case 2: The requested start index is entirely in the right subtree
        else if (right != null) {
            right.getSubstring(start - leftLen, length, sb);
        }
    }
}

// Main helper class
public class RopeSubstring {
    public static String findSubstring(RopeNode root, int strIndex, int length) {
        if (root == null || strIndex < 0 || length <= 0 || strIndex >= root.len) {
            return "";
        }

        StringBuilder sb = new StringBuilder();
        int actualLength = Math.min(length, root.len - strIndex);
        root.getSubstring(strIndex, actualLength, sb);
        return sb.toString();
    }

    // Example test case matching your prompt structure
    public static void main(String[] args) {
        // Constructing the tree:
        // Left child of root: Leaf<len=5>: ABCDE
        RopeNode leaf1 = new LeafNode("ABCDE");

        // Right subtree: Internal<len=21> with leaves FGHIJKLMNO and PQRSTUVWXYZ
        RopeNode leaf2 = new LeafNode("FGHIJKLMNO");     // len 10
        RopeNode leaf3 = new LeafNode("PQRSTUVWXYZ");   // len 11
        RopeNode internalRight = new InternalNode(leaf2, leaf3); // len 21

        // Root: Internal<len=26>
        RopeNode root = new InternalNode(leaf1, internalRight); // len 5 + 21 = 26

        // Test Input 1: Internal<len=21>, index 5, length 10
        // (Note: To query the Internal<len=21> node directly, we pass internalRight)
        String result1 = findSubstring(internalRight, 5, 10);
        System.out.println("Input: Internal<len=21>, 5, 10");
        System.out.println("Output: " + result1); // Expected: KLMNOPQRST

        // Test Input 2: Root node, index 5, length 10 (testing full tree traversal)
        String result2 = findSubstring(root, 5, 10);
        System.out.println("\nInput: Root(Internal<len=26>), 5, 10");
        System.out.println("Output: " + result2); // Expected: FGHIJKLMNO
    }
}
