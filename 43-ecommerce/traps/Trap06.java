// expect: throws org.h2.jdbc.JdbcSQLNonTransientException
// > The object is already closed
// options: -cp h2-2.4.240.jar
// files: h2-2.4.240.jar
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Trap06 {
    static ResultSet products(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            return statement.executeQuery("SELECT NAME FROM PRODUCT ORDER BY ID");
        }
    }

    public static void main(String[] args) throws SQLException {
        try (Connection connection = DriverManager.getConnection("jdbc:h2:mem:", "sa", "")) {
            try (Statement statement = connection.createStatement()) {
                statement.executeUpdate("CREATE TABLE PRODUCT (ID BIGINT PRIMARY KEY, NAME VARCHAR(60), STOCK INTEGER)");
                statement.executeUpdate("INSERT INTO PRODUCT VALUES (1, 'Field Guide', 18)");
            }
            ResultSet rows = products(connection);
            while (rows.next()) {
                System.out.println(rows.getString("NAME"));
            }
        }
    }
}
