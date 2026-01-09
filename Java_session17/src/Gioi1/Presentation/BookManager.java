package Gioi1.Presentation;

import Gioi1.Entity.Book;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookManager {
    private static final String URL = "jdbc:postgresql://localhost:5432/library_db";
    private static final String USER = "postgres";
    private static final String PASSWORD = "123456";

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public void addBook(Book book) {
        String checkSql = "SELECT COUNT(*) FROM books WHERE title = ? AND author = ?";
        String insertSql = "INSERT INTO books (title, author, published_year, price) VALUES (?, ?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement checkPs = conn.prepareStatement(checkSql)) {

            checkPs.setString(1, book.getTitle());
            checkPs.setString(2, book.getAuthor());
            ResultSet rs = checkPs.executeQuery();
            rs.next();
            if (rs.getInt(1) > 0) {
                System.out.println("Lỗi: Sách \"" + book.getTitle() + "\" của tác giả " + book.getAuthor() + " đã tồn tại!");
                return;
            }

            try (PreparedStatement ps = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, book.getTitle());
                ps.setString(2, book.getAuthor());
                ps.setInt(3, book.getPublishedYear());
                ps.setDouble(4, book.getPrice());
                ps.executeUpdate();

                ResultSet keys = ps.getGeneratedKeys();
                if (keys.next()) {
                    book.setId(keys.getInt(1));
                }
                System.out.println("Thêm sách thành công!");
                System.out.println(book);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
//
    public void updateBook(int id, Book book) {
        String checkSql = "SELECT COUNT(*) FROM books WHERE id = ?";
        String updateSql = "UPDATE books SET title = ?, author = ?, published_year = ?, price = ? WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement checkPs = conn.prepareStatement(checkSql)) {

            checkPs.setInt(1, id);
            ResultSet rs = checkPs.executeQuery();
            rs.next();
            if (rs.getInt(1) == 0) {
                System.out.println("Lỗi: Không tìm thấy sách với ID = " + id);
                return;
            }

            try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                ps.setString(1, book.getTitle());
                ps.setString(2, book.getAuthor());
                ps.setInt(3, book.getPublishedYear());
                ps.setDouble(4, book.getPrice());
                ps.setInt(5, id);

                int rows = ps.executeUpdate();
                if (rows > 0) {
                    System.out.println("Cập nhật sách ID " + id + " thành công!");
                }
            }
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                System.out.println("Lỗi: Sau khi cập nhật, sách sẽ trùng với sách khác (tựa đề + tác giả)!");
            } else {
                e.printStackTrace();
            }
        }
    }

    public void deleteBook(int id) {
        String checkSql = "SELECT COUNT(*) FROM books WHERE id = ?";
        String deleteSql = "DELETE FROM books WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement checkPs = conn.prepareStatement(checkSql)) {

            checkPs.setInt(1, id);
            ResultSet rs = checkPs.executeQuery();
            rs.next();
            if (rs.getInt(1) == 0) {
                System.out.println("Lỗi: Không tìm thấy sách với ID = " + id);
                return;
            }

            try (PreparedStatement ps = conn.prepareStatement(deleteSql)) {
                ps.setInt(1, id);
                ps.executeUpdate();
                System.out.println("Xóa sách ID " + id + " thành công!");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void findBooksByAuthor(String author) {
        String sql = "SELECT * FROM books WHERE author ILIKE ? ORDER BY published_year DESC, title";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + author + "%"); // Tìm gần đúng, không phân biệt hoa thường

            ResultSet rs = ps.executeQuery();
            System.out.println("\n=== KẾT QUẢ TÌM KIẾM TÁC GIẢ: " + author + " ===");
            boolean found = false;
            while (rs.next()) {
                found = true;
                Book book = new Book();
                book.setId(rs.getInt("id"));
                book.setTitle(rs.getString("title"));
                book.setAuthor(rs.getString("author"));
                book.setPublishedYear(rs.getInt("published_year"));
                book.setPrice(rs.getDouble("price"));
                System.out.println(book);
            }
            if (!found) {
                System.out.println("Không tìm thấy sách nào của tác giả chứa \"" + author + "\"");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void listAllBooks() {
        String sql = "SELECT * FROM books ORDER BY author, published_year DESC, title";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\n=== DANH SÁCH TẤT CẢ SÁCH TRONG THƯ VIỆN ===");
            boolean hasData = false;
            while (rs.next()) {
                hasData = true;
                Book book = new Book();
                book.setId(rs.getInt("id"));
                book.setTitle(rs.getString("title"));
                book.setAuthor(rs.getString("author"));
                book.setPublishedYear(rs.getInt("published_year"));
                book.setPrice(rs.getDouble("price"));
                System.out.println(book);
            }
            if (!hasData) {
                System.out.println("Thư viện hiện chưa có sách nào.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
