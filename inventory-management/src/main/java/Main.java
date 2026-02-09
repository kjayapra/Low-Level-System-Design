import java.util.Arrays;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        Warehouse east = new Warehouse("EAST");
        Warehouse west = new Warehouse("WEST");
        List<Warehouse> warehouses = Arrays.asList(east, west);
        InventoryManager manager = new InventoryManager(warehouses);

        AlertListener listener = (warehouseId, productId, currentQuantity) ->
                System.out.println(
                        "LOW STOCK: warehouse=" + warehouseId
                                + ", product=" + productId
                                + ", qty=" + currentQuantity
                );

        System.out.println("=== Test 1: add + remove with alert crossing ===");
        manager.addNewInventory("WIDGET", 12, 10, listener);
        manager.addMoreInventory("EAST", "WIDGET", 5);
        manager.removeInventory("EAST", "WIDGET", 8);
        manager.removeInventory("EAST", "WIDGET", 5);

        System.out.println("=== Test 2: invalid ops ===");
        System.out.println("addMore invalid product: " +
                manager.addMoreInventory("EAST", "UNKNOWN", 3));
        System.out.println("remove too much: " +
                manager.removeInventory("EAST", "WIDGET", 999));

        System.out.println("=== Test 3: transfer ===");
        manager.addNewInventory("GADGET", 7, 3, listener);
        System.out.println("transfer success: " +
                manager.transferInventory("EAST", "WEST", "GADGET", 5));
        System.out.println("transfer fail (insufficient): " +
                manager.transferInventory("EAST", "WEST", "GADGET", 10));
    }
}
