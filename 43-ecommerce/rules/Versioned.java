import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Versioned {
    record Product(long id, int stock, int version) {
    }

    public static void main(String[] args) throws SQLException {
        try (Connection connection = DriverManager.getConnection("jdbc:h2:mem:", "sa", "")) {
            try (Statement statement = connection.createStatement()) {
                statement.executeUpdate("CREATE TABLE PRODUCT (ID BIGINT PRIMARY KEY, STOCK INTEGER, VERSION INTEGER)");
                statement.executeUpdate("INSERT INTO PRODUCT VALUES (1, 18, 0)");
            }
            // Two clerks read the same row, and each takes some of the stock.
            Product seenByAna = read(connection);
            Product seenByBen = read(connection);

            System.out.println("Ana takes 3: rows changed " + save(connection, seenByAna, seenByAna.stock() - 3));
            System.out.println("Ben takes 5: rows changed " + save(connection, seenByBen, seenByBen.stock() - 5));
            System.out.println("stored: " + read(connection));

            Product readAgain = read(connection);
            System.out.println("Ben reads again and takes 5: rows changed "
                    + save(connection, readAgain, readAgain.stock() - 5));
            System.out.println("stored: " + read(connection));
        }
    }

    private static Product read(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement();
                ResultSet rows = statement.executeQuery("SELECT ID, STOCK, VERSION FROM PRODUCT WHERE ID = 1")) {
            rows.next();
            return new Product(rows.getLong(1), rows.getInt(2), rows.getInt(3));
        }
    }

    /** Stores the new stock only if nobody has changed the row since it was read. */
    private static int save(Connection connection, Product read, int newStock) throws SQLException {
        String sql = "UPDATE PRODUCT SET STOCK = ?, VERSION = VERSION + 1 WHERE ID = ? AND VERSION = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, newStock);
            statement.setLong(2, read.id());
            statement.setInt(3, read.version());
            return statement.executeUpdate();
        }
    }
}
