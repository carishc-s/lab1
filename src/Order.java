import java.util.ArrayList;
import java.util.List;

public class Order {
    private final int id;
    private final Client client;
    private final List<OrderItem> items;
    private Courier courier;
    private OrderStatus status;

    public Order(int id, Client client) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID заказа должен быть положительным!");
        }
        if (client == null) {
            throw new IllegalArgumentException("У заказа должен быть заказчик!");
        }

        this.id = id;
        this.client = client;
        this.items = new ArrayList<>();
        this.status = OrderStatus.CREATED;
        this.courier = null;
    }

    public void addItem(OrderItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Позиция заказа не может быть null!");
        }
        if (this.status != OrderStatus.CREATED) {
            throw new IllegalArgumentException("Добавлять товары можно только в заказ со статусом CREATED!");
        }
        this.items.add(item);
    }

    public double getTotalSumma() {
        double total = 0.0;
        for (OrderItem item : items) {
            total += item.getTotalPrice();
        }
        return total;
    }

    public int getId() {
        return id;
    }

    public Client getClient() {
        return client;
    }

    public List<OrderItem> getItems() {
        return new ArrayList<>(items);
    }

    public Courier getCourier() {
        return courier;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setCourier(Courier courier) {
        if (courier != null && (this.status == OrderStatus.DELIVERED || this.status == OrderStatus.CANCELED)) {
            throw new IllegalArgumentException("Нельзя назначить курьера завершенному или отмененному заказу!");
        }
        this.courier = courier;
    }

    public void changeStatus(OrderStatus newStatus) {
        if (newStatus == null) {
            throw new IllegalArgumentException("Новый статус не может быть null!");
        }
        if (this.status == OrderStatus.DELIVERED || this.status == OrderStatus.CANCELED) {
            throw new IllegalArgumentException("Нельзя изменить статус завершенного или отмененного заказа!");
        }
        if (this.status == newStatus) {
            throw new IllegalArgumentException("Заказ уже находится в статусе " + newStatus + "!");
        }

        this.status = newStatus;
    }
}