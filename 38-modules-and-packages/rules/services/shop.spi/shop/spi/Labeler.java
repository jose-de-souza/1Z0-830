package shop.spi;

/** The service: an interface that some other module will implement. */
public interface Labeler {
    String label(String sku);
}
