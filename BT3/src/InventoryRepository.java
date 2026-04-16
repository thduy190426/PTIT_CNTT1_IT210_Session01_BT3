public interface InventoryRepository {
    int getAvailableQuantity(String foodName);

    void decreaseQuantity(String foodName, int quantity);
}