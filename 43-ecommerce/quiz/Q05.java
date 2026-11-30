// expect: output
// > Notebook;Field Guide;Notebook;
// options: -cp h2-2.4.240.jar
// files: h2-2.4.240.jar
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Q05 {
    public static void main(String[] args) throws SQLException {
        try (Connection connection = DriverManager.getConnection("jdbc:h2:mem:", "sa", "")) {
            try (Statement statement = connection.createStatement()) {
                statement.executeUpdate("CREATE TABLE PRODUCT (ID BIGINT PRIMARY KEY, NAME VARCHAR(60), STOCK INTEGER)");
                statement.executeUpdate("INSERT INTO PRODUCT VALUES (1, 'Field Guide', 18), (2, 'Notebook', 9)");
            }
            String sql = "SELECT NAME FROM PRODUCT WHERE STOCK > ? AND ID <> ? ORDER BY ID";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setLong(2, 1);
                statement.setInt(1, 5);
                try (ResultSet rows = statement.executeQuery()) {
                    while (rows.next()) {
                        System.out.print(rows.getString(1) + ";");
                    }
                }
                statement.setLong(2, 7);
                try (ResultSet rows = statement.executeQuery()) {
                    while (rows.next()) {
                        System.out.print(rows.getString(1) + ";");
                    }
                }
            }
            System.out.println();
        }
    }
}
