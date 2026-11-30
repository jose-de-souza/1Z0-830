// expect: output
// > true
// > 1
// options: -cp h2-2.4.240.jar
// files: h2-2.4.240.jar
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Q03 {
    private static final String URL = "jdbc:h2:mem:q03;DB_CLOSE_DELAY=-1";

    public static void main(String[] args) throws SQLException {
        try (Connection connection = DriverManager.getConnection(URL, "sa", "");
                Statement statement = connection.createStatement()) {
            statement.executeUpdate("CREATE TABLE PRODUCT (ID BIGINT PRIMARY KEY, STOCK INTEGER)");
            statement.executeUpdate("INSERT INTO PRODUCT VALUES (1, 18)");
            System.out.println(connection.getAutoCommit());
        }
        try (Connection connection = DriverManager.getConnection(URL, "sa", "");
                Statement statement = connection.createStatement();
                ResultSet rows = statement.executeQuery("SELECT COUNT(*) FROM PRODUCT")) {
            rows.next();
            System.out.println(rows.getInt(1));
        }
    }
}
