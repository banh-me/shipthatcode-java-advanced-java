import java.io.*;
import java.util.*;

public class Main {
  static class BoundedBuffer {
    private final int capacity;
    private final LinkedList<Integer> list = new LinkedList<>();

    BoundedBuffer(int capacity) {
      if (capacity <= 0) {
        throw new IllegalArgumentException("capacity must be positive, got: " + capacity);
      }
      this.capacity = capacity;
    }

    // Store v after the newest item. Block while the buffer is full.
    void put(int v) throws InterruptedException {
      synchronized (this) {
        while (capacity == list.size()) wait();
        list.add(v);
        notifyAll();
      }
    }

    // Remove and return the oldest item. Block while the buffer is empty.
    int take() throws InterruptedException {
      synchronized (this) {
        while (list.size() == 0) wait();
        int oldest = list.removeFirst();
        notifyAll();
        return oldest;
      }
    }
  }

  public static void main(String[] args) throws Exception {
    BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
    int cap = Integer.parseInt(br.readLine().trim());
    int n = Integer.parseInt(br.readLine().trim());
    String line = br.readLine();
    int[] items = new int[n];
    StringTokenizer st = new StringTokenizer(line == null ? "" : line);
    for (int i = 0; i < n; i++) items[i] = Integer.parseInt(st.nextToken());

    BoundedBuffer buf = new BoundedBuffer(cap);
    int[] taken = new int[n];
    Thread producer =
        new Thread(
            () -> {
              try {
                for (int v : items) buf.put(v);
              } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
              }
            });
    Thread consumer =
        new Thread(
            () -> {
              try {
                for (int i = 0; i < n; i++) taken[i] = buf.take();
              } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
              }
            });
    producer.start();
    consumer.start();
    producer.join();
    consumer.join();

    StringBuilder sb = new StringBuilder("taken:");
    long sum = 0;
    for (int v : taken) {
      sb.append(' ').append(v);
      sum += v;
    }
    System.out.println(sb);
    System.out.println("sum: " + sum);
  }
}
