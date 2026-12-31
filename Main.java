import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.StringTokenizer;
import java.util.stream.Collectors;

public class Main {
  static boolean[] mark(List<List<Integer>> refs, int[] roots) {
    boolean[] seen = new boolean[refs.size()];
    Deque<Integer> q = new ArrayDeque<>();

    for (int root : roots) {
      q.add(root);
      while (q.size() > 0) {
        int next = q.pop();
        if (seen[next]) continue;
        seen[next] = true;
        q.addAll(refs.get(next));
      }
    }

    return seen;
  }

  public static void main(String[] args) throws Exception {
    BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
    StringTokenizer input = new StringTokenizer(br.readLine());
    int n = Integer.parseInt(input.nextToken());
    int m = Integer.parseInt(input.nextToken());
    int r = Integer.parseInt(input.nextToken());

    List<List<Integer>> refs = new ArrayList<>();
    for (int i = 0; i < n; i++) {
      refs.add(new ArrayList<>());
    }

    for (int i = 0; i < m; i++) {
      StringTokenizer e = new StringTokenizer(br.readLine());
      int a = Integer.parseInt(e.nextToken());
      int b = Integer.parseInt(e.nextToken());
      refs.get(a).add(b);
    }

    String rootLine = br.readLine();
    StringTokenizer rt = new StringTokenizer(rootLine == null ? "" : rootLine);
    int[] roots = new int[r];
    for (int i = 0; i < r; i++) {
      roots[i] = Integer.parseInt(rt.nextToken());
    }

    boolean[] seen = mark(refs, roots);

    int live = 0;
    List<Integer> garbage = new ArrayList<>();
    for (int i = 0; i < n; i++) {
      if (seen[i]) {
        live++;
      } else {
        garbage.add(i);
      }
    }

    System.out.println("live=" + live);
    System.out.println(
        "garbage=" + garbage.stream().map(String::valueOf).collect(Collectors.joining(",")));
  }
}
