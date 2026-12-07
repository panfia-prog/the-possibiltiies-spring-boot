package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.database;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.function.Function;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Paper;


// B+ Tree
public class BPlusTree<K extends Comparable<K>> {
    private static class IndexedPaper<K extends Comparable<K>> {
        final K key;
        final Paper paper;

        IndexedPaper(K key, Paper paper) {
            this.key = key;
            this.paper = paper;
        }
    }

    // B+ Tree Node
    public class BPlusTreeNode {
        //checks if the node is a leaf
        boolean isLeaf;

        //internal nodes, the pointers to the leaves
        List<K> keys;
        //the actual leaves which is why its a BPlusTreeNode
        List<BPlusTreeNode> children;
        List<IndexedPaper<K>> records;

        // Link to the next leaf node
        BPlusTreeNode next;

        public BPlusTreeNode(boolean isLeaf) {
            this.isLeaf = isLeaf;
            this.keys = new ArrayList<>();
            this.children = new ArrayList<>();
            this.records = new ArrayList<>();
            this.next = null;
        }
    }

    //initialize the root
    private BPlusTreeNode root;

    // Maximum number of children per internal node (or m)
    // hard coding it to be 6
    private final int order = 6;

    // Extracts a single comparison parameter from a Paper
    private final Function<Paper, K> keyExtractor;

    // Extracts multiple comparison parameters from a Paper
    private final Function<Paper, List<K>> multiKeyExtractor;

    //max keys = order - 1
    private int maxKeys() {
        return order - 1;
    }

    // min keys = maxkeys/2
    private int minKeys() {
        return (int) Math.ceil(maxKeys() / 2.0);
    }

    public BPlusTree(Function<Paper, K> keyExtractor) {
        //create the root upon instantiation
        this.keyExtractor = keyExtractor;
        this.multiKeyExtractor = null;
        root = new BPlusTreeNode(true);
    }

    public BPlusTree(Function<Paper, List<K>> multiKeyExtractor, boolean multiKeyMode) {
        //create the root upon instantiation
        this.keyExtractor = null;
        this.multiKeyExtractor = multiKeyExtractor;
        root = new BPlusTreeNode(true);
    }

    private K extractKey(Paper paper) {
        return keyExtractor.apply(paper);
    }

    private List<K> extractKeys(Paper paper) {
        return multiKeyExtractor.apply(paper);
    }

    private int compareEntryToKey(IndexedPaper<K> entry, K key) {
        return entry.key.compareTo(key);
    }

    private int findLeafInsertPos(List<IndexedPaper<K>> records, K key) {
        int low = 0;
        int high = records.size() - 1;
        while (low <= high) {
            int mid = (low + high) / 2;
            int cmp = compareEntryToKey(records.get(mid), key);
            if (cmp < 0) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return low;
    }

    private int findLeafExactPos(List<IndexedPaper<K>> records, K key) {
        int low = 0;
        int high = records.size() - 1;
        while (low <= high) {
            int mid = (low + high) / 2;
            int cmp = compareEntryToKey(records.get(mid), key);
            if (cmp < 0) {
                low = mid + 1;
            } else if (cmp > 0) {
                high = mid - 1;
            } else {
                return mid;
            }
        }
        return -1;
    }

    // find and return the node with leafValue
    private BPlusTreeNode findLeaf(K leafValue) {
        //set the node to root
        BPlusTreeNode node = root;

        //while the node isn't a leaf
        while (!node.isLeaf) {
            int i = 0;
            // while the size of the node's keys is greater than i AND
            // while the leafValue is greater than or equal to the ith key of the node
            while (i < node.keys.size() && leafValue.compareTo(node.keys.get(i)) >= 0) {
                i++;
            }
            //node is equal to the ith child of the node
            node = node.children.get(i);
        }

        return node;
    }


    // Insert key into a leaf in sorted order
    private void insertIntoLeaf(BPlusTreeNode leaf, IndexedPaper<K> entry) {
        K leafValue = entry.key;
        //finds position of leafValue being inserted
        // if found returns zero-based index of element
        // if not found returns the negative number calculated by -(insertion point)-1
        //  insertion point is index where key would be placed to keep list sorted
        //Collection.binarysearch(List list, T key): searches list sorted by natural order
        int pos = findLeafInsertPos(leaf.records, leafValue);

        //to the leaf, it adds the leafValue at the found position
        leaf.records.add(pos, entry);
    }

    private void deleteFromLeaf(BPlusTreeNode leaf, K leafValue) {
        //value being removed doesn't exist
        if(!exists(leafValue)){
            throw new IllegalArgumentException("Leaf value not found");
        }

        //deletes the value at the leaf's keys
        //bc it's a leaf, it doesn't have children
        int pos = findLeafExactPos(leaf.records, leafValue);
        leaf.records.remove(pos);

        // if it's the root, it can become empty
        if (leaf == root) {
            while (!root.isLeaf && root.keys.isEmpty() && root.children.size() == 1) {
                root = root.children.get(0);
            }
            return;
        }

        //rebalance
        if (leaf.records.size() < minKeys()) {
            rebalanceLeaf(leaf);
        }
    }

    private void rebalanceLeaf(BPlusTreeNode leaf) {
        BPlusTreeNode parent = findParent(root, leaf);
        //null check
        if (parent == null) {
            return;
        }

        int childIdx = parent.children.indexOf(leaf);
        //doesn't exist check
        if (childIdx == -1) {
            return;
        }

        BPlusTreeNode left = (childIdx > 0) ? parent.children.get(childIdx - 1) : null;
        BPlusTreeNode right = (childIdx < parent.children.size() - 1) ? parent.children.get(childIdx + 1) : null;

        // try borrowing from left sibling
        if (left != null && left.records.size() > minKeys()) {
            IndexedPaper<K> borrowedEntry = left.records.removeLast();
            leaf.records.addFirst(borrowedEntry);
            // Separator between left (childIdx - 1) and leaf (childIdx) is parent.keys.get(childIdx - 1)
            parent.keys.set(childIdx - 1, leaf.records.getFirst().key);
            return;
        }

        // try borrowing from right sibling
        if (right != null && right.records.size() > minKeys()) {
            IndexedPaper<K> borrowedEntry = right.records.removeFirst();
            leaf.records.addLast(borrowedEntry);
            // Separator between leaf (childIdx) and right (childIdx + 1) is parent.keys.get(childIdx)
            parent.keys.set(childIdx, right.records.getFirst().key);
            return;
        }

        // otherwise merge with sibling and update parent
        if (left != null) {
            // merge leaf into left sibling
            left.records.addAll(leaf.records);
            //maintain nodes
            left.next = leaf.next;

            parent.keys.remove(childIdx - 1);
            parent.children.remove(childIdx);
            handleInternalUnderflow(parent);
        } else if (right != null) {
            // merge right sibling into leaf
            leaf.records.addAll(right.records);
            // If your leaf nodes have next/prev pointers, update them here, e.g.:
            leaf.next = right.next;

            parent.keys.remove(childIdx);
            parent.children.remove(childIdx + 1);
            handleInternalUnderflow(parent);
        }
    }

    private void handleInternalUnderflow(BPlusTreeNode node) {
        // if root lost all keys, promote its sole remaining child
        if (node == root) {
            if (node.keys.isEmpty() && !node.children.isEmpty()) {
                root = node.children.get(0);
            }
            return;
        }

        //meets b+tree requirements
        if (node.keys.size() >= minKeys()) {
            return;
        }

        BPlusTreeNode parent = findParent(root, node);
        //null check
        if (parent == null) {
            return;
        }

        int childIdx = parent.children.indexOf(node);
        //index exists check
        if (childIdx == -1) {
            return;
        }

        BPlusTreeNode left = (childIdx > 0) ? parent.children.get(childIdx - 1) : null;
        BPlusTreeNode right = (childIdx < parent.children.size() - 1) ? parent.children.get(childIdx + 1) : null;

        // borrow from left internal sibling (rotates through parent separator)
        if (left != null && left.keys.size() > minKeys()) {
            int sepIdx = childIdx - 1;
            node.keys.addFirst(parent.keys.get(sepIdx));
            parent.keys.set(sepIdx, left.keys.removeLast());
            if (!left.children.isEmpty()) {
                node.children.addFirst(left.children.removeLast());
            }
            return;
        }

        // borrow from right internal sibling (rotates through parent separator)
        if (right != null && right.keys.size() > minKeys()) {
            int sepIdx = childIdx;
            node.keys.addLast(parent.keys.get(sepIdx));
            parent.keys.set(sepIdx, right.keys.removeFirst());
            if (!right.children.isEmpty()) {
                node.children.addLast(right.children.removeFirst());
            }
            return;
        }

        // merge internal nodes (pulls down separator key from parent)
        if (left != null) {
            int sepIdx = childIdx - 1;
            left.keys.add(parent.keys.remove(sepIdx));
            left.keys.addAll(node.keys);
            left.children.addAll(node.children);
            parent.children.remove(childIdx);
            handleInternalUnderflow(parent);
        } else if (right != null) {
            int sepIdx = childIdx;
            node.keys.add(parent.keys.remove(sepIdx));
            node.keys.addAll(right.keys);
            node.children.addAll(right.children);
            parent.children.remove(childIdx + 1);
            handleInternalUnderflow(parent);
        }
    }

    // Split a leaf node
    // this is for when a node overflows
    private void splitLeaf(BPlusTreeNode leaf) {
        int mid = (order) / 2;

        //creates a new leaf
        BPlusTreeNode newLeaf = new BPlusTreeNode(true);

        // Move half the keys to the new leaf
        // first creates a sublist from the middle to size of list in leaf keys list
        // then adds that sublist into the newLeaf
        newLeaf.records.addAll(leaf.records.subList(mid, leaf.records.size()));

        //clears the keys it just added to the newLeaf in the leaf
        leaf.records.subList(mid, leaf.records.size()).clear();

        // Maintain linked leaf nodes
        // node next to newLeaf is the node next to leaf
        newLeaf.next = leaf.next;
        // node next to leaf is now newLeaf
        leaf.next = newLeaf;

        // If root is split, create a new root
        // if the node being split was actually a root
        // typically when the tree only has one root
        // to add a new parent/routing key
        if (leaf == root) {
            //creates a new root
            BPlusTreeNode newRoot = new BPlusTreeNode(false);

            //gets the 0th key value of the newLeaf and adds it to the newRoot
            newRoot.keys.add(newLeaf.records.get(0).key);

            //sets leaf and newLeaf to be the newRoot's children
            newRoot.children.add(leaf);
            newRoot.children.add(newLeaf);

            root = newRoot;
        } else {
            //if the node was just a leaf
            //insert into parent the leaf, newLeaf, and the value of the newLeaf's 0th key
            insertIntoParent(leaf, newLeaf, newLeaf.records.get(0).key);
        }
    }

    // Find the parent of a node
    private BPlusTreeNode findParent(BPlusTreeNode current, BPlusTreeNode target) {
        //if the current node is a leaf or if it doesn't have any children
        //recursion base case
        //says that the parent isn't in this branch
        if (current.isLeaf || current.children.isEmpty()) {
            return null;
        }

        //goes through the children if current
        for (BPlusTreeNode child : current.children) {
            //if one of the children is target, then current is the parent
            if (child == target) {
                return current;
            }
            //if not, check recurse and check chlid if it has the target
            BPlusTreeNode parent = findParent(child, target);
            //if the child (now parent) returns non-null, then it is the parent
            if (parent != null) {
                return parent;
            }
            //if parent is null, it repeats until it goes through all the children
        }

        return null;
    }

    // Insert a new child into the parent
    private void insertIntoParent(BPlusTreeNode left, BPlusTreeNode right, K leafValue) {
        //first find the parent using root as current and the left node as the target
        BPlusTreeNode parent = findParent(root, left);

        //error if parent isn't found
        if (parent == null) {
            throw new RuntimeException("Parent node not found");
        }

        //finds the position of the leafValue in the parent's keys
        int pos = Collections.binarySearch(parent.keys, leafValue);
        if (pos < 0) {
            pos = -(pos + 1);
        }

        //adds the leafValue to the parent's keys at that position
        parent.keys.add(pos, leafValue);
        //adds the right node (the one with the highest value) to the children at position+1
        parent.children.add(pos + 1, right);

        // Split internal node if necessary
        // if the parent's keys are overflowing
        if (parent.keys.size() > order - 1) {
            splitInternal(parent);
        }
    }

    // Split an internal node
    private void splitInternal(BPlusTreeNode internal) {
        //find the middle
        int mid = (order) / 2;

        //promoted key is the middle key of the internal node
        K promotedKey = internal.keys.get(mid);

        BPlusTreeNode newInternal = new BPlusTreeNode(false);

        //get the keys of the internal node from the middle to the end
        //put those keys into the new internal node
        newInternal.keys.addAll(internal.keys.subList(mid + 1, internal.keys.size()));

        //remove the keys that were just added to the new internal node from the old one
        internal.keys.subList(mid, internal.keys.size()).clear();

        // Move corresponding children
        // children is a separate list so node references are being transferred the same way
        newInternal.children.addAll(internal.children.subList(mid + 1, internal.children.size())
        );

        //deleted the same way
        internal.children.subList(mid + 1, internal.children.size()).clear();

        // If root is split, create a new root
        if (internal == root) {
            //make a new root
            BPlusTreeNode newRoot = new BPlusTreeNode(false);

            //make the promoted key into the new root
            newRoot.keys.add(promotedKey);
            //make the internal nodes the children of the promoted key
            newRoot.children.add(internal);
            newRoot.children.add(newInternal);

            //set new root to root
            root = newRoot;
        } else {
            //otherwise if it isnt the root insert these into the parent
            insertIntoParent(internal, newInternal, promotedKey);
        }
    }



    /*
    PUBLIC METHODS (the ones we can interact with)
- exists(int value): checks if the value exists or not; returns boolean
- insert(int value): inserts that value into the tree; doesn't return
- delete(int value): deletes that value from the tree; doesn't return
- update (int oldValue, int newValue): updates the old value to new value; doesn't return
     */


    // checks if that value is actually in the tree
    public boolean exists(K value) {
        BPlusTreeNode leaf = findLeaf(value);

        int pos = findLeafExactPos(leaf.records, value);

        return pos >= 0;
    }

    public boolean exists(Paper paper) {
        if (multiKeyExtractor != null) {
            List<K> keys = extractKeys(paper);
            return keys != null && !keys.isEmpty() && exists(keys.get(0));
        }
        return exists(extractKey(paper));
    }

    public List<Paper> lookup(K key) {
        List<Paper> matches = new ArrayList<>();
        if (key == null) {
            return matches;
        }

        BPlusTreeNode currentLeaf = findLeaf(key);
        int pos = findLeafInsertPos(currentLeaf.records, key);

        while (currentLeaf != null) {
            for (int i = pos; i < currentLeaf.records.size(); i++) {
                IndexedPaper<K> entry = currentLeaf.records.get(i);
                int cmp = compareEntryToKey(entry, key);
                if (cmp == 0) {
                    matches.add(entry.paper);
                } else if (cmp > 0) {
                    return matches;
                }
            }
            currentLeaf = currentLeaf.next;
            pos = 0;
        }

        return matches;
    }

    private void insertWithKey(K value, Paper paper) {
        if (value == null) {
            return;
        }
        //find the leaf
        BPlusTreeNode leaf = findLeaf(value);

        //insert it into the leaf
        insertIntoLeaf(leaf, new IndexedPaper<>(value, paper));

        // Split leaf if it overflows
        // overflow check
        if (leaf.records.size() > order - 1) {
            splitLeaf(leaf);
        }
    }

    // Insert a key into the B+ Tree
    public void insert(Paper paper) {
        if (multiKeyExtractor != null) {
            List<K> values = extractKeys(paper);
            if (values != null) {
                for (K value : values) {
                    insertWithKey(value, paper);
                }
            }
            return;
        }
        insertWithKey(extractKey(paper), paper);
    }

    public void delete(K value) {
        if (!exists(value)){
            throw new RuntimeException(value + "doesn't exist in the tree");
        }
        BPlusTreeNode leaf = findLeaf(value);

        deleteFromLeaf(leaf, value);
    }

    public void delete(Paper paper) {
        if (multiKeyExtractor != null) {
            List<K> values = extractKeys(paper);
            if (values != null) {
                for (K value : values) {
                    if (value != null && exists(value)) {
                        delete(value);
                    }
                }
            }
            return;
        }
        delete(extractKey(paper));
    }

    public void update(Paper oldPaper, Paper newPaper) {
        delete(oldPaper);
        insert(newPaper);
    }

    public List<Paper> rangeAscending() {
        List<Paper> result = new ArrayList<>();
        BPlusTreeNode currentLeaf = root;
        while (currentLeaf != null && !currentLeaf.isLeaf) {
            currentLeaf = currentLeaf.children.isEmpty() ? null : currentLeaf.children.get(0);
        }

        while (currentLeaf != null) {
            for (int i = 0; i < currentLeaf.records.size(); i++) {
                IndexedPaper<K> entry = currentLeaf.records.get(i);
                result.add(entry.paper);
            }
            currentLeaf = currentLeaf.next;
        }

        return result;
    }

    public List<Paper> rangeAscending(K start, K end) {
        List<Paper> result = new ArrayList<>();
        BPlusTreeNode currentLeaf = findLeaf(start);
        BPlusTreeNode finalLeaf = findLeaf(end);

        int pos = findLeafInsertPos(currentLeaf.records, start);

        while(currentLeaf != finalLeaf){
            for(int i=pos; i<currentLeaf.records.size(); i++){
                IndexedPaper<K> entry = currentLeaf.records.get(i);
                if (compareEntryToKey(entry, end) <= 0){
                    result.add(entry.paper);
                }else{
                    return result;
                }
            }
            currentLeaf = currentLeaf.next;
            pos = 0;
        }

        for(int i=pos; i<finalLeaf.records.size(); i++){
            IndexedPaper<K> entry = finalLeaf.records.get(i);
            if (compareEntryToKey(entry, end) <= 0){
                result.add(entry.paper);
            }else{
                return result;
            }
        }

        return result;
    }

    public List<Paper> rangeDescending(K startHigh, K endLow) {
        LinkedList<Paper> invertingStack = new LinkedList<>();
        List<Paper> result = new ArrayList<>();
        List<Paper> ascending = rangeAscending(endLow, startHigh);
        for (Paper paper : ascending) {
            invertingStack.push(paper);
        }
        while(!invertingStack.isEmpty()){
            result.add(invertingStack.pop());
        }
        return result;
    }

}