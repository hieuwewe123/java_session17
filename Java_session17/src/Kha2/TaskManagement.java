package Kha2;

import java.sql.*;

public class TaskManagement {
    private static final String URL = "jdbc:postgresql://localhost:5432/todo_db";
    private static final String USER = "postgres";
    private static final String PASSWORD = "123456";

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // 1. Thêm công việc
    public void addTask(String taskName, String status) {
        String sql = "{ ? = call add_task(?, ?) }";

        try (Connection conn = getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.registerOutParameter(1, Types.INTEGER);
            cs.setString(2, taskName);
            cs.setString(3, status);

            cs.execute();

            int newId = cs.getInt(1);
            System.out.println("Thêm công việc thành công! ID mới: " + newId);
        } catch (SQLException e) {
            System.out.println("Lỗi khi thêm công việc: " + e.getMessage());
        }
    }

    // 2. Liệt kê công việc
    public void listTasks() {
        String sql = "{ ? = call list_tasks() }";

        try (Connection conn = getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.registerOutParameter(1, Types.REF_CURSOR);
            cs.execute();

            try (ResultSet rs = (ResultSet) cs.getObject(1)) {
                System.out.println("\n=== DANH SÁCH CÔNG VIỆC ===");
                System.out.printf("%-5s %-40s %-20s%n", "ID", "Tên công việc", "Trạng thái");
                System.out.println("-------------------------------------------------------------");

                boolean hasData = false;
                while (rs.next()) {
                    hasData = true;
                    System.out.printf("%-5d %-40s %-20s%n",
                            rs.getInt("id"),
                            rs.getString("task_name"),
                            rs.getString("status"));
                }
                if (!hasData) {
                    System.out.println("Chưa có công việc nào.");
                }
            }
        } catch (SQLException e) {
            System.out.println("Lỗi khi liệt kê: " + e.getMessage());
        }
    }

    // 3. Cập nhật trạng thái
    public void updateTaskStatus(int taskId, String status) {
        String sql = "{ ? = call update_task_status(?, ?) }";

        try (Connection conn = getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.registerOutParameter(1, Types.BOOLEAN);
            cs.setInt(2, taskId);
            cs.setString(3, status);
            cs.execute();

            boolean success = cs.getBoolean(1);
            if (success) {
                System.out.println("Cập nhật trạng thái công việc ID " + taskId + " thành công!");
            } else {
                System.out.println("Không tìm thấy công việc với ID " + taskId);
            }
        } catch (SQLException e) {
            System.out.println("Lỗi khi cập nhật: " + e.getMessage());
        }
    }

    // 4. Xóa công việc
    public void deleteTask(int taskId) {
        String sql = "{ ? = call delete_task(?) }";

        try (Connection conn = getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.registerOutParameter(1, Types.BOOLEAN);
            cs.setInt(2, taskId);
            cs.execute();

            if (cs.getBoolean(1)) {
                System.out.println("Xóa công việc ID " + taskId + " thành công!");
            } else {
                System.out.println("Không tìm thấy công việc với ID " + taskId);
            }
        } catch (SQLException e) {
            System.out.println("Lỗi khi xóa: " + e.getMessage());
        }
    }

    // 5. Tìm kiếm theo tên
    public void searchTaskByName(String keyword) {
        String sql = "{ ? = call search_task_by_name(?) }";

        try (Connection conn = getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.registerOutParameter(1, Types.REF_CURSOR);
            cs.setString(2, keyword);
            cs.execute();

            try (ResultSet rs = (ResultSet) cs.getObject(1)) {
                System.out.println("\n=== KẾT QUẢ TÌM KIẾM: \"" + keyword + "\" ===");
                System.out.printf("%-5s %-40s %-20s%n", "ID", "Tên công việc", "Trạng thái");
                System.out.println("-------------------------------------------------------------");

                boolean found = false;
                while (rs.next()) {
                    found = true;
                    System.out.printf("%-5d %-40s %-20s%n",
                            rs.getInt("id"),
                            rs.getString("task_name"),
                            rs.getString("status"));
                }
                if (!found) {
                    System.out.println("Không tìm thấy công việc nào chứa \"" + keyword + "\"");
                }
            }
        } catch (SQLException e) {
            System.out.println("Lỗi khi tìm kiếm: " + e.getMessage());
        }
    }

    // 6. Thống kê
    public void taskStatistics() {
        String sql = "{ call task_statistics(?, ?, ?) }";

        try (Connection conn = getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.registerOutParameter(1, Types.INTEGER); // total
            cs.registerOutParameter(2, Types.INTEGER); // completed
            cs.registerOutParameter(3, Types.INTEGER); // pending

            cs.execute();

            int total = cs.getInt(1);
            int completed = cs.getInt(2);
            int pending = cs.getInt(3);

            System.out.println("\n=== THỐNG KÊ CÔNG VIỆC ===");
            System.out.println("Tổng số công việc       : " + total);
            System.out.println("Đã hoàn thành           : " + completed);
            System.out.println("Chưa hoàn thành         : " + pending);
            System.out.println("Tỷ lệ hoàn thành        : " +
                    (total == 0 ? 0 : String.format("%.2f", (double)completed / total * 100)) + "%");
        } catch (SQLException e) {
            System.out.println("Lỗi khi thống kê: " + e.getMessage());
        }
    }
}