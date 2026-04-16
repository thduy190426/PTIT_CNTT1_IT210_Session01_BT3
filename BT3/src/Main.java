public class Main {
    public static void main(String[] args) {
        ApplicationContext context = new ApplicationContext();
        OrderFoodService orderFoodService = context.getBean(OrderFoodService.class);

        OrderResult result1 = orderFoodService.orderFood("U001", "Mì xào bò", 1, 50000);
        System.out.println("Case 1: " + result1.getStatus() + " - " + result1.getMessage());

        OrderResult result2 = orderFoodService.orderFood("U002", "Cơm gà", 1, 30000);
        System.out.println("Case 2: " + result2.getStatus() + " - " + result2.getMessage());

        OrderResult result3 = orderFoodService.orderFood("U001", "Cơm gà", 1, 30000);
        System.out.println("Case 3: " + result3.getStatus() + " - " + result3.getMessage());
    }
}