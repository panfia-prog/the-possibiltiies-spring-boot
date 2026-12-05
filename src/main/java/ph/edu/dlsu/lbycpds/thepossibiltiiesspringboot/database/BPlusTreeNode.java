package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.database;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// B+ Tree Node Program from: https://www.geeksforgeeks.org/java/java-program-to-implement-b-tree/
class BPlusTreeNode {
    boolean isLeaf;

    List<Integer> keys;
    List<BPlusTreeNode> children;

    // Link to the next leaf node
    BPlusTreeNode next;

    public BPlusTreeNode(boolean isLeaf) {
        this.isLeaf = isLeaf;
        this.keys = new ArrayList<>();
        this.children = new ArrayList<>();
        this.next = null;
    }
}
