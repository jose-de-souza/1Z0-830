import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Prepared {
    public static void main(String[] args) throws SQLException {
        try (Connection connection = DriverManager.getConnection("jdbc:h2:mem:", "sa", "")) {
            try (Statement statement = connection.createStatement()) {
                statement.executeUpdate("CREATE TABLE CUSTOMER (ID BIGINT PRIMARY KEY, EMAIL VARCHAR(80))");
                statement.executeUpdate("INSERT INTO CUSTOMER VALUES (1, 'ada@example.test'), (2, 'grace@example.test')");
            }
            // What a visitor could type into a search field.
            String typed = "nobody' OR 'a' = 'a";

            String glued = "SELECT COUNT(*) FROM CUSTOMER WHERE EMAIL = '" + typed + "'";
            try (Statement statement = connection.createStatement(); ResultSet rows = statement.executeQuery(glued)) {
                rows.next();
                System.out.println("glued into the SQL text: " + rows.getInt(1) + " rows");
            }

            String sql = "SELECT COUNT(*) FROM CUSTOMER WHERE EMAIL = ?";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, typed);
                try (ResultSet rows = statement.executeQuery()) {
                    rows.next();
                    System.out.println("bound to a placeholder:  " + rows.getInt(1) + " rows");
                }
                // The same statement again, with another value.
                statement.setString(1, "ada@example.test");
                try (ResultSet rows = statement.executeQuery()) {
                    rows.next();
                    System.out.println("bound to a placeholder:  " + rows.getInt(1) + " row for ada");
                }
            }
        }
    }
}
