package ship.app;

public abstract class Rate {
    protected Rate() {
    }

    public abstract int cents();

    public String text() {
        return getClass().getSimpleName() + "=" + cents();
    }
}
