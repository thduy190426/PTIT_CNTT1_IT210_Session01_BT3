import java.util.HashMap;
import java.util.Map;

public class ApplicationContext {
    private final Map<Class<?>, Object> beans = new HashMap<>();

    public ApplicationContext() {
        initialize();
    }

    private void initialize() {
        InventoryRepository inventoryRepository = new InMemoryInventoryRepository();
        UserAccountRepository userAccountRepository = new InMemoryUserAccountRepository();

        OrderFoodService orderFoodService = new OrderFoodService(
                inventoryRepository,
                userAccountRepository
        );

        beans.put(InventoryRepository.class, inventoryRepository);
        beans.put(UserAccountRepository.class, userAccountRepository);
        beans.put(OrderFoodService.class, orderFoodService);
    }

    @SuppressWarnings("unchecked")
    public <T> T getBean(Class<T> type) {
        return (T) beans.get(type);
    }

    private static class InMemoryInventoryRepository implements InventoryRepository {
        private final Map<String, Integer> inventory = new HashMap<>();

        private InMemoryInventoryRepository() {
            inventory.put("Mì xào bò", 0);
            inventory.put("Cơm gà", 10);
        }

        @Override
        public int getAvailableQuantity(String foodName) {
            return inventory.getOrDefault(foodName, 0);
        }

        @Override
        public void decreaseQuantity(String foodName, int quantity) {
            int current = inventory.getOrDefault(foodName, 0);
            inventory.put(foodName, Math.max(0, current - quantity));
        }
    }

    private static class InMemoryUserAccountRepository implements UserAccountRepository {
        private final Map<String, Double> balances = new HashMap<>();

        private InMemoryUserAccountRepository() {
            balances.put("U001", 100000.0);
            balances.put("U002", -5000.0);
        }

        @Override
        public double getBalance(String userId) {
            return balances.getOrDefault(userId, 0.0);
        }

        @Override
        public void deductBalance(String userId, double amount) {
            double current = balances.getOrDefault(userId, 0.0);
            balances.put(userId, current - amount);
        }
    }
}