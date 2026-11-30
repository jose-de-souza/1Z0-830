import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Connect {
    public static void main(String[] args) throws SQLException {
        // "mem:" asks H2 for a database in memory: empty at the start, gone at the end.
        String url = "jdbc:h2:mem:";
        try (Connection connection = DriverManager.getConnection(url, "sa", "");
                Statement statement = connection.createStatement()) {
            System.out.println("connected to " + connection.getMetaData().getDatabaseProductName());

            statement.executeUpdate("CREATE TABLE PRODUCT (ID BIGINT PRIMARY KEY, NAME VARCHAR(60), STOCK INTEGER)");
            int inserted = statement.executeUpdate(
                    "INSERT INTO PRODUCT VALUES (1, 'Field Guide', 18), (2, 'Notebook', 9)");
            System.out.println("rows inserted: " + inserted);

            try (ResultSet rows = statement.executeQuery("SELECT ID, NAME, STOCK FROM PRODUCT ORDER BY ID")) {
                while (rows.next()) {
                    System.out.println(rows.getLong("ID") + " " + rows.getString("NAME") + " " + rows.getInt("STOCK"));
                }
            }
        }
    }
}
