import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Transaction {
    private static final String URL = "jdbc:h2:mem:sale;DB_CLOSE_DELAY=-1";

    public static void main(String[] args) throws SQLException {
        try (Connection connection = DriverManager.getConnection(URL, "sa", "");
                Statement statement = connection.createStatement()) {
            statement.executeUpdate("CREATE TABLE PRODUCT (ID BIGINT PRIMARY KEY, STOCK INTEGER, CHECK (STOCK >= 0))");
            statement.executeUpdate("CREATE TABLE ORDER_LINE (PRODUCT_ID BIGINT, QUANTITY INTEGER)");
            statement.executeUpdate("INSERT INTO PRODUCT VALUES (1, 5)");
        }

        System.out.println("auto-commit is on: " + sell(true));
        System.out.println(state());
        removeOrderLines();
        System.out.println("one transaction:   " + sell(false));
        System.out.println(state());
    }

    /** Tries to sell 8 of product 1, which has 5: the line is written, then the stock update fails. */
    private static String sell(boolean autoCommit) throws SQLException {
        try (Connection connection = DriverManager.getConnection(URL, "sa", "")) {
            connection.setAutoCommit(autoCommit);
            try (Statement statement = connection.createStatement()) {
                statement.executeUpdate("INSERT INTO ORDER_LINE VALUES (1, 8)");
                statement.executeUpdate("UPDATE PRODUCT SET STOCK = STOCK - 8 WHERE ID = 1");
                if (!autoCommit) {
                    connection.commit();
                }
                return "sold";
            } catch (SQLException exception) {
                if (!autoCommit) {
                    connection.rollback();
                }
                return "the stock update failed, SQLState " + exception.getSQLState();
            }
        }
    }

    /** Looks at the tables through a connection of its own, as another user would. */
    private static String state() throws SQLException {
        try (Connection connection = DriverManager.getConnection(URL, "sa", "");
                Statement statement = connection.createStatement();
                ResultSet rows = statement.executeQuery(
                        "SELECT (SELECT COUNT(*) FROM ORDER_LINE), (SELECT STOCK FROM PRODUCT WHERE ID = 1)")) {
            rows.next();
            return "  order lines: " + rows.getInt(1) + ", stock: " + rows.getInt(2);
        }
    }

    private static void removeOrderLines() throws SQLException {
        try (Connection connection = DriverManager.getConnection(URL, "sa", "");
                Statement statement = connection.createStatement()) {
            statement.executeUpdate("DELETE FROM ORDER_LINE");
        }
    }
}
