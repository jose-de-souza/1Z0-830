// expect: output
// > 1 0 1 13 2
// options: -cp h2-2.4.240.jar
// files: h2-2.4.240.jar
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Q07 {
    public static void main(String[] args) throws SQLException {
        try (Connection connection = DriverManager.getConnection("jdbc:h2:mem:", "sa", "")) {
            try (Statement statement = connection.createStatement()) {
                statement.executeUpdate("CREATE TABLE PRODUCT (ID BIGINT PRIMARY KEY, STOCK INTEGER, VERSION INTEGER)");
                statement.executeUpdate("INSERT INTO PRODUCT VALUES (1, 18, 0)");
            }
            String sql = "UPDATE PRODUCT SET STOCK = ?, VERSION = VERSION + 1 WHERE ID = 1 AND VERSION = ?";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setInt(1, 15);
                statement.setInt(2, 0);
                int first = statement.executeUpdate();
                statement.setInt(1, 13);
                int second = statement.executeUpdate();
                statement.setInt(2, 1);
                int third = statement.executeUpdate();
                System.out.print(first + " " + second + " " + third + " ");
            }
            try (Statement statement = connection.createStatement();
                    ResultSet rows = statement.executeQuery("SELECT STOCK, VERSION FROM PRODUCT")) {
                rows.next();
                System.out.println(rows.getInt(1) + " " + rows.getInt(2));
            }
        }
    }
}
