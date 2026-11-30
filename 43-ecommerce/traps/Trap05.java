// expect: output
// > sale failed, everything rolled back
// > order lines stored: 1
// options: -cp h2-2.4.240.jar
// files: h2-2.4.240.jar
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Trap05 {
    private static final String URL = "jdbc:h2:mem:shop;DB_CLOSE_DELAY=-1";

    public static void main(String[] args) throws SQLException {
        try (Connection connection = DriverManager.getConnection(URL, "sa", "");
                Statement statement = connection.createStatement()) {
            statement.executeUpdate("CREATE TABLE PRODUCT (ID BIGINT PRIMARY KEY, STOCK INTEGER, CHECK (STOCK >= 0))");
            statement.executeUpdate("CREATE TABLE ORDER_LINE (PRODUCT_ID BIGINT, QUANTITY INTEGER)");
            statement.executeUpdate("INSERT INTO PRODUCT VALUES (1, 5)");
        }
        try (Connection orders = DriverManager.getConnection(URL, "sa", "");
                Connection stock = DriverManager.getConnection(URL, "sa", "")) {
            orders.setAutoCommit(false);
            stock.setAutoCommit(false);
            try (Statement first = orders.createStatement(); Statement second = stock.createStatement()) {
                first.executeUpdate("INSERT INTO ORDER_LINE VALUES (1, 8)");
                orders.commit();
                second.executeUpdate("UPDATE PRODUCT SET STOCK = STOCK - 8 WHERE ID = 1");
                stock.commit();
            } catch (SQLException exception) {
                stock.rollback();
                orders.rollback();
                System.out.println("sale failed, everything rolled back");
            }
        }
        try (Connection connection = DriverManager.getConnection(URL, "sa", "");
                Statement statement = connection.createStatement();
                ResultSet rows = statement.executeQuery("SELECT COUNT(*) FROM ORDER_LINE")) {
            rows.next();
            System.out.println("order lines stored: " + rows.getInt(1));
        }
    }
}
