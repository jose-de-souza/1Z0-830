// expect: output
// > Field Guide
// options: -cp h2-2.4.240.jar
// files: h2-2.4.240.jar
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class Trap06Fixed {
    static List<String> products(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement();
                ResultSet rows = statement.executeQuery("SELECT NAME FROM PRODUCT ORDER BY ID")) {
            List<String> names = new ArrayList<>();
            while (rows.next()) {
                names.add(rows.getString("NAME"));
            }
            return names;
        }
    }

    public static void main(String[] args) throws SQLException {
        try (Connection connection = DriverManager.getConnection("jdbc:h2:mem:", "sa", "")) {
            try (Statement statement = connection.createStatement()) {
                statement.executeUpdate("CREATE TABLE PRODUCT (ID BIGINT PRIMARY KEY, NAME VARCHAR(60), STOCK INTEGER)");
                statement.executeUpdate("INSERT INTO PRODUCT VALUES (1, 'Field Guide', 18)");
            }
            for (String name : products(connection)) {
                System.out.println(name);
            }
        }
    }
}
