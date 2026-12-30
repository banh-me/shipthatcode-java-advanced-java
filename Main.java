import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@interface Table {
  String value();
}

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
@interface Column {
  String value();
}

@Table("products")
class Product {
  @Column("sku")
  private String sku;

  @Column("title")
  private String name;

  @Column("price_cents")
  private int price;

  @Column("in_stock")
  private boolean inStock;

  Product(String sku, String name, int price, boolean inStock) {
    this.sku = sku;
    this.name = name;
    this.price = price;
    this.inStock = inStock;
  }
}

public class Main {
  static String insertFor(Object entity) throws Exception {
    Class<?> clazz = entity.getClass();
    Table table = clazz.getAnnotation(Table.class);
    if (table == null) {
      throw new IllegalArgumentException(clazz.getName() + " is missing @Table");
    }

    Map<String, Object> columns = new TreeMap<>();
    for (Field field : clazz.getDeclaredFields()) {
      Column column = field.getAnnotation(Column.class);
      if (column == null) continue;
      field.setAccessible(true);
      columns.put(column.value(), field.get(entity));
    }

    String columnList = String.join(", ", columns.keySet());
    String valueList =
        columns.values().stream()
            .map(v -> v instanceof String s ? "'" + s.replace("'", "''") + "'" : String.valueOf(v))
            .collect(Collectors.joining(", "));

    return String.format("INSERT INTO %s (%s) VALUES (%s)", table.value(), columnList, valueList);
  }

  public static void main(String[] args) throws Exception {
    BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
    String sku = br.readLine();
    String name = br.readLine();
    int price = Integer.parseInt(br.readLine().trim());
    boolean inStock = Boolean.parseBoolean(br.readLine().trim());

    System.out.println(insertFor(new Product(sku, name, price, inStock)));
  }
}
