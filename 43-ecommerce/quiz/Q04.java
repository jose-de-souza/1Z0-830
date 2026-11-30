// expect: output
// > 1 3
// options: -cp h2-2.4.240.jar
// files: h2-2.4.240.jar
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Q04 {
    public static void main(String[] args) throws SQLException {
        try (Connection connection = DriverManager.getConnection("jdbc:h2:mem:", "sa", "");
                Statement statement = connection.createStatement()) {
            statement.executeUpdate("CREATE TABLE PRODUCT (ID BIGINT PRIMARY KEY, STOCK INTEGER)");
            connection.setAutoCommit(false);
            statement.executeUpdate("INSERT INTO PRODUCT VALUES (1, 18)");
            statement.executeUpdate("INSERT INTO PRODUCT VALUES (2, 9)");
            connection.rollback();
            statement.executeUpdate("INSERT INTO PRODUCT VALUES (3, 6)");
            connection.commit();
            statement.executeUpdate("INSERT INTO PRODUCT VALUES (4, 1)");
            connection.rollback();
            try (ResultSet rows = statement.executeQuery("SELECT COUNT(*), MAX(ID) FROM PRODUCT")) {
                rows.next();
                System.out.println(rows.getInt(1) + " " + rows.getLong(2));
            }
        }
    }
}
