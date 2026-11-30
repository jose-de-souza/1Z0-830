package ecommerce;

import dev.education.jpamini.Database;
import dev.education.springmini.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public final class OrderRepository {
    private final dev.education.jpamini.Repository<PurchaseOrder> orders;
    private final dev.education.jpamini.Repository<OrderLine> lines;

    public OrderRepository(Database database) {
        orders = database.repository(PurchaseOrder.class);
        lines = database.repository(OrderLine.class);
    }

    public Optional<PurchaseOrder> findById(long id) {
        return orders.findById(id);
    }

    /** Stores a changed order; fails if the order was changed by somebody else since it was read. */
    public PurchaseOrder update(PurchaseOrder order) {
        return orders.update(order);
    }

    public List<PurchaseOrder> findAll() { return orders.findAll(); }
    public PurchaseOrder save(PurchaseOrder order) { return orders.insert(order); }
    public OrderLine save(OrderLine line) { return lines.insert(line); }
}