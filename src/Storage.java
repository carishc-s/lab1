import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Storage {
    private final Map<String, OrderItem> items;

    public Storage() {
        this.items = new HashMap<>();
    }

    private String normalizeKey(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Название товара не может быть пустым!");
        }
        return name.trim().toLowerCase();
    }

    private OrderItem findItemOrThrow(String name) {
        String key = normalizeKey(name);
        if (!items.containsKey(key)) {
            throw new IllegalArgumentException("Такого товара нет на складе: " + name);
        }
        return items.get(key);
    }

    private void upsertItem(String name, int quantity, double price, String errorMessage) {
        String key = normalizeKey(name);
        if (quantity <= 0 || price < 0) {
            throw new IllegalArgumentException(errorMessage);
        }

        if (items.containsKey(key)) {
            OrderItem existing = items.get(key);
            int totalQuantity = existing.getQuantity() + quantity;
            items.put(key, new OrderItem(existing.getName(), totalQuantity, existing.getPrice()));
        } else {
            items.put(key, new OrderItem(name.trim(), quantity, price));
        }
    }

    public void addItems(String name, int quantity, double price) {
        upsertItem(name, quantity, price, "Некорректное количество или цена!");
    }

    public void returnItems(String name, int quantity) {
        upsertItem(name, quantity, 0.0, "Некорректное количество при возврате!");
    }

    public void takeItems(String name, int quantity) {
        String key = normalizeKey(name);
        if (quantity <= 0) {
            throw new IllegalArgumentException("Количество для списания должно быть положительным!");
        }

        OrderItem stockItem = findItemOrThrow(name);
        if (stockItem.getQuantity() < quantity) {
            throw new IllegalArgumentException("Недостаточно товара! Доступно всего: " + stockItem.getQuantity());
        }

        int newQuantity = stockItem.getQuantity() - quantity;
        if (newQuantity == 0) {
            items.remove(key);
        } else {
            items.put(key, new OrderItem(stockItem.getName(), newQuantity, stockItem.getPrice()));
        }
    }

    public List<OrderItem> getAllItems() {
        return new ArrayList<>(items.values());
    }

    public void showItems() {
        if (items.isEmpty()) {
            System.out.println("Склад пуст.");
            return;
        }
        System.out.println("Товары на складе:");
        List<OrderItem> itemList = getAllItems();
        for (int i = 0; i < itemList.size(); i++) {
            OrderItem item = itemList.get(i);
            System.out.println((i + 1) + ". " + item.getName() + ": " + item.getQuantity() + " шт., " + item.getPrice() + " руб.");
        }
    }

    public OrderItem getCurrentItem(String name) {
        return findItemOrThrow(name);
    }
}