package XuatSac2.Entity;

public class Enrollment {
    private int studentId;
    private String studentName;
    private String courseTitle;
    private Double grade;

    public Enrollment(int studentId, String studentName, String courseTitle, Double grade) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.courseTitle = courseTitle;
        this.grade = grade;
    }

    public int getStudentId() { return studentId; }
    public String getStudentName() { return studentName; }
    public String getCourseTitle() { return courseTitle; }
    public Double getGrade() { return grade; }

    @Override
    public String toString() {
        String gradeStr = (grade == null) ? "Chưa có điểm" : String.format("%.2f", grade);
        return "Sinh viên: " + studentName + " (ID: " + studentId + ") - Khóa học: " + courseTitle + " - Điểm: " + gradeStr;
    }
}
