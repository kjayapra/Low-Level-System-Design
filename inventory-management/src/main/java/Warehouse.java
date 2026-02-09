import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class Warehouse {
    private final String id;
    private final Map<String, Integer> inventoryMap;
    private final Map<String, AlertConfig> alertConfigMap;
    private final ConcurrentHashMap<String, Object> productLocks;

    public Warehouse(String id) {
        this.id = id;
        this.inventoryMap = new ConcurrentHashMap<>();
        this.alertConfigMap = new ConcurrentHashMap<>();
        this.productLocks = new ConcurrentHashMap<>();
    }

    public String getId() {
        return id;
    }

    public boolean addNewInventory(
            String productId,
            int quantity,
            int alertThreshold,
            AlertListener alertListener
    ) {
        if (productId == null || productId.isEmpty()) {
            return false;
        }
        if (quantity <= 0 || alertThreshold <= 0 || alertListener == null) {
            return false;
        }

        Object lock = productLocks.computeIfAbsent(productId, key -> new Object());
        synchronized (lock) {
            if (inventoryMap.containsKey(productId)) {
                return false;
            }
            inventoryMap.put(productId, quantity);
            alertConfigMap.put(productId, new AlertConfig(alertThreshold, alertListener));
            return true;
        }
    }

    public boolean addMoreInventory(String productId, int quantity) {
        if (productId == null || productId.isEmpty()) {
            return false;
        }
        if (quantity <= 0) {
            return false;
        }

        Object lock = productLocks.computeIfAbsent(productId, key -> new Object());
        synchronized (lock) {
            if (!inventoryMap.containsKey(productId)) {
                return false;
            }
            inventoryMap.put(productId, inventoryMap.get(productId) + quantity);
            return true;
        }
    }

    public boolean removeInventory(String productId, int quantity) {
        if (productId == null || productId.isEmpty()) {
            return false;
        }
        if (quantity <= 0) {
            return false;
        }

        AlertListener alertListenerToFire = null;
        int newQuantity = 0;

        Object lock = productLocks.computeIfAbsent(productId, key -> new Object());
        synchronized (lock) {
            if (!inventoryMap.containsKey(productId)) {
                return false;
            }

            int currentQuantity = inventoryMap.get(productId);
            if (currentQuantity < quantity) {
                return false;
            }

            newQuantity = currentQuantity - quantity;
            inventoryMap.put(productId, newQuantity);

            AlertConfig alertConfig = alertConfigMap.get(productId);
            if (alertConfig != null) {
                int threshold = alertConfig.getAlertThreshold();
                if (currentQuantity >= threshold && newQuantity < threshold) {
                    alertListenerToFire = alertConfig.getAlertListener();
                }
            }
        }

        if (alertListenerToFire != null) {
            alertListenerToFire.onLowStock(id, productId, newQuantity);
        }

        return true;
    }


    



}
