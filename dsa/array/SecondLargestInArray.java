class SecondLargestInArray {
    public static void main(String args[]) {
        int[] arr = {3, 4, 2, 6, 8,7};
        int secondLargestIndex = -1;
        int largestIndex = 0;

        for (int i = 1; i < arr.length; i++) {
            if (arr[i] > arr[largestIndex]) {
                secondLargestIndex = largestIndex;
                largestIndex = i;
            } else if (arr[i] < arr[largestIndex]) {
                if (secondLargestIndex == -1 || arr[i] > arr[secondLargestIndex]) {
                    secondLargestIndex = i;
                }
            }
        }

        if (secondLargestIndex != -1) {
            System.out.println("Second largest element: " + arr[secondLargestIndex]);
        } else {
            System.out.println("No second largest element found.");
        }
    }
}