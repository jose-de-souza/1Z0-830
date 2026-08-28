package ecommerce;

import dev.education.jpamini.Database;
import dev.education.springmini.Repository;
import java.util.List;

@Repository
public final class OrderRepository {
    private final dev.education.jpamini.Repository<PurchaseOrder> orders;
    private final dev.education.jpamini.Repository<OrderLine> lines;

    public OrderRepository(Database database) {
        orders = database.repository(PurchaseOrder.class);
        lines = database.repository(OrderLine.class);
    }

    public List<PurchaseOrder> findAll() { return orders.findAll(); }
    public PurchaseOrder save(PurchaseOrder order) { return orders.insert(order); }
    public OrderLine save(OrderLine line) { return lines.insert(line); }
}