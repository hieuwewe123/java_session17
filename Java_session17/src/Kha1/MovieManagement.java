package Kha1;

import java.sql.*;

public class MovieManagement {
    private static final String URL = "jdbc:postgresql://localhost:5432/cinema_db";
    private static final String USER = "postgres";
    private static final String PASSWORD = "123456";

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // 1. Thêm phim mới
    public void addMovie(String title, String director, int year) {
        String sql = "{ ? = call add_movie(?, ?, ?) }";

        try (Connection conn = getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.registerOutParameter(1, Types.INTEGER);
            cs.setString(2, title);
            cs.setString(3, director);
            cs.setInt(4, year);

            cs.execute();

            int newId = cs.getInt(1);
            System.out.println("Thêm phim thành công! ID mới: " + newId);
        } catch (SQLException e) {
            System.out.println("Lỗi khi thêm phim: " + e.getMessage());
        }
    }

    // 2. Liệt kê tất cả phim
    public void listMovies() {
        String sql = "{ ? = call list_movies() }";

        try (Connection conn = getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.registerOutParameter(1, Types.REF_CURSOR);
            cs.execute();

            try (ResultSet rs = (ResultSet) cs.getObject(1)) {
                System.out.println("\n=== DANH SÁCH PHIM ===");
                System.out.printf("%-5s %-40s %-25s %-6s%n", "ID", "Tiêu đề", "Đạo diễn", "Năm");
                System.out.println("--------------------------------------------------------------------------------");

                boolean hasData = false;
                while (rs.next()) {
                    hasData = true;
                    System.out.printf("%-5d %-40s %-25s %-6d%n",
                            rs.getInt("id"),
                            rs.getString("title"),
                            rs.getString("director"),
                            rs.getInt("year"));
                }

                if (!hasData) {
                    System.out.println("Hiện tại chưa có phim nào trong danh sách.");
                }
            }
        } catch (SQLException e) {
            System.out.println("Lỗi khi liệt kê phim: " + e.getMessage());
        }
    }

    // 3. Cập nhật phim
    public void updateMovie(int id, String title, String director, int year) {
        String sql = "{ ? = call update_movie(?, ?, ?, ?) }";

        try (Connection conn = getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.registerOutParameter(1, Types.BOOLEAN);
            cs.setInt(2, id);
            cs.setString(3, title);
            cs.setString(4, director);
            cs.setInt(5, year);

            cs.execute();

            if (cs.getBoolean(1)) {
                System.out.println("Cập nhật thông tin phim ID " + id + " thành công!");
            } else {
                System.out.println("Không tìm thấy phim với ID " + id + " để cập nhật.");
            }
        } catch (SQLException e) {
            System.out.println("Lỗi khi cập nhật phim: " + e.getMessage());
        }
    }

    // 4. Xóa phim
    public void deleteMovie(int id) {
        String sql = "{ ? = call delete_movie(?) }";

        try (Connection conn = getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.registerOutParameter(1, Types.BOOLEAN);
            cs.setInt(2, id);

            cs.execute();

            if (cs.getBoolean(1)) {
                System.out.println("Xóa phim ID " + id + " thành công!");
            } else {
                System.out.println("Không tìm thấy phim với ID " + id + " để xóa.");
            }
        } catch (SQLException e) {
            System.out.println("Lỗi khi xóa phim: " + e.getMessage());
        }
    }
}
