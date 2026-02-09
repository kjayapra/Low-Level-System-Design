public class AlertConfig {
    private final int alertThreshold;
    private final AlertListener alertListener;

    public AlertConfig(int alertThreshold, AlertListener alertListener) {
        this.alertThreshold = alertThreshold;
        this.alertListener = alertListener;
    }

    public int getAlertThreshold() {
        return alertThreshold;
    }

    public AlertListener getAlertListener() {
        return alertListener;
    }

}
