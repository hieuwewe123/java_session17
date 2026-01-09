package XuatSac2.Presentation;

import XuatSac2.Entity.Course;
import XuatSac2.Entity.Student;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        StudentManager manager = new StudentManager();
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n=== QUẢN LÝ SINH VIÊN VÀ KHÓA HỌC ===");
            System.out.println("1. Thêm sinh viên");
            System.out.println("2. Thêm khóa học");
            System.out.println("3. Ghi danh sinh viên vào khóa học");
            System.out.println("4. Hiển thị sinh viên và điểm");
            System.out.println("5. Cập nhật điểm cho sinh viên");
            System.out.println("0. Thoát");
            System.out.print("Chọn chức năng: ");

            int choice = -1;
            try {
                choice = Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Vui lòng nhập số!");
                continue;
            }

            switch (choice) {
                case 1:
                    System.out.print("Nhập tên sinh viên: ");
                    String name = sc.nextLine().trim();
                    if (name.isEmpty()) { System.out.println("Tên không được để trống!"); break; }
                    System.out.print("Nhập email: ");
                    String email = sc.nextLine().trim();
                    if (email.isEmpty()) { System.out.println("Email không được để trống!"); break; }
                    manager.addStudent(new Student(name, email));
                    break;

                case 2:
                    System.out.print("Nhập tiêu đề khóa học: ");
                    String title = sc.nextLine().trim();
                    if (title.isEmpty()) { System.out.println("Tiêu đề không được để trống!"); break; }
                    System.out.print("Nhập số tín chỉ: ");
                    int credits = -1;
                    try {
                        credits = Integer.parseInt(sc.nextLine());
                        if (credits <= 0) throw new Exception();
                    } catch (Exception e) {
                        System.out.println("Số tín chỉ phải là số dương!");
                        break;
                    }
                    manager.addCourse(new Course(title, credits));
                    break;

                case 3:
                    System.out.print("Nhập ID sinh viên: ");
                    int studentId = readInt(sc);
                    if (studentId <= 0) break;
                    System.out.print("Nhập ID khóa học: ");
                    int courseId = readInt(sc);
                    if (courseId <= 0) break;
                    manager.enrollStudent(studentId, courseId);
                    break;

                case 4:
                    manager.listStudentsAndGrades();
                    break;

                case 5:
                    System.out.print("Nhập ID sinh viên: ");
                    studentId = readInt(sc);
                    if (studentId <= 0) break;
                    System.out.print("Nhập ID khóa học: ");
                    courseId = readInt(sc);
                    if (courseId <= 0) break;
                    System.out.print("Nhập điểm (0-10): ");
                    double grade = -1;
                    try {
                        grade = Double.parseDouble(sc.nextLine());
                    } catch (Exception e) {
                        System.out.println("Điểm phải là số!");
                        break;
                    }
                    manager.updateStudentGrade(studentId, courseId, grade);
                    break;

                case 0:
                    System.out.println("Tạm biệt!");
                    sc.close();
                    return;

                default:
                    System.out.println("Chức năng không hợp lệ!");
            }
        }
    }

    private static int readInt(Scanner sc) {
        try {
            return Integer.parseInt(sc.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("ID phải là số nguyên dương!");
            return -1;
        }
    }
}
