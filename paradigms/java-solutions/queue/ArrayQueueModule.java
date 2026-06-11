package queue;

import java.util.Objects;
import java.util.Arrays;

// Model: a[1]...a[n]
// Inv: n >= 0 && forall i=1..n: a[i] != null
// Let: immutable(n): forall i=1..n: a'[i] = a[i]
public class ArrayQueueModule {
    private static final int SIZE = 5;
    private static int size = 0;
    private static int head = 0;
    private static Object[] elements = new Object[SIZE];

    // Pre: element != null
    // Post: n' = n + 1 && a'[n'] = element && immutable(n)
    public static void enqueue(Object element) {
        Objects.requireNonNull(element);
        ensureCapacity(size + 1);
        elements[(head + size) % elements.length] = element;
        size++;
    }

    // Pre: n > 0
    // Post: R = a[1] && n' = n && immutable(n)
    public static Object element() {
        assert size > 0;
        return elements[head];
    }

    // Pre: n > 0
    // Post: R = a[1] && n' = n - 1 &&
    //       forall i=1..n-1: a'[i] = a[i+1]
    public static Object dequeue() {
        assert size > 0;
        Object result = elements[head];
        elements[head] = null;
        head = (head + 1) % elements.length;
        size--;
        return result;
    }

    // Pre: index >= 0 && index < size
    // Post: R = a[index + 1] && immutable(n)
    public static Object get(int index) {
        assert index >= 0 && index < size;
        return elements[(head + size - 1 - index) % elements.length];
    }

    // Pre: index >= 0 && index < size && element != null
    // Post: a'[index + 1] = element &&
    //       forall i=1..n, i != index + 1: a'[i] = a[i]
    public static void set(int index, Object element) {
        assert index >= 0 && index < size;
        elements[(head + size - 1 - index) % elements.length] = element;
    }

    // Pre: true
    // Post: R = n && n' = n && immutable(n)
    public static int size() {
        return size;
    }

    // Pre: true
    // Post: R = (n = 0) && n' = n && immutable(n)
    public static boolean isEmpty() {
        return size == 0;
    }

    // Pre: true
    // Post: n' = 0
    public static void clear() {
        elements = new Object[SIZE];
        size = 0;
        head = 0;
    }

    // Pre: true
    // Post: n' = n && immutable(n)
    private static void ensureCapacity(int capacity) {
        if (capacity > elements.length) {
            elements = Arrays.copyOf(toArray(), 2 * elements.length);
            head = 0;
        }
    }

    // Pre: true
    // Post: R = [a[1], a[2], ..., a[n]] && immutable(n)
    public static Object[] toArray() {
        Object[] arr = new Object[size];
        for (int i = 0; i < size; i++) {
            arr[i] = elements[(head + i) % elements.length];
        }
        return arr;
    }

    // Pre: true
    // Post: R = [a[1], a[2], ..., a[n]] && immutable(n)
    public static String toStr() {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < size; i++) {
            sb.append(elements[(i + head) % elements.length]);
            if (i != size - 1) {
                sb.append(", ");
            }
        }
        return sb.append("]").toString();
    }
}
