// expect: output
// > 3 0 2
// options: -cp h2-2.4.240.jar
// files: h2-2.4.240.jar
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Q02 {
    public static void main(String[] args) throws SQLException {
        try (Connection connection = DriverManager.getConnection("jdbc:h2:mem:", "sa", "");
                Statement statement = connection.createStatement()) {
            statement.executeUpdate("CREATE TABLE PRODUCT (ID BIGINT PRIMARY KEY, STOCK INTEGER)");
            int inserted = statement.executeUpdate("INSERT INTO PRODUCT VALUES (1, 18), (2, 9), (3, 6)");
            int updated = statement.executeUpdate("UPDATE PRODUCT SET STOCK = 0 WHERE STOCK > 100");
            int deleted = statement.executeUpdate("DELETE FROM PRODUCT WHERE STOCK < 10");
            System.out.println(inserted + " " + updated + " " + deleted);
        }
    }
}
