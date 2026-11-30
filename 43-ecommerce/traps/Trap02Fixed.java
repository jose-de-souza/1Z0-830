// expect: output
// > 18
// options: -cp h2-2.4.240.jar
// files: h2-2.4.240.jar
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Trap02Fixed {
    public static void main(String[] args) throws SQLException {
        try (Connection connection = DriverManager.getConnection("jdbc:h2:mem:", "sa", "")) {
            try (Statement statement = connection.createStatement()) {
                statement.executeUpdate("CREATE TABLE PRODUCT (ID BIGINT PRIMARY KEY, NAME VARCHAR(60), STOCK INTEGER)");
                statement.executeUpdate("INSERT INTO PRODUCT VALUES (1, 'Field Guide', 18)");
            }
            try (Statement statement = connection.createStatement();
                    ResultSet rows = statement.executeQuery("SELECT STOCK FROM PRODUCT WHERE ID = 1")) {
                if (rows.next()) {
                    System.out.println(rows.getInt("STOCK"));
                }
            }
        }
    }
}
