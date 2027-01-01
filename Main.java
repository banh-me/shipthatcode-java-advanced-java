import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.StringTokenizer;
import java.util.stream.Collectors;

abstract class Animal implements Comparable<Animal> {
  final String name;
  final int weight;

  Animal(String name, int weight) {
    this.name = name;
    this.weight = weight;
  }

  @Override
  public int compareTo(Animal other) {
    int c = Integer.compare(weight, other.weight);
    return c == 0 ? name.compareTo(other.name) : c;
  }
}

class Dog extends Animal {
  Dog(String name, int weight) {
    super(name, weight);
  }
}

public class Main {
  static <T extends Comparable<? super T>> T maxOf(Collection<? extends T> items) {
    return Collections.max(items);
  }

  static <T> void moveAll(Collection<? extends T> src, Collection<? super T> dst) {
    for (T s : src) {
      dst.add(s);
    }
    src.clear();
  }

  public static void main(String[] args) throws Exception {
    BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
    int n = Integer.parseInt(br.readLine().trim());

    List<Dog> dogs = new ArrayList<>();
    for (int i = 0; i < n; i++) {
      StringTokenizer st = new StringTokenizer(br.readLine());
      String name = st.nextToken();
      int weight = Integer.parseInt(st.nextToken());
      dogs.add(new Dog(name, weight));
    }

    Dog heaviest = maxOf(dogs);

    List<Animal> animals = new ArrayList<>();
    moveAll(dogs, animals);
    String kennel = animals.stream().map(s -> s.name).collect(Collectors.joining(", "));

    System.out.println("heaviest: %s (%s)".formatted(heaviest.name, heaviest.weight));
    System.out.println("kennel: %s".formatted(kennel));
    System.out.println("source size: %s".formatted(String.valueOf(dogs.size())));
  }
}
