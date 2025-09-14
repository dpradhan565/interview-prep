class MultiThreadedOddEven {

    volatile static int counter = 1;
    final int limit = 20;

    public synchronized void printOdd() {
        while (counter <= limit) {
            if (counter % 2 == 1) {
                System.out.println(Thread.currentThread().getName() + " - Odd Number: " + counter);
                counter++;
                notify();
            } else {
                try {
                    wait();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }
    }

    public synchronized void printEven() {
        while (counter <= limit) {
            if (counter % 2 == 0) {
                System.out.println(Thread.currentThread().getName() + " - Even Number: " + counter);
                counter++;
                notify();
            } else {
                try {
                    wait();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }
    }

    public static void main(String[] args) {
        MultiThreadedOddEven printer = new MultiThreadedOddEven();

        Thread oddThread = new Thread(() -> printer.printOdd(), "OddThread");
        Thread evenThread = new Thread(() -> printer.printEven(), "EvenThread");

        oddThread.start();
        evenThread.start();
    }
}
// This code demonstrates a simple example of using synchronized methods and wait/notify to print odd and even numbers in order.
// The Printer class has two synchronized methods: printOdd and printEven.