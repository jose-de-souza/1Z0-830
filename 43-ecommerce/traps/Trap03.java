// expect: throws org.h2.jdbc.JdbcSQLSyntaxErrorException
// > Syntax error in SQL statement
// options: -cp h2-2.4.240.jar
// files: h2-2.4.240.jar
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Trap03 {
    public static void main(String[] args) throws SQLException {
        try (Connection connection = DriverManager.getConnection("jdbc:h2:mem:", "sa", "")) {
            try (Statement statement = connection.createStatement()) {
                statement.executeUpdate("CREATE TABLE CUSTOMER (ID BIGINT PRIMARY KEY, NAME VARCHAR(60))");
            }
            String name = "Maeve O'Brien";
            try (Statement statement = connection.createStatement()) {
                int rows = statement.executeUpdate("INSERT INTO CUSTOMER VALUES (1, '" + name + "')");
                System.out.println("rows inserted: " + rows);
            }
        }
    }
}
