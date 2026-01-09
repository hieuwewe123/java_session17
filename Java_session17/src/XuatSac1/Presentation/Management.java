package XuatSac1.Presentation;

import XuatSac1.Entity.Employee;
import XuatSac1.Entity.Project;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Management {
    private static final String URL = "jdbc:postgresql://localhost:5432/company_db";
    private static final String USER = "postgres";
    private static final String PASSWORD = "123456";

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public void addEmployee(Employee emp) {
        String checkSql = "SELECT COUNT(*) FROM employee WHERE name = ?";
        String insertSql = "INSERT INTO employee (name, department, salary) VALUES (?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement checkPs = conn.prepareStatement(checkSql)) {

            checkPs.setString(1, emp.getName());
            ResultSet rs = checkPs.executeQuery();
            rs.next();
            if (rs.getInt(1) > 0) {
                System.out.println("Lỗi: Tên nhân viên đã tồn tại!");
                return;
            }

            try (PreparedStatement ps = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, emp.getName());
                ps.setString(2, emp.getDepartment());
                ps.setDouble(3, emp.getSalary());
                ps.executeUpdate();

                ResultSet keys = ps.getGeneratedKeys();
                if (keys.next()) {
                    emp.setId(keys.getInt(1));
                }
                System.out.println("Thêm nhân viên thành công: " + emp);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void addProject(Project proj) {
        String checkSql = "SELECT COUNT(*) FROM project WHERE name = ?";
        String insertSql = "INSERT INTO project (name, budget) VALUES (?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement checkPs = conn.prepareStatement(checkSql)) {

            checkPs.setString(1, proj.getName());
            ResultSet rs = checkPs.executeQuery();
            rs.next();
            if (rs.getInt(1) > 0) {
                System.out.println("Lỗi: Tên dự án đã tồn tại!");
                return;
            }

            try (PreparedStatement ps = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, proj.getName());
                ps.setDouble(2, proj.getBudget());
                ps.executeUpdate();

                ResultSet keys = ps.getGeneratedKeys();
                if (keys.next()) {
                    proj.setId(keys.getInt(1));
                }
                System.out.println("Thêm dự án thành công: " + proj);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void assignEmployeeToProject(int empId, int projId, String role) {
        String checkEmp = "SELECT COUNT(*) FROM employee WHERE id = ?";
        String checkProj = "SELECT COUNT(*) FROM project WHERE id = ?";
        String checkAssign = "SELECT COUNT(*) FROM assignment WHERE employee_id = ? AND project_id = ?";
        String insertSql = "INSERT INTO assignment (employee_id, project_id, role) VALUES (?, ?, ?)";

        try (Connection conn = getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(checkEmp)) {
                ps.setInt(1, empId);
                ResultSet rs = ps.executeQuery();
                rs.next();
                if (rs.getInt(1) == 0) {
                    System.out.println("Lỗi: Nhân viên ID " + empId + " không tồn tại!");
                    return;
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(checkProj)) {
                ps.setInt(1, projId);
                ResultSet rs = ps.executeQuery();
                rs.next();
                if (rs.getInt(1) == 0) {
                    System.out.println("Lỗi: Dự án ID " + projId + " không tồn tại!");
                    return;
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(checkAssign)) {
                ps.setInt(1, empId);
                ps.setInt(2, projId);
                ResultSet rs = ps.executeQuery();
                rs.next();
                if (rs.getInt(1) > 0) {
                    System.out.println("Lỗi: Nhân viên đã được gán vào dự án này!");
                    return;
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                ps.setInt(1, empId);
                ps.setInt(2, projId);
                ps.setString(3, role);
                ps.executeUpdate();
                System.out.println("Gán thành công nhân viên ID " + empId + " vào dự án ID " + projId + " với vai trò: " + role);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void listEmployeesAndProjects() {
        String sql = """
            SELECT e.id AS emp_id, e.name AS emp_name, p.name AS proj_name, a.role
            FROM employee e
            LEFT JOIN assignment a ON e.id = a.employee_id
            LEFT JOIN project p ON a.project_id = p.id
            ORDER BY e.id, p.name
            """;

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            int currentEmpId = -1;
            boolean hasData = false;
            while (rs.next()) {
                hasData = true;
                int empId = rs.getInt("emp_id");
                if (empId != currentEmpId) {
                    if (currentEmpId != -1) System.out.println();
                    System.out.println("Nhân viên: " + rs.getString("emp_name") + " (ID: " + empId + ")");
                    currentEmpId = empId;
                }
                String projName = rs.getString("proj_name");
                String role = rs.getString("role");
                if (projName != null) {
                    System.out.println("    - Dự án: " + projName + " | Vai trò: " + role);
                }
            }
            if (!hasData) {
                System.out.println("Chưa có nhân viên nào.");
            } else if (currentEmpId != -1) {
                System.out.println("\n(Nhân viên chưa gán dự án sẽ không hiển thị dự án)");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateEmployeeSalary(int empId, double newSalary) {
        if (newSalary < 0) {
            System.out.println("Lỗi: Lương không được âm!");
            return;
        }

        String sql = "UPDATE employee SET salary = ? WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDouble(1, newSalary);
            ps.setInt(2, empId);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("Cập nhật lương thành công cho nhân viên ID " + empId + ": " + newSalary);
            } else {
                System.out.println("Lỗi: Không tìm thấy nhân viên ID " + empId);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}