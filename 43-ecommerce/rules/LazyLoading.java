import dev.education.jpamini.Column;
import dev.education.jpamini.Database;
import dev.education.jpamini.Entity;
import dev.education.jpamini.FetchType;
import dev.education.jpamini.GeneratedValue;
import dev.education.jpamini.Id;
import dev.education.jpamini.JoinColumn;
import dev.education.jpamini.ManyToOne;
import dev.education.jpamini.OneToMany;
import dev.education.jpamini.Repository;
import java.util.List;

public class LazyLoading {
    @Entity
    public record Cart(
            @Id @GeneratedValue @Column Long id,
            @Column(length = 40) String owner,
            @OneToMany(targetEntity = Item.class, mappedBy = "cartId", fetch = FetchType.LAZY) List<Item> items) {
    }

    @Entity
    public record Item(
            @Id @GeneratedValue @Column Long id,
            @ManyToOne(targetEntity = Cart.class) @JoinColumn(name = "CART_ID") Long cartId,
            @Column(length = 40) String name) {
    }

    public static void main(String[] args) {
        Database database = new Database("jdbc:h2:mem:lazy;DB_CLOSE_DELAY=-1", "sa", "");
        database.createTables(Cart.class, Item.class);
        Repository<Cart> carts = database.repository(Cart.class);
        Repository<Item> items = database.repository(Item.class);
        for (String owner : List.of("Ada", "Grace", "Linus")) {
            Cart cart = carts.insert(new Cart(null, owner, List.of()));
            items.insert(new Item(null, cart.id(), "Notebook"));
        }

        database.onSql(sql -> System.out.println("  SQL: " + sql));
        System.out.println("read the carts");
        List<Cart> all = carts.findAll();
        System.out.println("print the owners");
        all.forEach(cart -> System.out.println("  " + cart.owner()));
        System.out.println("count the items");
        int count = 0;
        for (Cart cart : all) {
            count += cart.items().size();
        }
        System.out.println("  " + count + " items");
    }
}
