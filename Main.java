import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Main {
  static CompletableFuture<String> run(ExecutorService pool, String a, String b) {
    return CompletableFuture.supplyAsync(
            () -> {
              int numA = Integer.parseInt(a);
              int numB = Integer.parseInt(b);
              return a + "/" + b + " = " + (numA / numB);
            },
            pool)
        .handle(
            (result, err) -> {
              if (err != null) {
                return a + "/" + b + " failed: " + err.getCause().getClass().getSimpleName();
              }
              return result;
            });
  }

  public static void main(String[] args) throws Exception {
    BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
    int n = Integer.parseInt(br.readLine().trim());
    ExecutorService pool = Executors.newFixedThreadPool(3);
    List<CompletableFuture<String>> futures = new ArrayList<>();

    for (int i = 0; i < n; i++) {
      String[] t = br.readLine().trim().split(" ");
      futures.add(run(pool, t[0], t[1]));
    }

    CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new)).join();

    int ok = 0, failed = 0;
    for (CompletableFuture<String> f : futures) {
      String line = f.join();
      System.out.println(line);
      if (line.contains(" failed: ")) {
        failed++;
      } else {
        ok++;
      }
    }

    System.out.println("ok=" + ok + " failed=" + failed);
    pool.shutdown();
  }
}
