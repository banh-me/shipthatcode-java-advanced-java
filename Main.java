import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.SortedMap;
import java.util.StringTokenizer;
import java.util.TreeMap;
import java.util.stream.Collectors;

class Employee {
  final String dept, name;
  final int salary;

  Employee(String dept, String name, int salary) {
    this.dept = dept;
    this.name = name;
    this.salary = salary;
  }
}

public class Main {
  static SortedMap<String, String> report(List<Employee> employees) {
    Comparator<Employee> maxBySalary =
        Comparator.<Employee>comparingInt(e -> e.salary)
            .thenComparing(e -> e.name, Comparator.reverseOrder());

    return employees.stream()
        .collect(
            Collectors.groupingBy(
                employee -> employee.dept,
                TreeMap::new,
                Collectors.teeing(
                    Collectors.summarizingInt(employee -> employee.salary),
                    Collectors.maxBy(maxBySalary),
                    (summary, max) -> {
                      return "n=%d total=%d avg=%.2f top=%s"
                          .formatted(
                              summary.getCount(),
                              summary.getSum(),
                              summary.getAverage(),
                              max.orElseThrow().name);
                    })));
  }

  public static void main(String[] args) throws Exception {
    BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
    int n = Integer.parseInt(br.readLine().trim());
    List<Employee> employees = new ArrayList<>();

    for (int i = 0; i < n; i++) {
      StringTokenizer st = new StringTokenizer(br.readLine());
      String dept = st.nextToken();
      String name = st.nextToken();
      int salary = Integer.parseInt(st.nextToken());
      employees.add(new Employee(dept, name, salary));
    }

    report(employees).forEach((dept, summary) -> System.out.println(dept + ": " + summary));
  }
}
