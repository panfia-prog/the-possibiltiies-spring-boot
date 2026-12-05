package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.database;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// B+ Tree Program from: https://www.geeksforgeeks.org/java/java-program-to-implement-b-tree/
class BPlusTree {
    private BPlusTreeNode root;

    // Maximum number of children per internal node
    private final int order;

    public BPlusTree(int order) {
        if (order < 3) {
            throw new IllegalArgumentException(
                    "Order must be at least 3"
            );
        }

        root = new BPlusTreeNode(true);
        this.order = order;
    }

    // Find the appropriate leaf node
    private BPlusTreeNode findLeaf(int key) {
        BPlusTreeNode node = root;

        while (!node.isLeaf) {
            int i = 0;

            while (i < node.keys.size()
                    && key >= node.keys.get(i)) {
                i++;
            }

            node = node.children.get(i);
        }

        return node;
    }

    // Insert a key into the B+ Tree
    public void insert(int key) {
        BPlusTreeNode leaf = findLeaf(key);

        insertIntoLeaf(leaf, key);

        // Split leaf if it overflows
        if (leaf.keys.size() > order - 1) {
            splitLeaf(leaf);
        }
    }

    // Insert key into a leaf in sorted order
    private void insertIntoLeaf(
            BPlusTreeNode leaf, int key
    ) {
        int pos = Collections.binarySearch(
                leaf.keys, key
        );

        if (pos < 0) {
            pos = -(pos + 1);
        }

        leaf.keys.add(pos, key);
    }

    // Split a leaf node
    private void splitLeaf(BPlusTreeNode leaf) {
        int mid = (order + 1) / 2;

        BPlusTreeNode newLeaf =
                new BPlusTreeNode(true);

        // Move half the keys to the new leaf
        newLeaf.keys.addAll(
                leaf.keys.subList(
                        mid, leaf.keys.size()
                )
        );

        leaf.keys.subList(
                mid, leaf.keys.size()
        ).clear();

        // Maintain linked leaf nodes
        newLeaf.next = leaf.next;
        leaf.next = newLeaf;

        // If root is split, create a new root
        if (leaf == root) {
            BPlusTreeNode newRoot =
                    new BPlusTreeNode(false);

            newRoot.keys.add(
                    newLeaf.keys.get(0)
            );

            newRoot.children.add(leaf);
            newRoot.children.add(newLeaf);

            root = newRoot;
        } else {
            insertIntoParent(
                    leaf,
                    newLeaf,
                    newLeaf.keys.get(0)
            );
        }
    }

    // Insert a new child into the parent
    private void insertIntoParent(
            BPlusTreeNode left,
            BPlusTreeNode right,
            int key
    ) {
        BPlusTreeNode parent =
                findParent(root, left);

        if (parent == null) {
            throw new RuntimeException(
                    "Parent node not found"
            );
        }

        int pos = Collections.binarySearch(
                parent.keys, key
        );

        if (pos < 0) {
            pos = -(pos + 1);
        }

        parent.keys.add(pos, key);
        parent.children.add(pos + 1, right);

        // Split internal node if necessary
        if (parent.keys.size() > order - 1) {
            splitInternal(parent);
        }
    }

    // Split an internal node
    private void splitInternal(
            BPlusTreeNode internal
    ) {
        int mid = (order + 1) / 2;

        int promotedKey = internal.keys.get(mid);

        BPlusTreeNode newInternal =
                new BPlusTreeNode(false);

        // Move keys after the promoted key
        newInternal.keys.addAll(
                internal.keys.subList(
                        mid + 1,
                        internal.keys.size()
                )
        );

        internal.keys.subList(
                mid,
                internal.keys.size()
        ).clear();

        // Move corresponding children
        newInternal.children.addAll(
                internal.children.subList(
                        mid + 1,
                        internal.children.size()
                )
        );

        internal.children.subList(
                mid + 1,
                internal.children.size()
        ).clear();

        // If root is split, create a new root
        if (internal == root) {
            BPlusTreeNode newRoot =
                    new BPlusTreeNode(false);

            newRoot.keys.add(promotedKey);
            newRoot.children.add(internal);
            newRoot.children.add(newInternal);

            root = newRoot;
        } else {
            insertIntoParent(
                    internal,
                    newInternal,
                    promotedKey
            );
        }
    }

    // Find the parent of a node
    private BPlusTreeNode findParent(
            BPlusTreeNode current,
            BPlusTreeNode target
    ) {
        if (current.isLeaf ||
                current.children.isEmpty()) {
            return null;
        }

        for (BPlusTreeNode child :
                current.children) {

            if (child == target) {
                return current;
            }

            BPlusTreeNode parent =
                    findParent(child, target);

            if (parent != null) {
                return parent;
            }
        }

        return null;
    }

    // Search for a key
    public boolean search(int key) {
        BPlusTreeNode leaf = findLeaf(key);

        int pos = Collections.binarySearch(
                leaf.keys, key
        );

        return pos >= 0;
    }

    // Display the tree
    public void printTree() {
        printNode(root, 0);
    }

    private void printNode(
            BPlusTreeNode node,
            int level
    ) {
        System.out.println(
                "Level " + level + ": " + node.keys
        );

        if (!node.isLeaf) {
            for (BPlusTreeNode child :
                    node.children) {
                printNode(child, level + 1);
            }
        }
    }

    // Main class
    void main(){
            BPlusTree tree = new BPlusTree(3);

            // Insert keys
            tree.insert(10);
            tree.insert(20);
            tree.insert(30);
            tree.insert(40);
            tree.insert(50);
            tree.insert(60);

            System.out.println(
                    "Tree after insertion:"
            );

            tree.printTree();

            // Search for keys
            System.out.println(
                    "Search for 30: " +
                            tree.search(30)
            );

            System.out.println(
                    "Search for 25: " +
                            tree.search(25)
            );
        }
}

