// expect: output
// > 0 true null
// options: -cp h2-2.4.240.jar
// files: h2-2.4.240.jar
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Q10 {
    public static void main(String[] args) throws SQLException {
        try (Connection connection = DriverManager.getConnection("jdbc:h2:mem:", "sa", "");
                Statement statement = connection.createStatement()) {
            statement.executeUpdate("CREATE TABLE PRODUCT (ID BIGINT PRIMARY KEY, STOCK INTEGER)");
            statement.executeUpdate("INSERT INTO PRODUCT VALUES (1, NULL)");
            try (ResultSet rows = statement.executeQuery("SELECT STOCK FROM PRODUCT")) {
                rows.next();
                int stock = rows.getInt("STOCK");
                boolean missing = rows.wasNull();
                Integer boxed = rows.getObject("STOCK", Integer.class);
                System.out.println(stock + " " + missing + " " + boxed);
            }
        }
    }
}
