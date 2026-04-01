import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;

public class QuizService {

    private Connection con;

    JFrame frame;
    JLabel questionLabel, timerLabel;
    JButton[] options = new JButton[4];

    ArrayList<Question> questionList = new ArrayList<>();

    int current = 0;
    int score = 0;
    int timeLeft = 10;
    javax.swing.Timer timer;
    String username;

    boolean answered = false;

    // Question Model
    class Question {
        String q, A, B, C, D;
        char correct;

        Question(String q, String A, String B, String C, String D, char correct) {
            this.q = q;
            this.A = A;
            this.B = B;
            this.C = C;
            this.D = D;
            this.correct = correct;
        }
    }

    // Constructor
    public QuizService(Connection con) {
        this.con = con;

        username = getUsername(); //  custom input

        loadQuestions();
        createUI();
        loadQuestion();
    }

    //  CUSTOM BIG INPUT DIALOG
    String getUsername() {

        JTextField nameField = new JTextField();
        nameField.setFont(new Font("Arial", Font.BOLD, 18));

        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JLabel label = new JLabel("Enter your name:");
        label.setFont(new Font("Arial", Font.BOLD, 20));

        panel.add(label, BorderLayout.NORTH);
        panel.add(nameField, BorderLayout.CENTER);
        panel.setPreferredSize(new Dimension(200, 80)); // bigger size

        int result = JOptionPane.showConfirmDialog(
                null,
                panel,
                "Welcome to Quiz App",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION) {
            String name = nameField.getText().trim();
            if (!name.isEmpty()) {
                return name;
            }
        }

        return "Guest";
    }

    //  UI Setup
    void createUI() {

        frame = new JFrame("Quiz App");
        frame.setSize(700, 500);
        frame.setLayout(new BorderLayout(15, 15));
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        frame.getContentPane().setBackground(Color.WHITE);

        questionLabel = new JLabel("", JLabel.CENTER);
        questionLabel.setFont(new Font("Arial", Font.BOLD, 22));

        timerLabel = new JLabel("Time: 10", JLabel.CENTER);
        timerLabel.setFont(new Font("Arial", Font.BOLD, 18));
        timerLabel.setForeground(Color.RED);

        JPanel panel = new JPanel(new GridLayout(4, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));

        for (int i = 0; i < 4; i++) {
            options[i] = new JButton();
            int index = i;

            options[i].setFont(new Font("Arial", Font.BOLD, 16));
            options[i].setBackground(new Color(70, 130, 180));
            options[i].setForeground(Color.WHITE);

            options[i].addActionListener(e -> checkAnswer(index));
            panel.add(options[i]);
        }

        frame.add(timerLabel, BorderLayout.NORTH);
        frame.add(questionLabel, BorderLayout.CENTER);
        frame.add(panel, BorderLayout.SOUTH);

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    // Load questions
    void loadQuestions() {
        try {
            Statement stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM questions");

            while (rs.next()) {
                questionList.add(new Question(
                        rs.getString("question"),
                        rs.getString("optionA"),
                        rs.getString("optionB"),
                        rs.getString("optionC"),
                        rs.getString("optionD"),
                        rs.getString("correctAnswer").charAt(0)
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Load question
    void loadQuestion() {

        if (timer != null) {
            timer.stop();
        }

        answered = false;

        if (current >= questionList.size()) {
            saveScore();
            showScoreboard();
            return;
        }

        Question q = questionList.get(current);

        questionLabel.setText("<html><div style='text-align:center;'>" + q.q + "</div></html>");

        options[0].setText("A. " + q.A);
        options[1].setText("B. " + q.B);
        options[2].setText("C. " + q.C);
        options[3].setText("D. " + q.D);

        startTimer();
    }

    // Timer
    void startTimer() {

        timeLeft = 10;
        timerLabel.setText("Time: " + timeLeft);

        timer = new javax.swing.Timer(1000, e -> {

            if (answered) {
                timer.stop();
                return;
            }

            timeLeft--;
            timerLabel.setText("Time: " + timeLeft);

            if (timeLeft == 0) {
                answered = true;
                timer.stop();

                JOptionPane.showMessageDialog(frame, "Time's up!");
                current++;
                loadQuestion();
            }
        });

        timer.start();
    }

    // Check answer
    void checkAnswer(int index) {

        if (answered) return;

        answered = true;

        if (timer != null) {
            timer.stop();
        }

        Question q = questionList.get(current);
        char selected = (char) ('A' + index);

        if (selected == q.correct) {
            score++;
            JOptionPane.showMessageDialog(frame, " Correct!");
        } else {
            JOptionPane.showMessageDialog(frame, " Wrong!");
        }

        current++;
        loadQuestion();
    }

    // Save score
    void saveScore() {
        try {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO scores(username, score) VALUES(?, ?)"
            );

            ps.setString(1, username);
            ps.setInt(2, score);
            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Scoreboard
    void showScoreboard() {

        StringBuilder sb = new StringBuilder(" Scoreboard\n\n");

        try {
            Statement stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery(
                    "SELECT * FROM scores ORDER BY score DESC LIMIT 5"
            );

            while (rs.next()) {
                sb.append(rs.getString("username"))
                  .append(" : ")
                  .append(rs.getInt("score"))
                  .append("\n");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        JOptionPane.showMessageDialog(frame, sb.toString());
        System.exit(0);
    }
}