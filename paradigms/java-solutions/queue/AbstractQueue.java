package queue;

import java.util.Objects;

public abstract class AbstractQueue<T> implements Queue<T> {
    protected int size;

    protected abstract void enqueueImpl(T element);
    protected abstract void dequeueImpl();
    protected abstract void clearImpl();
    protected abstract T[] toArray();
    public abstract T get(int index);
    public abstract void set(int index, T element);

    @Override
    public void enqueue(T element) {
        Objects.requireNonNull(element);
        enqueueImpl(element);
        size++;
    }

    @Override
    public T dequeue() {
        T result = element();
        dequeueImpl();
        size--;
        return result;
    }

    @Override
    public abstract T element();

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public void clear() {
        clearImpl();
        size = 0;
    }

    public String toStr() {
        StringBuilder sb = new StringBuilder("[");
        T[] elements = toArray();
        for (int i = 0; i < elements.length; i++) {
            sb.append(elements[i]);
            if (i < elements.length - 1) {
                sb.append(", ");
            }
        }
        sb.append("]");
        return sb.toString();
    }

    @Override
    public String toString() {
        return toStr();
    }
}
