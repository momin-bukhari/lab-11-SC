// Lab 11 - Task 2: Thread Synchronization
// Three threads share a counter and increment it 100 times each.
// The increment is done inside a synchronized block so the final value is 300.

class SharedCounter {
    private int count = 0;

    public synchronized void increment() {
        count++;                 // atomic: read -> modify -> write
    }

    public int getCount() {
        return count;
    }
}

class CounterWorker implements Runnable {
    private final SharedCounter counter;

    CounterWorker(SharedCounter counter) {
        this.counter = counter;
    }

    @Override
    public void run() {
        for (int i = 0; i < 100; i++) {
            counter.increment();
        }
    }
}

public class Task2 {
    public static void main(String[] args) throws InterruptedException {
        SharedCounter counter = new SharedCounter();

        Thread t1 = new Thread(new CounterWorker(counter), "Thread-A");
        Thread t2 = new Thread(new CounterWorker(counter), "Thread-B");
        Thread t3 = new Thread(new CounterWorker(counter), "Thread-C");

        t1.start();
        t2.start();
        t3.start();

        t1.join();
        t2.join();
        t3.join();

        System.out.println("Final counter value: " + counter.getCount() + " (expected 300)");
    }
}
