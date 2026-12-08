package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.util;

import java.util.NoSuchElementException;

// LoginRecordService uses it to keep the latest login attempts (newest on top).
public class LinkedStack<T> {

    private static class Node<T> {
        final T value;
        final Node<T> below;

        Node(T value, Node<T> below) {
            this.value = value;
            this.below = below;
        }
    }

    private Node<T> top;
    private int size;

    public void push(T value) {
        top = new Node<>(value, top);
        size++;
    }

    public T pop() {
        if (top == null) throw new NoSuchElementException("Stack is empty");
        T value = top.value;
        top = top.below;
        size--;
        return value;
    }

    public T peek() {
        if (top == null) throw new NoSuchElementException("Stack is empty");
        return top.value;
    }

    public boolean isEmpty() { return top == null; }

    public int size() { return size; }

    public void clear() {
        top = null;
        size = 0;
    }
}