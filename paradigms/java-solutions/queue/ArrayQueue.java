package queue;

import java.util.Objects;

// Model: a[1]...a[n]
// Inv: n >= 0 && forall i=1..n: a[i] != null
// Let: immutable(n): forall i=1..n: a'[i] = a[i]
public class ArrayQueue<T> extends AbstractQueue<T> {
    private static final int SIZE = 5;
    private int head = 0;
    private T[] elements;

    public ArrayQueue() {
        elements = createArray(SIZE);
    }

    // Pre: element != null
    // Post: n' = n + 1 && a'[n'] = element && immutable(n)
    @Override
    protected void enqueueImpl(T element) {
        ensureCapacity(size + 1);
        elements[(head + size) % elements.length] = element;
    }

    // Pre: n > 0
    // Post: R = a[1] && n' = n && immutable(n)
    @Override
    public T element() {
        return elements[head];
    }

    // Pre: n > 0
    // Post: R = a[1] && n' = n - 1 &&
    //       forall i=1..n-1: a'[i] = a[i+1]
    @Override
    protected void dequeueImpl() {
        elements[head] = null;
        head = (head + 1) % elements.length;
    }

    // Pre: index >= 0 && index < size
    // Post: R = a[index + 1] && immutable(n)
    public T get(int index) {
        assert index >= 0 && index < size;
        // :NOTE: вычисление индекса можно вынести
        return elements[(head + size - 1 - index) % elements.length];
    }

    // Pre: index >= 0 && index < size && element != null
    // Post: a'[index + 1] = element &&
    //       forall i=1..n, i != index + 1: a'[i] = a[i]
    public void set(int index, T element) {
        Objects.requireNonNull(element);
        assert index >= 0 && index < size;
        elements[(head + size - 1 - index) % elements.length] = element;
    }

    // Pre: true
    // Post: n' = 0
    @Override
    protected void clearImpl() {
        elements = createArray(SIZE);
        head = 0;
    }

    // Pre: true
    // Post: n' = n && immutable(n)
    private void ensureCapacity(int capacity) {
        if (capacity > elements.length) {
            T[] newArray =  createArray(2 * elements.length);
            // :NOTE: system arraycopy/... (не руками)
            for (int i = 0; i < size; i++) {
                newArray[i] = elements[(head + i) % elements.length];
            }
            elements = newArray;
            head = 0;
        }
    }

    // Pre: true
    // Post: R = [a[1], a[2], ..., a[n]] && immutable(n)
    @Override
    protected T[] toArray() {
        T[] arr = createArray(size);
        // :NOTE: system arraycopy/... (не руками)
        for (int i = 0; i < size; i++) {
            arr[i] = elements[(head + i) % elements.length];
        }
        return arr;
    }

    @SuppressWarnings("unchecked")
    private static <T> T[] createArray(int size) {
        return (T[]) new Object[size];
    }
}
