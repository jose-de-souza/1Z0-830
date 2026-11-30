// expect: does not compile
// message: unreported exception SQLException
// options: -cp h2-2.4.240.jar
// files: h2-2.4.240.jar
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class Q06 {
    static int stock(Connection connection, long id) {
        try (Statement statement = connection.createStatement();
                ResultSet rows = statement.executeQuery("SELECT STOCK FROM PRODUCT WHERE ID = " + id)) {
            return rows.next() ? rows.getInt(1) : 0;
        } catch (RuntimeException exception) {
            return -1;
        }
    }

    public static void main(String[] args) throws Exception {
        try (Connection connection = DriverManager.getConnection("jdbc:h2:mem:", "sa", "")) {
            System.out.println(stock(connection, 1));
        }
    }
}
