/*import java.sql.Connection;

public class Main {
    public static void main(String[] args) {

        Connection con = DBConnection.getConnection();

        QuizService quiz=new QuizService();
        quiz.startQuiz();
        if (con != null) {
            System.out.println("Database Connected Successfully ");
            
        } else {
            System.out.println("Connection Failed ");
        }
    }
}*/

import java.sql.Connection;

public class Main {
    public static void main(String[] args) {

        Connection con = DBConnection.getConnection();

        if (con == null) {
            System.out.println("Connection Failed");
            return;
        }

        new QuizService(con);
    }
}