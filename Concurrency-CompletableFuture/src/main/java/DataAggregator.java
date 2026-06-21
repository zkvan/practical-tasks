import java.util.Random;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DataAggregator {
    private final Random random = new Random();
    private final ExecutorService executorService = Executors.newFixedThreadPool(3);

    private double fetchPrice(String productName) {
        try {
            Thread.sleep(random.nextInt(2000) + 1000);
            if (random.nextDouble() < 0.2) {
                throw new RuntimeException();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return 899.99;
    }

    private String fetchDescription(String productName) {
        try {
            Thread.sleep(random.nextInt(2000) + 1000);
            if (random.nextDouble() < 0.2) {
                throw new RuntimeException();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return "Ноутбук(16 ГБ ОЗУ, SSD 512 ГБ, Intel i7 7700)";
    }

    private double fetchRating(String productName) {
        try {
            Thread.sleep(random.nextInt(2000) + 1000);
            if (random.nextDouble() < 0.2) {
                throw new RuntimeException();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return 4.7;
    }

    public ProductInfo aggregateProductInfo(String productName) {
        CompletableFuture<Double> priceFuture = CompletableFuture
                .supplyAsync(() -> fetchPrice(productName), executorService)
                .exceptionally(ex -> {
                    System.out.println(ex.getMessage());
                    return 0.0;
                });
        CompletableFuture<String> descriptionFuture = CompletableFuture
                .supplyAsync(() -> fetchDescription(productName), executorService)
                .exceptionally(ex -> {
                    System.out.println(ex.getMessage());
                    return "Нет данных";
                });

        CompletableFuture<Double> ratingFuture = CompletableFuture
                .supplyAsync(() -> fetchRating(productName), executorService)
                .exceptionally(ex -> {
                    System.out.println(ex.getMessage());
                    return 0.0;
                });

        CompletableFuture<ProductInfo> result = CompletableFuture.allOf(
                priceFuture, descriptionFuture, ratingFuture
        ).thenApply(v -> {
            try {
                double price = priceFuture.get();
                String description = descriptionFuture.get();
                double rating = ratingFuture.get();
                return new ProductInfo(productName, price, description, rating);
            } catch (Exception e) {
                throw new RuntimeException("Ошибка при объединении результатов", e);
            }
        });
        try {
            return result.get();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        }
    }
}
