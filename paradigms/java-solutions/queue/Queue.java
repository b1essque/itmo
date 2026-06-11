package queue;

// Model: a[1]...a[n]
// Inv: n >= 0 && forall i=1..n: a[i] != null
// Let: immutable(n): forall i=1..n: a'[i] = a[i]
public interface Queue<T> {
    // Pred: element != null
    // Post: n' = n + 1 && a'[n'] = element && immutable(n)
    void enqueue(T element);

    // Pre: n > 0
    // Post: R = a[1] && n' = n && immutable(n)
    T element();

    // Pre: n > 0
    // Post: R = a[1] && n' = n - 1 &&
    //       forall i=1..n-1: a'[i] = a[i+1]
    T dequeue();

    // Pred: true
    // Post: R = n && n' = n && immutable(n)
    int size();

    // Pred: true
    // Post: R = (n = 0) && n' == n && immutable(n)
    boolean isEmpty();

    // Pre: true
    // Post: n' = 0
    void clear();
}
