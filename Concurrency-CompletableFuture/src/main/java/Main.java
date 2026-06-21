
public class Main {
    public static void main(String[] args) {
        DataAggregator aggregator = new DataAggregator();

        System.out.println("Сбор информации о товаре...");
        long startTime = System.currentTimeMillis();

        ProductInfo productInfo = aggregator.aggregateProductInfo("Ноутбук");
        long endTime = System.currentTimeMillis();

        System.out.println("\nРезультат:");
        System.out.println(productInfo);
        System.out.println("Время выполнения: " + (endTime - startTime) + " мс");
    }
}