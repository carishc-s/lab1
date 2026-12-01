import java.util.ArrayList;
import java.util.List;

public class OrderService {
    private final List<Order> orders;
    private final List<Courier> couriers;
    private final Storage storage;

    public OrderService(Storage storage) {
        if (storage == null) {
            throw new IllegalArgumentException("Склад не может быть пустым!");
        }
        this.storage = storage;
        this.orders = new ArrayList<>();
        this.couriers = new ArrayList<>();
    }

    public void registerCourier(Courier courier) {
        if (courier == null) {
            throw new IllegalArgumentException("Курьер не может быть null!");
        }
        for (Courier existing : couriers) {
            if (existing.getId() == courier.getId()) {
                throw new IllegalArgumentException("Курьер с ID " + courier.getId() + " уже зарегистрирован!");
            }
        }
        this.couriers.add(courier);
        System.out.println("Курьер " + courier.getName() + " успешно зарегистрирован!");
    }

    public void createOrder(int orderId, Client client) {
        for (Order existing : orders) {
            if (existing.getId() == orderId) {
                throw new IllegalArgumentException("Заказ с ID " + orderId + " уже существует!");
            }
        }
        Order newOrder = new Order(orderId, client);
        this.orders.add(newOrder);
        System.out.println("Заказ №" + orderId + " успешно создан для клиента " + client.getName() + " (статус: " + newOrder.getStatus() + ")");
    }

    public Order findOrderById(int orderId) {
        for (Order order : orders) {
            if (order.getId() == orderId) {
                return order;
            }
        }
        throw new IllegalArgumentException("Заказ с ID " + orderId + " не найден в системе!");
    }

    private Courier findAvailableCourier() {
        for (Courier courier : couriers) {
            if (courier.isAvailable()) {
                return courier;
            }
        }
        return null;
    }

    public void assignDeliveryMethod(int orderId, DeliveryMethod method) {
        if (method == null) {
            throw new IllegalArgumentException("Способ доставки не может быть null!");
        }
        Order order = findOrderById(orderId);
        if (order.getStatus() != OrderStatus.CREATED) {
            throw new IllegalArgumentException("Назначить доставку можно только для заказа в статусе CREATED!");
        }
        if (order.getItems().isEmpty()) {
            throw new IllegalArgumentException("Нельзя назначить доставку для пустого заказа!");
        }

        if (method.isCourierRequired()) {
            Courier availableCourier = findAvailableCourier();
            if (availableCourier == null) {
                throw new IllegalArgumentException("Нет свободных курьеров для этого типа доставки!");
            }
            availableCourier.markBusy();
            order.setCourier(availableCourier);
            System.out.println("[СИСТЕМА] Для заказа назначен курьер: " + availableCourier.getName());
        }

        double deliveryCost = method.calculateCost(order.getTotalSumma());
        double finalPrice = order.getTotalSumma() + deliveryCost;
        order.changeStatus(OrderStatus.ACCEPTED);

        System.out.println("[СТАТУС] Статус заказа №" + order.getId() + " изменен на: " + order.getStatus());
        System.out.println("Способ доставки успешно применен!");
        System.out.println("Стоимость самой доставки: " + deliveryCost + " руб.");
        System.out.println("Итоговая стоимость всего заказа: " + finalPrice + " руб.");
    }

    public void startDelivery(int orderId) {
        Order order = findOrderById(orderId);
        if (order.getStatus() != OrderStatus.ACCEPTED) {
            throw new IllegalArgumentException("Начать доставку можно только для заказа в статусе ACCEPTED!");
        }
        order.changeStatus(OrderStatus.DELIVERING);
        System.out.println("[СТАТУС] Статус заказа №" + order.getId() + " изменен на: " + order.getStatus());
    }

    public void completeDelivery(int orderId) {
        Order order = findOrderById(orderId);
        if (order.getStatus() != OrderStatus.DELIVERING) {
            throw new IllegalArgumentException("Завершить доставку можно только для заказа в статусе DELIVERING!");
        }
        order.changeStatus(OrderStatus.DELIVERED);
        System.out.println("[СТАТУС] Статус заказа №" + order.getId() + " изменен на: " + order.getStatus());

        if (order.getCourier() != null) {
            System.out.println("[СИСТЕМА] Освобождаем курьера " + order.getCourier().getName());
            order.getCourier().markAvailable();
            order.setCourier(null);
        }
    }

    public void addItemToOrder(int orderId, String itemName, int quantity) {
        Order order = findOrderById(orderId);
        if (order.getStatus() != OrderStatus.CREATED) {
            throw new IllegalArgumentException("Можно добавлять товары только в новый заказ со статусом CREATED!");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Количество товара должно быть положительным!");
        }

        OrderItem stockItem = storage.getCurrentItem(itemName);
        storage.takeItems(itemName, quantity);
        OrderItem orderItem = new OrderItem(stockItem.getName(), quantity, stockItem.getPrice());
        order.addItem(orderItem);

        System.out.println("[КОРЗИНА] Товар " + stockItem.getName() + " (" + quantity + " шт.) добавлен в заказ №" + orderId);
        System.out.println("Текущая сумма товаров в заказе: " + order.getTotalSumma() + " руб.");
    }

    public void cancelOrder(int orderId, String reason) {
        Order order = findOrderById(orderId);
        order.changeStatus(OrderStatus.CANCELED);
        System.out.println("[СТАТУС] Статус заказа №" + order.getId() + " изменен на: " + order.getStatus());

        System.out.println("[СКЛАД] Возвращаем товары заказа на склад...");
        for (OrderItem item : order.getItems()) {
            storage.returnItems(item.getName(), item.getQuantity());
        }

        if (order.getCourier() != null) {
            System.out.println("[СИСТЕМА] Освобождаем курьера " + order.getCourier().getName());
            order.getCourier().markAvailable();
            order.setCourier(null);
        }

        if (reason != null && !reason.trim().isEmpty()) {
            System.out.println("[ПРИЧИНА] " + reason.trim());
        }
        System.out.println("[УСПЕХ] Заказ №" + orderId + " отменен.");
    }

    public void changeClientAddress(int orderId, String newAddress) {
        Order order = findOrderById(orderId);
        order.getClient().changeAddress(newAddress);
        System.out.println("[УСПЕХ] Адрес клиента " + order.getClient().getName() + " обновлён на: " + order.getClient().getAddress());
    }

    public void showAllOrders() {
        if (orders.isEmpty()) {
            System.out.println("\n[ЗАКАЗЫ] В системе пока нет ни одного заказа.");
            return;
        }
        System.out.println("\nСПИСОК ВСЕХ ЗАКАЗОВ:");
        for (Order order : orders) {
            Client client = order.getClient();
            String courierInfo = (order.getCourier() != null)
                    ? order.getCourier().getName()
                    + " (ID: " + order.getCourier().getId()
                    + ", тел: " + order.getCourier().getPhone() + ")"
                    : "не назначен";

            System.out.println("Заказ №" + order.getId()
                    + " | Клиент: " + client.getName()
                    + " (ID: " + client.getId()
                    + ", тел: " + client.getPhone()
                    + ", адрес: " + client.getAddress() + ")"
                    + " | Статус: " + order.getStatus()
                    + " | Курьер: " + courierInfo
                    + " | Сумма товаров: " + order.getTotalSumma() + " руб.");

            List<OrderItem> orderItems = order.getItems();
            if (orderItems.isEmpty()) {
                System.out.println("   Товары: корзина пуста");
            } else {
                for (OrderItem item : orderItems) {
                    System.out.println("   - " + item.getName()
                            + " x" + item.getQuantity()
                            + " (" + item.getTotalPrice() + " руб.)");
                }
            }
        }
    }
}