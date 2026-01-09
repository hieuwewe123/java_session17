package Gioi2.Presentation;

import Gioi2.Entity.Customer;
import Gioi2.Entity.Order;
import Gioi2.Entity.Product;

import java.sql.*;
import java.util.Date;

public class OrderManager {
    private static final String URL = "jdbc:postgresql://localhost:5432/shop_db";
    private static final String USER = "postgres";
    private static final String PASSWORD = "123456";

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public void addProduct(Product product) {
        String checkSql = "SELECT COUNT(*) FROM product WHERE name = ?";
        String insertSql = "INSERT INTO product (name, price) VALUES (?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement checkPs = conn.prepareStatement(checkSql)) {

            checkPs.setString(1, product.getName());
            ResultSet rs = checkPs.executeQuery();
            rs.next();
            if (rs.getInt(1) > 0) {
                System.out.println("Lỗi: Tên sản phẩm '" + product.getName() + "' đã tồn tại!");
                return;
            }

            try (PreparedStatement ps = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, product.getName());
                ps.setDouble(2, product.getPrice());
                ps.executeUpdate();

                ResultSet keys = ps.getGeneratedKeys();
                if (keys.next()) {
                    product.setId(keys.getInt(1));
                }
                System.out.println("Thêm sản phẩm thành công: " + product);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // 2. Cập nhật thông tin khách hàng
    public void updateCustomer(int customerId, Customer customer) {
        String checkSql = "SELECT COUNT(*) FROM customer WHERE id = ?";
        String updateSql = "UPDATE customer SET name = ?, email = ? WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement checkPs = conn.prepareStatement(checkSql)) {

            checkPs.setInt(1, customerId);
            ResultSet rs = checkPs.executeQuery();
            rs.next();
            if (rs.getInt(1) == 0) {
                System.out.println("Lỗi: Khách hàng ID " + customerId + " không tồn tại!");
                return;
            }

            try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                ps.setString(1, customer.getName());
                ps.setString(2, customer.getEmail());
                ps.setInt(3, customerId);

                int rows = ps.executeUpdate();
                if (rows > 0) {
                    System.out.println("Cập nhật thông tin khách hàng thành công!");
                }
            }
        } catch (SQLException e) {
            // PostgreSQL error code cho unique violation là 23505
            if ("23505".equals(e.getSQLState())) {
                System.out.println("Lỗi: Email '" + customer.getEmail() + "' đã được sử dụng!");
            } else {
                e.printStackTrace();
            }
        }
    }

    public void createOrder(Order order) {
        String checkSql = "SELECT COUNT(*) FROM customer WHERE id = ?";
        String insertSql = "INSERT INTO order (customer_id, order_date, total_amount) VALUES (?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement checkPs = conn.prepareStatement(checkSql)) {

            checkPs.setInt(1, order.getCustomerId());
            ResultSet rs = checkPs.executeQuery();
            rs.next();
            if (rs.getInt(1) == 0) {
                System.out.println("Lỗi: Khách hàng ID " + order.getCustomerId() + " không tồn tại!");
                return;
            }

            try (PreparedStatement ps = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, order.getCustomerId());
                ps.setDate(2, new java.sql.Date(order.getOrderDate().getTime()));
                ps.setDouble(3, order.getTotalAmount());
                ps.executeUpdate();

                ResultSet keys = ps.getGeneratedKeys();
                if (keys.next()) {
                    order.setId(keys.getInt(1));
                }
                System.out.println("Tạo đơn hàng thành công! ID đơn hàng: " + order.getId() +
                        ", Tổng tiền: " + order.getTotalAmount());
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void listAllOrders() {
        String sql = """
            SELECT o.id, c.name AS customer_name, o.order_date, o.total_amount
            FROM order o
            JOIN customer c ON o.customer_id = c.id
            ORDER BY o.order_date DESC, o.id
            """;

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\n=== DANH SÁCH TẤT CẢ ĐƠN HÀNG ===");
            boolean hasData = false;
            while (rs.next()) {
                hasData = true;
                System.out.printf("ID: %d | Khách hàng: %s | Ngày đặt: %s | Tổng tiền: %.2f%n",
                        rs.getInt("id"),
                        rs.getString("customer_name"),
                        rs.getDate("order_date"),
                        rs.getDouble("total_amount"));
            }
            if (!hasData) {
                System.out.println("Chưa có đơn hàng nào trong hệ thống.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void getOrdersByCustomer(int customerId) {
        String checkSql = "SELECT COUNT(*) FROM customer WHERE id = ?";
        String querySql = """
            SELECT o.id, o.order_date, o.total_amount
            FROM order o
            WHERE o.customer_id = ?
            ORDER BY o.order_date DESC
            """;

        try (Connection conn = getConnection();
             PreparedStatement checkPs = conn.prepareStatement(checkSql)) {

            checkPs.setInt(1, customerId);
            ResultSet rs = checkPs.executeQuery();
            rs.next();
            if (rs.getInt(1) == 0) {
                System.out.println("Lỗi: Khách hàng ID " + customerId + " không tồn tại!");
                return;
            }

            try (PreparedStatement ps = conn.prepareStatement(querySql)) {
                ps.setInt(1, customerId);
                ResultSet orderRs = ps.executeQuery();

                System.out.println("\n=== ĐƠN HÀNG CỦA KHÁCH HÀNG ID " + customerId + " ===");
                boolean hasOrder = false;
                while (orderRs.next()) {
                    hasOrder = true;
                    System.out.printf("ID đơn: %d | Ngày đặt: %s | Tổng tiền: %.2f%n",
                            orderRs.getInt("id"),
                            orderRs.getDate("order_date"),
                            orderRs.getDouble("total_amount"));
                }
                if (!hasOrder) {
                    System.out.println("Khách hàng này chưa có đơn hàng nào.");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
