import java.util.List;
import java.util.Scanner;

public class ConsoleApp {
    private final OrderService orderService;
    private final Storage storage;
    private final Scanner scanner;

    public ConsoleApp() {
        this.storage = new Storage();
        this.orderService = new OrderService(this.storage);
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        initDefaultStorage();
        while (true) {
            printMenu();
            System.out.print("Выберите пункт меню: ");
            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1":
                        createClientAndOrder();
                        break;
                    case "2":
                        addItemToOrderFlow();
                        break;
                    case "3":
                        registerCourier();
                        break;
                    case "4":
                        cancelOrderFlow();
                        break;
                    case "5":
                        assignDeliveryFlow();
                        break;
                    case "6":
                        storage.showItems();
                        break;
                    case "7":
                        orderService.showAllOrders();
                        break;
                    case "8":
                        startDeliveryFlow();
                        break;
                    case "9":
                        completeDeliveryFlow();
                        break;
                    case "10":
                        changeClientAddressFlow();
                        break;
                    case "0":
                        System.out.println("Выход из программы. До свидания!");
                        return;
                    default:
                        System.out.println("[ОШИБКА] Неверный пункт меню, попробуйте еще раз.");
                }
            } catch (Exception e) {
                System.out.println("[ВНИМАНИЕ] Действие не выполнено: " + e.getMessage());
            }
        }
    }

    private void initDefaultStorage() {
        storage.addItems("Клавиатура", 10, 2500.0);
        storage.addItems("Мышь", 15, 1200.0);
        storage.addItems("Монитор", 5, 15000.0);
    }

    private void printMenu() {
        System.out.println("\nМЕНЮ СЛУЖБЫ ДОСТАВКИ");
        System.out.println("1. Создать новый заказ");
        System.out.println("2. Добавить товар в заказ");
        System.out.println("3. Зарегистрировать нового курьера");
        System.out.println("4. Отказаться от заказа");
        System.out.println("5. Назначить доставку и курьера на заказ");
        System.out.println("6. Показать остатки товаров на складе");
        System.out.println("7. Показать все заказы");
        System.out.println("8. Начать доставку заказа");
        System.out.println("9. Завершить доставку заказа");
        System.out.println("10. Изменить адрес клиента");
        System.out.println("0. Выход");
    }

    private List<OrderItem> printAvailableItemsForClient() {
        List<OrderItem> availableItems = storage.getAllItems();
        if (availableItems.isEmpty()) {
            System.out.println("\n[СКЛАД] Сейчас на складе нет доступных товаров.");
            return availableItems;
        }
        System.out.println("\nДОСТУПНЫЕ ТОВАРЫ НА СКЛАДЕ");
        for (int i = 0; i < availableItems.size(); i++) {
            OrderItem item = availableItems.get(i);
            System.out.println((i + 1) + ". " + item.getName()
                    + " | остаток: " + item.getQuantity() + " шт."
                    + " | цена: " + item.getPrice() + " руб.");
        }
        return availableItems;
    }

    private void createClientAndOrder() {
        System.out.print("Введите ID нового заказа (число): ");
        int orderId = Integer.parseInt(scanner.nextLine().trim());

        System.out.print("Введите ID клиента (число): ");
        int clientId = Integer.parseInt(scanner.nextLine().trim());

        System.out.print("Введите имя клиента: ");
        String name = scanner.nextLine();

        System.out.print("Введите телефон клиента: ");
        String phone = scanner.nextLine();

        System.out.print("Введите адрес доставки: ");
        String address = scanner.nextLine();

        Client client = new Client(name, phone, clientId, address);
        orderService.createOrder(orderId, client);
        printAvailableItemsForClient();
    }

    private void registerCourier() {
        System.out.print("Введите ID курьера (число): ");
        int id = Integer.parseInt(scanner.nextLine().trim());

        System.out.print("Введите имя курьера: ");
        String name = scanner.nextLine();

        System.out.print("Введите телефон курьера: ");
        String phone = scanner.nextLine();

        Courier courier = new Courier(name, phone, id);
        orderService.registerCourier(courier);
    }

    private void cancelOrderFlow() {
        System.out.print("Введите ID заказа для отмены / отказа: ");
        int id = Integer.parseInt(scanner.nextLine().trim());

        System.out.print("Укажите причину (необязательно): ");
        String reason = scanner.nextLine();

        orderService.cancelOrder(id, reason);
    }

    private void assignDeliveryFlow() {
        System.out.print("Введите ID заказа для назначения доставки: ");
        int orderId = Integer.parseInt(scanner.nextLine().trim());

        DeliveryMethod pickup = new PickupDelivery();
        DeliveryMethod standard = new StandardDelivery();
        DeliveryMethod express = new ExpressDelivery();

        System.out.println("\nВыберите тип доставки:");
        System.out.println("1. " + pickup.getDescription());
        System.out.println("2. " + standard.getDescription());
        System.out.println("3. " + express.getDescription());
        System.out.print("Ваш выбор: ");
        String deliveryChoice = scanner.nextLine().trim();

        DeliveryMethod selectedMethod;
        switch (deliveryChoice) {
            case "1":
                selectedMethod = pickup;
                break;
            case "2":
                selectedMethod = standard;
                break;
            case "3":
                selectedMethod = express;
                break;
            default:
                throw new IllegalArgumentException("Неверный выбор типа доставки.");
        }
        orderService.assignDeliveryMethod(orderId, selectedMethod);
    }

    private void startDeliveryFlow() {
        System.out.print("Введите ID заказа для начала доставки: ");
        int orderId = Integer.parseInt(scanner.nextLine().trim());
        orderService.startDelivery(orderId);
    }

    private void completeDeliveryFlow() {
        System.out.print("Введите ID заказа для завершения доставки: ");
        int orderId = Integer.parseInt(scanner.nextLine().trim());
        orderService.completeDelivery(orderId);
    }

    private void changeClientAddressFlow() {
        System.out.print("Введите ID заказа: ");
        int orderId = Integer.parseInt(scanner.nextLine().trim());

        System.out.print("Введите новый адрес клиента: ");
        String newAddress = scanner.nextLine();

        orderService.changeClientAddress(orderId, newAddress);
    }

    private void addItemToOrderFlow() {
        List<OrderItem> availableItems = printAvailableItemsForClient();
        if (availableItems.isEmpty()) {
            return;
        }

        System.out.print("\nВведите ID заказа: ");
        int orderId = Integer.parseInt(scanner.nextLine().trim());

        System.out.print("Введите номер товара из списка (1.." + availableItems.size() + "): ");
        int itemNumber = Integer.parseInt(scanner.nextLine().trim());
        if (itemNumber < 1 || itemNumber > availableItems.size()) {
            throw new IllegalArgumentException("Неверный номер товара! Выберите число от 1 до " + availableItems.size() + ".");
        }

        String selectedItemName = availableItems.get(itemNumber - 1).getName();

        System.out.print("Введите количество: ");
        int quantity = Integer.parseInt(scanner.nextLine().trim());

        orderService.addItemToOrder(orderId, selectedItemName, quantity);
    }
}