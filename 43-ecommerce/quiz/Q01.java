// expect: output
// > -1
// > 0
// options: -cp h2-2.4.240.jar
// files: h2-2.4.240.jar
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Q01 {
    public static void main(String[] args) throws SQLException {
        try (Connection connection = DriverManager.getConnection("jdbc:h2:mem:", "sa", "");
                Statement statement = connection.createStatement()) {
            statement.executeUpdate("CREATE TABLE PRODUCT (ID BIGINT PRIMARY KEY, STOCK INTEGER)");
            statement.executeUpdate("INSERT INTO PRODUCT VALUES (1, 18)");
            try (ResultSet rows = statement.executeQuery("SELECT STOCK FROM PRODUCT WHERE ID = 2")) {
                System.out.println(rows.next() ? rows.getInt(1) : -1);
            }
            try (ResultSet rows = statement.executeQuery("SELECT COUNT(*) FROM PRODUCT WHERE ID = 2")) {
                System.out.println(rows.next() ? rows.getInt(1) : -1);
            }
        }
    }
}
