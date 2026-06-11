package search;

public class BinarySearch {
    public static void main(String[] args) {
        // Pre: args.length > 0 && n = args[0] && (forall i in [1, args.length) : args[i + 1] <= args[i])
        // Post: min(i : numbers[i] <= n)
        int n = Integer.parseInt(args[0]);

        int[] numbers = new int[args.length];
        for (int i = 0; i < args.length; i++) {
            numbers[i] = Integer.parseInt(args[i]);
        }

        int resultIterSearch = binarySearchIterative(numbers, n, 0, numbers.length);
        int resultRecurSearch = binarySearchRecursive(numbers, n, 0, numbers.length);

        if (resultRecurSearch == resultIterSearch) {
            System.out.println(resultIterSearch);
        }
    }

    // Pre: args.length > 0 && n = args[0] &&
    //      (forall i in [1, args.length) : args[i + 1] <= args[i])
    //      0 <= left <= right <= arr.length
    // Post: min i : arr[i] <= x || right - 1 if no such index
    static int binarySearchIterative(int[] arr, int x, int left, int right) {
        // forall i=0...n-1 arr[i] <= arr[i - 1]
        // Inv: 0 <= left <= right <= arr.length &&
        // (forall i in [0, left): arr[i] > x) &&
        // (forall j in [right, arr.length): arr[j] <= x)
        while (right - left > 1) {
            // 0 <= left < right <= arr.length && right - left > 1
            int mid = left + (right - left) / 2;
            // (right - left) >= 0 -> mid >= left
            // (right - left) / 2 <= right - left
            // left + (right - left) = right -> (right - left) / 2 <= right
            // left <= mid <= right

            if (arr[mid] > x) {
                // arr[mid] > x
                left = mid;
                // arr[mid] > x
            } else {
                // arr[mid] <= x
                right = mid;
                // right == mid && arr[mid] <= x
            }
        }
        // 0 <= left < right <= arr.length && right - left <= 1
        return right - 1;
        // right - 1 if no such index
    }

    // Pre: args.length > 0 && n = args[0] &&
    //      (forall i in [0, args.length) : args[i + 1] <= args[i]) &&
    //      0 <= left <= right <= arr.length
    // Post: min i : arr[i] <= x || arr.length - 1 if no such index
    static int binarySearchRecursive(int[] arr, int x, int left, int right) {
        // forall i=0...n-1 arr[i] <= arr[i - 1]
        int mid = left + (right - left) / 2;
        // (right - left) >= 0 -> mid >= left
        // (right - left) / 2 <= right - left
        // left + (right - left) = right -> (right - left) / 2 <= right
        // left <= mid <= right

        if (right - left <= 1) {
            // right - left == 1 => right - 1
            return right - 1;
        }

        // arr.length > 0 && (left == 0 || arr[left - 1] > x) &&
        // (right == arr.length || arr[right] <= x) &&
        // left < mid < right
        if (arr[mid] > x) {
            // arr[mid] > x
            return binarySearchRecursive(arr, x, mid, right);
        } else {
            // arr[mid] <= x
            return binarySearchRecursive(arr, x, left, mid);
        }

    }
}
