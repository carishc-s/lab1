public class StandardDelivery implements DeliveryMethod {
    private static final double FIXED_COST = 300.0;

    @Override
    public double calculateCost(double orderSumma) {
        if (orderSumma < 0) {
            throw new IllegalArgumentException("Сумма заказа не может быть отрицательной!");
        }
        return FIXED_COST;
    }

    @Override
    public boolean isCourierRequired() {
        return true;
    }

    @Override
    public String getDescription() {
        return "Стандартная доставка (300 руб., нужен курьер)";
    }
}