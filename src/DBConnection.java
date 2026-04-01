import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {

    private static final String URL = "jdbc:mysql://localhost:3307/quiz_db";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    public static Connection getConnection() {

        try {
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (Exception e) {
            System.out.println(" Database Connection Failed!");
            e.printStackTrace();
            return null;
        }
    }
}




  /* 
      public static Connection getConnection()  {
      try {
            return DriverManager.getConnection(
                "jdbc:mysql://localhost:3307/quiz_db",
                "root",
                "" // change password if needed
            );
        } catch (Exception e) {
            System.out.println("Connection Failed!");
            e.printStackTrace();
            return null;
        }
    }
}*/