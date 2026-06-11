package queue;

import java.util.Objects;

// Model: a[1]...a[n]
// Inv: n >= 0 && forall i=1..n: a[i] != null
// Let: immutable(n): forall i=1..n: a'[i] = a[i]
public class ArrayQueueADT<T> {
    private static final int SIZE = 5;
    private int size = 0;
    private int head = 0;
    private T[] elements;

    public ArrayQueueADT() {
        elements = createArray(SIZE);
    }

    public static <T> ArrayQueueADT<T> create() {
        return new ArrayQueueADT<>();
    }

    // Pre: element != null
    // Post: n' = n + 1 && a'[n'] = element && immutable(n)
    public static <T> void enqueue(ArrayQueueADT<T> queue, T element) {
        Objects.requireNonNull(element);
        ensureCapacity(queue, queue.size + 1);
        queue.elements[(queue.head + queue.size) % queue.elements.length] = element;
        queue.size++;
    }

    // Pre: n > 0
    // Post: R = a[1] && n' = n && immutable(n)
    public static <T> T element(ArrayQueueADT<T> queue) {
        assert queue.size > 0;
        return queue.elements[queue.head];
    }

    // Pre: n > 0
    // Post: R = a[1] && n' = n - 1 &&
    //       forall i=1..n-1: a'[i] = a[i+1]
    public static <T> T dequeue(ArrayQueueADT<T> queue) {
        assert queue.size > 0;
        T result = queue.elements[queue.head];
        queue.elements[queue.head] = null;
        queue.head = (queue.head + 1) % queue.elements.length;
        queue.size--;
        return result;
    }

    // Pre: index >= 0 && index < size
    // Post: R = a[index + 1] && immutable(n)
    public static <T> T get(ArrayQueueADT<T> queue, int index) {
        assert index >= 0 && index < queue.size;
        return queue.elements[(queue.head + queue.size - 1 - index) % queue.elements.length];
    }

    // Pre: index >= 0 && index < size && element != null
    // Post: a'[index + 1] = element &&
    //       forall i=1..n, i != index + 1: a'[i] = a[i]
    public static <T> void set(ArrayQueueADT<T> queue, int index, T element) {
        Objects.requireNonNull(element);
        assert index >= 0 && index < queue.size;
        queue.elements[(queue.head + queue.size - 1 - index) % queue.elements.length] = element;
    }

    // Pre: true
    // Post: R = n && n' = n && immutable(n)
    public static <T> int size(ArrayQueueADT<T> queue) {
        return queue.size;
    }

    // Pre: true
    // Post: R = (n = 0) && n' = n && immutable(n)
    public static <T> boolean isEmpty(ArrayQueueADT<T> queue) {
        return queue.size == 0;
    }

    // Pre: true
    // Post: n' = 0
    public static <T> void clear(ArrayQueueADT<T> queue) {
        queue.elements = createArray(SIZE);
        queue.size = 0;
        queue.head = 0;
    }

    // Pre: true
    // Post: n' = n && immutable(n)
    private static <T> void ensureCapacity(ArrayQueueADT<T> queue, int capacity) {
        if (capacity > queue.elements.length) {
            T[] newArray = createArray(2 * queue.elements.length);
            for (int i = 0; i < queue.size; i++) {
                newArray[i] = queue.elements[(queue.head + i) % queue.elements.length];
            }
            queue.elements = newArray;
            queue.head = 0;
        }
    }

    // Pre: true
    // Post: R = [a[1], a[2], ..., a[n]] && immutable(n)
    public static <T> T[] toArray(ArrayQueueADT<T> queue) {
        T[] arr = createArray(queue.size);
        for (int i = 0; i < queue.size; i++) {
            arr[i] = queue.elements[(queue.head + i) % queue.elements.length];
        }
        return arr;
    }

    // Pre: true
    // Post: R = [a[1], a[2], ..., a[n]] && immutable(n)
    public static <T> String toStr(ArrayQueueADT<T> queue) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < queue.size; i++) {
            sb.append(queue.elements[(i + queue.head) % queue.elements.length]);
            if (i != queue.size - 1) {
                sb.append(", ");
            }
        }
        return sb.append("]").toString();
    }

    @SuppressWarnings("unchecked")
    private static <T> T[] createArray(int size) {
        return (T[]) new Object[size];
    }
}
