// Lab 11 - Task 1: Introduction to Multithreading
// Two threads run concurrently:
//   Thread A (extends Thread) -> prints numbers 1 to 10
//   Thread B (implements Runnable) -> prints squares of 1 to 10

class NumberPrinter extends Thread {
    @Override
    public void run() {
        for (int i = 1; i <= 10; i++) {
            System.out.println("Thread-1 (Number): " + i);
        }
    }
}

class SquarePrinter implements Runnable {
    @Override
    public void run() {
        for (int i = 1; i <= 10; i++) {
            System.out.println("Thread-2 (Square): " + (i * i));
        }
    }
}

public class Task1 {
    public static void main(String[] args) throws InterruptedException {
        Thread t1 = new NumberPrinter();          // created via Thread subclass
        Thread t2 = new Thread(new SquarePrinter()); // created via Runnable

        t1.start();
        t2.start();

        t1.join();
        t2.join();

        System.out.println("Both threads finished executing.");
    }
}
