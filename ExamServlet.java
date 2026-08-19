package exam;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/ExamServlet")
public class ExamServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    // Answer Key for Questions 1 to 25
    private static final String[] ANSWER_KEY = {
        "A", "A", "A", "A", "A", 
        "A", "A", "A", "A", "A", 
        "A", "A", "A", "A", "A", 
        "A", "A", "A", "A", "A", 
        "A", "A", "A", "A", "A"
    };

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        String studentName = request.getParameter("studentName");
        int score = 0;
        int totalQuestions = ANSWER_KEY.length;

        // Calculate score
        for (int i = 1; i <= totalQuestions; i++) {
            String selectedOption = request.getParameter("q" + i);
            if (selectedOption != null && selectedOption.equalsIgnoreCase(ANSWER_KEY[i - 1])) {
                score++;
            }
        }

        // Calculate percentage and grade
        double percentage = (score * 100.0) / totalQuestions;
        String grade;
        if (percentage >= 90) {
            grade = "A+";
        } else if (percentage >= 75) {
            grade = "A";
        } else if (percentage >= 60) {
            grade = "B";
        } else if (percentage >= 50) {
            grade = "C";
        } else if (percentage >= 40) {
            grade = "D";
        } else {
            grade = "F";
        }

        // Insert into Database (Matched to table 'results')
        boolean isSaved = false;
        String sql = "INSERT INTO results (student_name, score, percentage, grade) VALUES (?, ?, ?, ?)";

        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (con != null) {
                ps.setString(1, studentName);
                ps.setInt(2, score);
                ps.setDouble(3, percentage);
                ps.setString(4, grade);

                int rowsInserted = ps.executeUpdate();
                if (rowsInserted > 0) {
                    isSaved = true;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Render result page
        out.println("<!DOCTYPE html>");
        out.println("<html><head><title>Exam Result</title>");
        out.println("<style>");
        out.println("body { font-family: Arial, sans-serif; background: #f4f6f9; display: flex; justify-content: center; align-items: center; height: 100vh; margin: 0; }");
        out.println(".card { background: #fff; padding: 40px; border-radius: 10px; box-shadow: 0 4px 12px rgba(0,0,0,0.1); text-align: center; max-width: 450px; width: 100%; }");
        out.println("h2 { color: #2b6cb0; margin-bottom: 10px; }");
        out.println(".score { font-size: 28px; font-weight: bold; color: #2d3748; margin: 15px 0; }");
        out.println(".details { font-size: 16px; color: #4a5568; margin-bottom: 15px; }");
        out.println(".status { color: " + (isSaved ? "green" : "red") + "; font-weight: bold; }");
        out.println("a { display: inline-block; margin-top: 20px; text-decoration: none; color: #2b6cb0; font-weight: bold; }");
        out.println("</style></head><body>");

        out.println("<div class='card'>");
        out.println("<h2>Exam Completed</h2>");
        out.println("<p>Student: <b>" + studentName + "</b></p>");
        out.println("<div class='score'>Score: " + score + " / " + totalQuestions + "</div>");
        out.println("<div class='details'>Percentage: " + String.format("%.2f", percentage) + "% | Grade: <b>" + grade + "</b></div>");
        
        if (isSaved) {
            out.println("<p class='status'>Result saved to database successfully!</p>");
        } else {
            out.println("<p class='status'>Failed to save result to database. Check server console logs.</p>");
        }

        out.println("<a href='index.html'>Take Exam Again</a>");
        out.println("</div></body></html>");
    }
}