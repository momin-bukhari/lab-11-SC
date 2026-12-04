// Lab 11 - Task 3: Concurrent Data Structures
// Multiple threads read and write to shared thread-safe structures:
//   - CopyOnWriteArrayList  (safe list of words)
//   - ConcurrentHashMap     (safe map of word -> frequency)

import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class Task3 {
    public static void main(String[] args) throws InterruptedException {
        CopyOnWriteArrayList<String> sharedList = new CopyOnWriteArrayList<>();
        ConcurrentHashMap<String, Integer> wordCounts = new ConcurrentHashMap<>();

        int threadCount = 4;
        int wordsPerThread = 50;

        ExecutorService pool = Executors.newFixedThreadPool(threadCount);

        for (int t = 0; t < threadCount; t++) {
            final int id = t;
            pool.submit(() -> {
                for (int i = 0; i < wordsPerThread; i++) {
                    String word = "word-" + (i % 5);

                    // write to the concurrent list
                    sharedList.add("T" + id + "-" + word);

                    // read from the concurrent list
                    if (!sharedList.isEmpty()) {
                        sharedList.get(i % sharedList.size());
                    }

                    // atomic update of the concurrent map
                    wordCounts.merge(word, 1, Integer::sum);
                }
            });
        }

        pool.shutdown();
        pool.awaitTermination(30, TimeUnit.SECONDS);

        System.out.println("Shared list size   : " + sharedList.size());
        System.out.println("Distinct words     : " + wordCounts.size());
        System.out.println("Word frequencies   : " + wordCounts);
        System.out.println("Total words counted: " + wordCounts.values().stream().mapToInt(Integer::intValue).sum());
    }
}
