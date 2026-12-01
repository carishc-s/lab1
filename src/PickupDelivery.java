public class PickupDelivery implements DeliveryMethod {
    private static final double COST = 0.0;

    @Override
    public double calculateCost(double orderSumma) {
        if (orderSumma < 0) {
            throw new IllegalArgumentException("Сумма заказа не может быть отрицательной!");
        }
        return COST;
    }

    @Override
    public boolean isCourierRequired() {
        return false;
    }

    @Override
    public String getDescription() {
        return "Самовывоз (0 руб.)";
    }
}