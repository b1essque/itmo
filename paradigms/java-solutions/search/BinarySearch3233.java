package search;

public class BinarySearch3233 {
    public static void main(String[] args) {
        // Pre: args.length > 0 && n = args[0] && (forall i in [1, args.length) : args[i + 1] <= args[i])
        // Post: min(i : numbers[i] <= n) || if no such index -(index + 1)
        int n = Integer.parseInt(args[0]);

        int[] numbers = new int[args.length - 1];
        for (int i = 1; i < args.length; i++) {
            numbers[i - 1] = Integer.parseInt(args[i]);
        }

        int resultIterSearch = binarySearchIterative(numbers, n, 0, numbers.length);
        int resultRecurSearch = binarySearchRecursive(numbers, n, 0, numbers.length);

        if (resultRecurSearch == resultIterSearch) {
            System.out.println(resultIterSearch);
        }
    }

    // :NOTE: l и r  не согласованы с R
    // Pre: args.length > 0 && n = args[0] &&
    //      (forall i in [1, args.length) : args[i + 1] <= args[i])
    //      0 <= left <= right <= arr.length
    // Post: min(0 <= i <= n : arr[i] <= x) || -(left + 1) if no such index
    static int binarySearchIterative(int[] arr, int x, int left, int right) {
        // forall i=0...n-1 arr[i] <= arr[i - 1]
        // Inv: 0 <= left <= right <= arr.length &&
        // (forall i in [0, left): arr[i] > x) &&
        // (forall j in [right, arr.length): arr[j] <= x)
        while (left < right) {
            // size = right - left
            // 0 <= left < right <= arr.length && left < right
            int mid = left + (right - left) / 2;
            // (right - left) >= 0 -> mid >= left
            // (right - left) / 2 <= right - left
            // left + (right - left) = right -> left + (right - left) / 2 <= right
            // left <= mid <= right

            // Inv && arr[mid] == x
            if (arr[mid] == x) {
                while (mid > left && arr[mid - 1] == x) {
                    mid--;
                }
                return mid;
            }

            // Inv && arr[mid] < x -> [left, mid] &&
            // arr[mid] >= x -> [mid + 1, right]
            if (arr[mid] < x) {
                // size_n = mid - left
                // size_n = (right - left) / 2
                right = mid;
            } else {
                // size_n = right - (mid + 1)
                // size_n = right - (left + (right - left) / 2 + 1) = (right - left) / 2 - 1
                // size_n <= (right - left) / 2
                // size_0 = right_0 - left_0
                // size_k <= size_0 / 2^k
                // size_0 / 2^k < 1
                left = mid + 1;
            }
        }
        return -(left + 1);
        // -(left + 1) if no such index
    }

    // Pre: args.length != 0 && n = args[0] &&
    //      (forall i in [1, args.length) : args[i + 1] <= args[i]) &&
    //      0 <= left <= right <= arr.length
    // Post: min(0 <= i <= n : arr[i] <= x) || -(left + 1) if no such index
    static int binarySearchRecursive(int[] arr, int x, int left, int right) {
        // forall i=0...n-1 arr[i] <= arr[i - 1]
        // && 0 <= left <= right <= arr.length
        int mid = left + (right - left) / 2;
        // (right - left) >= 0 -> mid >= left
        // (right - left) / 2 <= right - left
        // left + (right - left) = right -> left + (right - left) / 2 <= right
        // left <= mid <= right

        if (left >= right) {
            return -(left + 1);
        }

        // Inv && arr[mid] == x
        if (arr[mid] == x) {
            while (mid > left && arr[mid - 1] == x) {
                mid--;
            }
            return mid;
        }

        // 0 <= left <= mid <= right <= arr.length
        if (arr[mid] <= x) {
            // arr[mid] <= x
            // size_0 = mid - left = (right - left) / 2
            return binarySearchRecursive(arr, x, left, mid);
        } else {
            // arr[mid] > x
            // size_0 = right - (mid + 1) = right - (left + (right - left) / 2 + 1) = (right - left) / 2 - 1
            // size_0 <= (right - left) / 2
            return binarySearchRecursive(arr, x, mid + 1, right);
        }
    }
}
