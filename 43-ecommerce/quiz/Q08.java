// expect: output
// > failed 1
// options: -cp h2-2.4.240.jar
// files: h2-2.4.240.jar
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Q08 {
    public static void main(String[] args) throws SQLException {
        try (Connection connection = DriverManager.getConnection("jdbc:h2:mem:", "sa", "");
                Statement statement = connection.createStatement()) {
            statement.executeUpdate("CREATE TABLE PRODUCT (ID BIGINT PRIMARY KEY, STOCK INTEGER)");
            connection.setAutoCommit(false);
            try {
                statement.executeUpdate("INSERT INTO PRODUCT VALUES (1, 18)");
                statement.executeUpdate("INSERT INTO PRODUCT VALUES (1, 9)");
                statement.executeUpdate("INSERT INTO PRODUCT VALUES (2, 6)");
            } catch (SQLException exception) {
                System.out.print("failed ");
            } finally {
                connection.commit();
            }
            try (ResultSet rows = statement.executeQuery("SELECT COUNT(*) FROM PRODUCT")) {
                rows.next();
                System.out.println(rows.getInt(1));
            }
        }
    }
}
