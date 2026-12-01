package pl.streamapi;

import pl.streamapi.model.Employee;
import pl.streamapi.model.Order;
import pl.streamapi.model.OrderItem;
import pl.streamapi.model.Product;
import pl.streamapi.model.ProductStats;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class StreamTasks {

    public List<Integer> filterEvenNumbers(List<Integer> numbers) {
        return numbers.stream()
                .filter(n -> n % 2 == 0)
                .sorted()
                .collect(Collectors.toList());
    }

    public List<String> getExpensiveElectronics(List<Product> products) {
        return products.stream()
                .filter(p -> "Elektronika".equals(p.getCategory()))
                .filter(p -> p.getPrice() > 1000)
                .sorted(Comparator.comparingDouble(Product::getPrice).reversed())
                .map(Product::getName)
                .collect(Collectors.toList());
    }

    public Map<String, Double> getHighPayingDepartments(List<Employee> employees) {
        return employees.stream()
                .collect(Collectors.groupingBy(
                        Employee::getDepartment,
                        LinkedHashMap::new,
                        Collectors.averagingDouble(Employee::getSalary)))
                .entrySet().stream()
                .filter(e -> e.getValue() > 5000)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        e -> Math.round(e.getValue() * 100.0) / 100.0,
                        (a, b) -> a,
                        LinkedHashMap::new));
    }

    public Map<String, List<ProductStats>> getTopProductsByCategory(List<Order> orders) {
        return orders.stream()
                .filter(o -> "ZREALIZOWANE".equals(o.getStatus()))
                .flatMap(o -> o.getItems().stream())
                .collect(Collectors.groupingBy(
                        OrderItem::getCategory,
                        LinkedHashMap::new,
                        Collectors.collectingAndThen(
                                Collectors.groupingBy(OrderItem::getProductName, Collectors.counting()),
                                counts -> counts.entrySet().stream()
                                        .sorted(Map.Entry.<String, Long>comparingByValue().reversed()
                                                .thenComparing(Map.Entry.<String, Long>comparingByKey()))
                                        .limit(3)
                                        .map(e -> new ProductStats(e.getKey(), e.getValue()))
                                        .collect(Collectors.toList()))));
    }
}
