import java.util.Arrays;

class IntList {
    private int size = 0;
    private int[] indices = new int[1];
    private Position[] positions = new Position[1];

    public void add(int index) {
        if (size == indices.length) {
            indices = Arrays.copyOf(indices, indices.length * 2);
        }
        indices[size] = index;
        size++;
    }

    public void add(Position position) {
        if (size == positions.length) {
            positions = Arrays.copyOf(positions, positions.length * 2);
        }
        positions[size - 1] = position;
    }

    public int[] getIndices() {
        return Arrays.copyOf(indices, size);
    }

    public Position[] getPositions() {
        return Arrays.copyOf(positions, size);
    }

    public int size() {
        return size;
    }
}
