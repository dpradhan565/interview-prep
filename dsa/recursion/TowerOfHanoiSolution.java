class TowerOfHanoiSolution {

    public static void main(String[] args) {
        int n = 3; // Number of disks
        towerOfHanoi(n, "Source", "Destination", "Helper"); // Call the towerOfHanoi function
    }

    // Recursive function to solve Tower of Hanoi puzzle
    private static void towerOfHanoi(int n, String source, String destination, String helper) {
        if (n == 1) { // Base case: only one disk to move
            System.out.println("Move " + n + " from " + source + " to " + destination);
            return;
        }

        // Move n-1 disks from source to helper, using destination as auxiliary
        towerOfHanoi(n - 1, source, helper, destination);
        // Move the nth disk from source to destination
        System.out.println("Move " + n + " from " + source + " to " + destination);
        // Move the n-1 disks from helper to destination, using source as auxiliary
        towerOfHanoi(n - 1, helper, destination, source);
    }
}
