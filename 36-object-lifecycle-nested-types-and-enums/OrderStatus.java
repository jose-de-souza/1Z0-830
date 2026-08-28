/** Order states with state-specific cancellation behavior. */
public enum OrderStatus {
    NEW("N") {
        @Override
        public boolean canCancel() {
            return true;
        }
    },
    PAID("P") {
        @Override
        public boolean canCancel() {
            return true;
        }
    },
    SHIPPED("S") {
        @Override
        public boolean canCancel() {
            return false;
        }
    };

    private final String code;

    OrderStatus(String code) {
        this.code = code;
    }

    public String code() {
        return code;
    }

    public abstract boolean canCancel();
}