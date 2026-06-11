package queue;

import java.util.Objects;

// Model: a[1]...a[n]
// Inv: n >= 0 && forall i=1..n: a[i] != null
// Let: immutable(n): forall i=1..n: a'[i] = a[i]
public class LinkedQueue<T> extends AbstractQueue<T> {
    private static class Node<T> {
        T element;
        Node<T> next;

        Node(T value) {
            this.element = value;
            this.next = null;
        }
    }

    private Node<T> head = null;
    private Node<T> tail = null;

    // Pre: element != null
    // Post: n' = n + 1 && a'[n'] = element && immutable(n)
    @Override
    protected void enqueueImpl(T element) {
        Node<T> newNode = new Node<>(element);
        if (isEmpty()) {
            head = tail = newNode;
        } else {
            tail.next = newNode;
            tail = newNode;
        }
    }

    // Pre: index >= 0 && index < size
    // Post: R = a[index + 1] && immutable(n)
    @Override
    public T get(int index) {
        assert index >= 0 && index < size;
        Node<T> current = head;
        for (int i = 0; i < index; i++) {
            current = current.next;
        }
        return current.element;
    }

    // Pre: index >= 0 && index < size && element != null
    // Post: a'[index + 1] = element &&
    //       forall i=1..n, i != index + 1: a'[i] = a[i]
    @Override
    public void set(int index, T element) {
        Objects.requireNonNull(element);
        assert index >= 0 && index < size;
        Node<T> current = head;
        for (int i = 0; i < index; i++) {
            current = current.next;
        }
        current.element = element;
    }

    // Pre: n > 0
    // Post: R = a[1] && n' = n && immutable(n)
    @Override
    public T element() {
        return head.element;
    }

    // Pre: n > 0
    // Post: R = a[1] && n' = n - 1 &&
    //       forall i=1..n-1: a'[i] = a[i+1]
    @Override
    protected void dequeueImpl() {
        head = head.next;
        if (head == null) {
            tail = null;
        }
    }

    // Pre: true
    // Post: n' = 0
    @Override
    protected void clearImpl() {
        head = null;
        tail = null;
    }

    // Pre: true
    // Post: R = [a[1], a[2], ..., a[n]] && immutable(n)
    @Override
    protected T[] toArray() {
        T[] arr = createArray(size);
        Node<T> current = head;
        for (int i = 0; i < size; i++) {
            arr[i] = current.element;
            current = current.next;
        }
        return arr;
    }

    @SuppressWarnings("unchecked")
    private static <T> T[] createArray(int size) {
        return (T[]) new Object[size];
    }
}
