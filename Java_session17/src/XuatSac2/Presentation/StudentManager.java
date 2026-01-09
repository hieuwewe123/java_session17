package XuatSac2.Presentation;

import XuatSac2.Entity.Course;
import XuatSac2.Entity.Student;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentManager {
    private static final String URL = "jdbc:postgresql://localhost:5432/school_db";
    private static final String USER = "postgres";
    private static final String PASSWORD = "123456";

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public void addStudent(Student student) {
        String checkSql = "SELECT COUNT(*) FROM Student WHERE email = ?";
        String insertSql = "INSERT INTO Student (name, email) VALUES (?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement checkPs = conn.prepareStatement(checkSql)) {

            checkPs.setString(1, student.getEmail());
            ResultSet rs = checkPs.executeQuery();
            rs.next();
            if (rs.getInt(1) > 0) {
                System.out.println("Lỗi: Email đã tồn tại!");
                return;
            }

            try (PreparedStatement insertPs = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                insertPs.setString(1, student.getName());
                insertPs.setString(2, student.getEmail());
                insertPs.executeUpdate();

                ResultSet generatedKeys = insertPs.getGeneratedKeys();
                if (generatedKeys.next()) {
                    student.setId(generatedKeys.getInt(1)); // PostgreSQL trả về cột "id"
                }
                System.out.println("Thêm sinh viên thành công: " + student);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void addCourse(Course course) {
        String checkSql = "SELECT COUNT(*) FROM Course WHERE title = ?";
        String insertSql = "INSERT INTO Course (title, credits) VALUES (?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement checkPs = conn.prepareStatement(checkSql)) {

            checkPs.setString(1, course.getTitle());
            ResultSet rs = checkPs.executeQuery();
            rs.next();
            if (rs.getInt(1) > 0) {
                System.out.println("Lỗi: Tiêu đề khóa học đã tồn tại!");
                return;
            }

            try (PreparedStatement insertPs = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                insertPs.setString(1, course.getTitle());
                insertPs.setInt(2, course.getCredits());
                insertPs.executeUpdate();

                ResultSet generatedKeys = insertPs.getGeneratedKeys();
                if (generatedKeys.next()) {
                    course.setId(generatedKeys.getInt(1));
                }
                System.out.println("Thêm khóa học thành công: " + course);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void enrollStudent(int studentId, int courseId) {
        String checkStudent = "SELECT COUNT(*) FROM Student WHERE id = ?";
        String checkCourse = "SELECT COUNT(*) FROM Course WHERE id = ?";
        String checkEnroll = "SELECT COUNT(*) FROM Enrollment WHERE student_id = ? AND course_id = ?";
        String insertSql = "INSERT INTO Enrollment (student_id, course_id) VALUES (?, ?)";

        try (Connection conn = getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(checkStudent)) {
                ps.setInt(1, studentId);
                ResultSet rs = ps.executeQuery();
                rs.next();
                if (rs.getInt(1) == 0) {
                    System.out.println("Lỗi: Sinh viên ID " + studentId + " không tồn tại!");
                    return;
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(checkCourse)) {
                ps.setInt(1, courseId);
                ResultSet rs = ps.executeQuery();
                rs.next();
                if (rs.getInt(1) == 0) {
                    System.out.println("Lỗi: Khóa học ID " + courseId + " không tồn tại!");
                    return;
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(checkEnroll)) {
                ps.setInt(1, studentId);
                ps.setInt(2, courseId);
                ResultSet rs = ps.executeQuery();
                rs.next();
                if (rs.getInt(1) > 0) {
                    System.out.println("Lỗi: Sinh viên đã ghi danh khóa học này rồi!");
                    return;
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                ps.setInt(1, studentId);
                ps.setInt(2, courseId);
                ps.executeUpdate();
                System.out.println("Ghi danh thành công sinh viên ID " + studentId + " vào khóa học ID " + courseId);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void listStudentsAndGrades() {
        String sql = """
            SELECT s.id AS student_id, s.name AS student_name, c.title AS course_title, e.grade
            FROM Student s
            LEFT JOIN Enrollment e ON s.id = e.student_id
            LEFT JOIN Course c ON e.course_id = c.id
            ORDER BY s.id, c.title
            """;

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            int currentStudentId = -1;
            boolean hasData = false;
            while (rs.next()) {
                hasData = true;
                int studentId = rs.getInt("student_id");
                if (studentId != currentStudentId) {
                    if (currentStudentId != -1) System.out.println();
                    System.out.println("Sinh viên: " + rs.getString("student_name") + " (ID: " + studentId + ")");
                    currentStudentId = studentId;
                }
                String courseTitle = rs.getString("course_title");
                Double grade = rs.getObject("grade") == null ? null : rs.getDouble("grade");
                String gradeStr = (grade == null) ? "Chưa có điểm" : String.format("%.2f", grade);

                if (courseTitle != null) {
                    System.out.println("    - Khóa học: " + courseTitle + " | Điểm: " + gradeStr);
                }
            }
            if (!hasData) {
                System.out.println("Chưa có sinh viên nào.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateStudentGrade(int studentId, int courseId, double grade) {
        if (grade < 0 || grade > 10) {
            System.out.println("Lỗi: Điểm phải từ 0 đến 10!");
            return;
        }

        String sql = "UPDATE Enrollment SET grade = ? WHERE student_id = ? AND course_id = ?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDouble(1, grade);
            ps.setInt(2, studentId);
            ps.setInt(3, courseId);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("Cập nhật điểm thành công: " + grade + " cho sinh viên ID " + studentId + " trong khóa học ID " + courseId);
            } else {
                System.out.println("Lỗi: Không tìm thấy bản ghi ghi danh tương ứng!");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
