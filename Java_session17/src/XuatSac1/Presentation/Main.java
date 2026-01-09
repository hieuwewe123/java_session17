package XuatSac1.Presentation;

import XuatSac1.Entity.Employee;
import XuatSac1.Entity.Project;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Management manager = new Management();
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n=== QUẢN LÝ NHÂN VIÊN & DỰ ÁN ===");
            System.out.println("1. Thêm nhân viên");
            System.out.println("2. Thêm dự án");
            System.out.println("3. Gán nhân viên vào dự án");
            System.out.println("4. Hiển thị nhân viên & dự án");
            System.out.println("5. Cập nhật lương nhân viên");
            System.out.println("0. Thoát");
            System.out.print("Chọn: ");

            int choice = readInt(sc);
            if (choice == -1) continue;

            switch (choice) {
                case 1:
                    System.out.print("Tên: ");
                    String name = sc.nextLine().trim();
                    if (name.isEmpty()) { System.out.println("Tên không được trống!"); break; }
                    System.out.print("Phòng ban: ");
                    String dept = sc.nextLine().trim();
                    if (dept.isEmpty()) { System.out.println("Phòng ban không được trống!"); break; }
                    System.out.print("Lương: ");
                    double salary = readDouble(sc);
                    if (salary < 0) break;
                    manager.addEmployee(new Employee(name, dept, salary));
                    break;

                case 2:
                    System.out.print("Tên dự án: ");
                    String projName = sc.nextLine().trim();
                    if (projName.isEmpty()) { System.out.println("Tên không được trống!"); break; }
                    System.out.print("Ngân sách: ");
                    double budget = readDouble(sc);
                    if (budget < 0) break;
                    manager.addProject(new Project(projName, budget));
                    break;

                case 3:
                    System.out.print("ID nhân viên: ");
                    int empId = readInt(sc);
                    if (empId <= 0) break;
                    System.out.print("ID dự án: ");
                    int projId = readInt(sc);
                    if (projId <= 0) break;
                    System.out.print("Vai trò: ");
                    String role = sc.nextLine().trim();
                    if (role.isEmpty()) { System.out.println("Vai trò không được trống!"); break; }
                    manager.assignEmployeeToProject(empId, projId, role);
                    break;

                case 4:
                    manager.listEmployeesAndProjects();
                    break;

                case 5:
                    System.out.print("ID nhân viên: ");
                    empId = readInt(sc);
                    if (empId <= 0) break;
                    System.out.print("Lương mới: ");
                    double newSalary = readDouble(sc);
                    if (newSalary < 0) break;
                    manager.updateEmployeeSalary(empId, newSalary);
                    break;

                case 0:
                    System.out.println("Tạm biệt!");
                    sc.close();
                    return;

                default:
                    System.out.println("Lựa chọn không hợp lệ!");
            }
        }
    }

    private static int readInt(Scanner sc) {
        try {
            return Integer.parseInt(sc.nextLine().trim());
        } catch (Exception e) {
            System.out.println("Vui lòng nhập số nguyên!");
            return -1;
        }
    }

    private static double readDouble(Scanner sc) {
        try {
            return Double.parseDouble(sc.nextLine().trim());
        } catch (Exception e) {
            System.out.println("Vui lòng nhập số hợp lệ!");
            return -1;
        }
    }
}
