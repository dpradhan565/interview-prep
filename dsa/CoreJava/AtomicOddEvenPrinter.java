import java.util.concurrent.atomic.AtomicInteger;

public class AtomicOddEvenPrinter {

    private static final int LIMIT = 20;
    private static final AtomicInteger counter = new AtomicInteger(1);

    public static void main(String[] args) {
        Runnable printOdd = () -> {
            while (true) {
                int current = counter.get();
                if (current > LIMIT) break;
                if (current % 2 == 1) {
                    System.out.println(Thread.currentThread().getName() + " - Odd: " + current);
                    counter.incrementAndGet();
                }
            }
        };

        Runnable printEven = () -> {
            while (true) {
                int current = counter.get();
                if (current > LIMIT) break;
                if (current % 2 == 0) {
                    System.out.println(Thread.currentThread().getName() + " - Even: " + current);
                    counter.incrementAndGet();
                }
            }
        };

        Thread oddThread = new Thread(printOdd, "OddThread");
        Thread evenThread = new Thread(printEven, "EvenThread");

        oddThread.start();
        evenThread.start();
    }
}