public class OrderFoodService {
    private final InventoryRepository inventoryRepository;
    private final UserAccountRepository userAccountRepository;

    public OrderFoodService(InventoryRepository inventoryRepository,
                            UserAccountRepository userAccountRepository) {
        this.inventoryRepository = inventoryRepository;
        this.userAccountRepository = userAccountRepository;
    }

    public OrderResult orderFood(String userId, String foodName, int quantity, double price) {
        int availableQuantity = inventoryRepository.getAvailableQuantity(foodName);
        if (availableQuantity <= 0 || availableQuantity < quantity) {
            return new OrderResult(
                    OrderStatus.FAILED_OUT_OF_STOCK,
                    foodName + " đã hết hàng"
            );
        }

        double balance = userAccountRepository.getBalance(userId);
        if (balance < 0) {
            return new OrderResult(
                    OrderStatus.FAILED_INVALID_ACCOUNT,
                    "Số dư tài khoản không hợp lệ"
            );
        }

        if (balance < price) {
            return new OrderResult(
                    OrderStatus.FAILED_INSUFFICIENT_BALANCE,
                    "Số dư tài khoản không đủ để thanh toán"
            );
        }

        inventoryRepository.decreaseQuantity(foodName, quantity);
        userAccountRepository.deductBalance(userId, price);

        return new OrderResult(
                OrderStatus.SUCCESS,
                "Đặt món thành công"
        );
    }
}