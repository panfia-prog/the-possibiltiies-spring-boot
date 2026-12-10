package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.algorithm;

// Merge Sort Algorithm
// Hand-written merge sort.
// Splits the data then sorta and merges the data
// Data Structures Used: ArrayDeque, ArrayList

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;

public class MergeSorter {

    //public method being called
    //takes a list of any type and a comparator
    public <T> List<T> sort(List<T> items, Comparator<? super T> comparator) {
        if (items == null || items.isEmpty()) { //null or empty check
            return new ArrayList<>();
        }

        //base case, returns the sorted list
        if (items.size() == 1) {
            return new ArrayList<>(items);
        }

        //prevents null exception if comparator is null
        Comparator<? super T> effectiveComparator = comparator != null ? comparator : (a, b) -> 0;

        Deque<List<T>> sortq = new ArrayDeque<>();
        split(items, sortq);
        return mergeQueue(sortq, effectiveComparator);
    }

    private <T> void split(List<T> list, Deque<List<T>> sortq) {
        //base case
        if (list.size() <= 1) {
            sortq.addLast(new ArrayList<>(list));
            return;
        }

        //splitting into two halves
        int halvesSize = list.size() / 2;
        int leftHalf = (list.size() % 2 == 0) ? halvesSize : halvesSize + 1;

        List<T> left = new ArrayList<>(list.subList(0, leftHalf));
        List<T> right = new ArrayList<>(list.subList(leftHalf, list.size()));

        //further splitting the halves
        split(left, sortq);
        split(right, sortq);
    }

    private <T> List<T> mergeQueue(Deque<List<T>> sortq, Comparator<? super T> comparator) {
        while (sortq.size() > 1) {
            List<T> temp1 = sortq.poll();
            List<T> temp2 = sortq.poll();
            List<T> merged = new ArrayList<>(temp1.size() + temp2.size());

            int i = 0, j = 0;
            while (i < temp1.size() && j < temp2.size()) {
                if (comparator.compare(temp1.get(i), temp2.get(j)) <= 0) {
                    merged.add(temp1.get(i++));
                } else {
                    merged.add(temp2.get(j++));
                }
            }
            while (i < temp1.size()) {
                merged.add(temp1.get(i++));
            }
            while (j < temp2.size()) {
                merged.add(temp2.get(j++));
            }

            sortq.addLast(merged);
        }

        List<T> result = sortq.poll();
        return result != null ? result : new ArrayList<>();
    }
}
