class AllocateBooks {

    /*
    Problem Statement:
    Given an array of integers where each element represents the number of pages in a book 
    // and an integer 'students' representing the number of students, the task is to allocate books to students such that
    // the maximum number of pages assigned to a student is minimized. Each student must be assigned at least one book,
    // each book can only be assigned to one student.
    // The goal is to find the minimum number of pages that can be allocated to the student who gets the most pages.
    // Minimize the maximum number of pages assigned to a student.

    Intuition to Solve the Problem:
    1. The problem can be solved using a binary search on answer approach on the possible values of the maximum number of pages.
    2. The minimum possible value for the maximum number of pages is the maximum number of pages in a single book (since each student must get at least one book).
    3. The maximum possible value for the maximum number of pages is the sum of all pages (if only one student gets all the books).
    4. Use binary search to find the optimal value between these two extremes.
    5. For each mid value in the binary search, check if it is possible to allocate books such that no student gets more than 'mid' pages using a helper function 'isValid'.
    6. If it is possible, try for a smaller value by adjusting the end of the search range.
    7. If it is not possible, try for a larger value by adjusting the start of the search range.
    8. The result will be the minimum value of the maximum number of pages that can be allocated to a student.
    */
    public static void main(String[] args) {
        int[] arr = new int[]{12, 34, 67, 90}; // Initialize the array
        int students = 2;
        int minPages = allocateMinNoOfPages(arr, students);
        System.out.println("Minimum number of pages: " + minPages);
    }

    private static int allocateMinNoOfPages(int[] arr, int students) {
        int start = 0; // Initialize start to 0
        int end = 0; // Initialize end to 0
        for (int i = 0; i < arr.length; i++) {
            if (arr[i] > start) {
                start = arr[i]; // Find the maximum element in the array
            }
            end += arr[i]; // Calculate the sum of all elements in the array
        }
        int result = start; // Initialize result to start
        while (start <= end) {
            int mid = start + (end - start) / 2; // Calculate mid
            if (isValid(arr, mid, students)) {
                result = mid; // Update result to mid if valid
                end = mid - 1; // Try for a smaller value in the left half
            } else {
                start = mid + 1; // Try for a larger value in the right half
            }
        }
        return result; // Return the minimum number of pages
    }

    private static boolean isValid(int[] arr, int mid, int students) {
        int studentCount = 1; // Initialize student count
        int sum = 0; // Initialize sum of pages
        for (int i = 0; i < arr.length; i++) {
            sum += arr[i]; // Add pages to sum
            if (sum > mid) { // If sum exceeds mid, allocate to next student
                studentCount++; // Increment student count
                if (studentCount > students) {
                    return false; // Return false if student count exceeds given students
                }
                sum = arr[i]; // Reset sum to current book pages
            }
        }
        return true; // Return true if allocation is possible
    }
}