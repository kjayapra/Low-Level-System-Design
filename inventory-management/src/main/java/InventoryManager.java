import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class InventoryManager {
    private Map<String, Warehouse> warehouseMap;
    private ConcurrentHashMap<String, Object> warehouseLocks;

    public InventoryManager(List<Warehouse> warehouses) {
        this.warehouseMap = new HashMap<>();
        for (Warehouse warehouse : warehouses) {
            warehouseMap.put(warehouse.getId(), warehouse);
        }

        warehouseLocks = new ConcurrentHashMap<>();
    }

    public boolean addNewInventory(String productId, int quantity, int alertThreshold, AlertListener alertListener) {
        for (Warehouse warehouse : warehouseMap.values()) {
            if (warehouse.addNewInventory(productId, quantity, alertThreshold, alertListener)) {
                return true;
            }
        }
        return false;
    }

    public boolean addMoreInventory(String warehouseId, String productId, int quantity) {
        if (warehouseId == null || productId == null || quantity <= 0 ) {
            return false;
        }

        if (!warehouseMap.containsKey(warehouseId)) {
            return false;
        }

        return warehouseMap.get(warehouseId).addMoreInventory(productId, quantity);
    }

    public boolean removeInventory(String warehouseId, String productId, int quantity) {
        if (warehouseId == null || productId == null || quantity <= 0 ) {
            return false;
        }

        if (!warehouseMap.containsKey(warehouseId)) {
            return false;
        }

        return warehouseMap.get(warehouseId).removeInventory(productId, quantity);
    }

    public boolean transferInventory(String sourceWarehouseId, String destinationWarehouseId, String productId, int quantity) {
        if (sourceWarehouseId == null || destinationWarehouseId == null || productId == null || quantity <= 0) {
            return false;
        }
        String firstKey = sourceWarehouseId.compareTo(destinationWarehouseId) <= 0 ? sourceWarehouseId : destinationWarehouseId;
        String secondKey = destinationWarehouseId.compareTo(sourceWarehouseId) <= 0 ? sourceWarehouseId : destinationWarehouseId;

        Object lock1 = warehouseLocks.computeIfAbsent(firstKey, (key) -> new Object());
        Object lock2 = warehouseLocks.computeIfAbsent(secondKey, (key) -> new Object());

        synchronized (lock1) {
            synchronized (lock2) {
                Warehouse sourceWarehouse = warehouseMap.get(sourceWarehouseId);
                Warehouse destinationWarehouse = warehouseMap.get(destinationWarehouseId);

                if (sourceWarehouse == null || destinationWarehouse == null) {
                    return false;
                }

                if (sourceWarehouse.removeInventory(productId, quantity)) {
                    if (destinationWarehouse.addMoreInventory(productId, quantity)) {
                        return true;
                    }
                    else {
                        sourceWarehouse.addMoreInventory(productId, quantity);
                        return false;
                    }
                }
            }
        }

        return false;
    }

}
