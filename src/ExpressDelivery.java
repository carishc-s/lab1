public class ExpressDelivery implements DeliveryMethod {
    private static final double BASE_COST = 500.0;
    private static final double PERCENT_RATE = 0.10;

    @Override
    public double calculateCost(double orderSumma) {
        if (orderSumma < 0) {
            throw new IllegalArgumentException("Сумма заказа не может быть отрицательной!");
        }
        double percentBonus = orderSumma * PERCENT_RATE;
        return BASE_COST + percentBonus;
    }

    @Override
    public boolean isCourierRequired() {
        return true;
    }

    @Override
    public String getDescription() {
        return "Экспресс-доставка (500 руб. + 10% от товаров, нужен курьер)";
    }
}