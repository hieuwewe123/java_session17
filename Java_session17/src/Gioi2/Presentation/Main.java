package Gioi2.Presentation;

import Gioi2.Entity.Customer;
import Gioi2.Entity.Order;
import Gioi2.Entity.Product;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Scanner;

public class Main {
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd");

    public static void main(String[] args) {
        OrderManager manager = new OrderManager();
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n=== QUẢN LÝ ĐƠN HÀNG CỬA HÀNG ===");
            System.out.println("1. Thêm sản phẩm mới");
            System.out.println("2. Cập nhật thông tin khách hàng");
            System.out.println("3. Tạo đơn hàng mới");
            System.out.println("4. Hiển thị tất cả đơn hàng");
            System.out.println("5. Tìm đơn hàng theo khách hàng");
            System.out.println("0. Thoát");
            System.out.print("Chọn chức năng: ");

            int choice = readInt(sc);
            if (choice == -1) continue;

            switch (choice) {
                case 1:
                    System.out.print("Tên sản phẩm: ");
                    String name = sc.nextLine().trim();
                    if (name.isEmpty()) { System.out.println("Tên không được trống!"); break; }
                    System.out.print("Giá: ");
                    double price = readDouble(sc);
                    if (price < 0) break;
                    manager.addProduct(new Product(name, price));
                    break;

                case 2:
                    System.out.print("ID khách hàng cần cập nhật: ");
                    int custId = readInt(sc);
                    if (custId <= 0) break;
                    System.out.print("Tên mới: ");
                    String newName = sc.nextLine().trim();
                    if (newName.isEmpty()) { System.out.println("Tên không được trống!"); break; }
                    System.out.print("Email mới: ");
                    String email = sc.nextLine().trim();
                    if (email.isEmpty()) { System.out.println("Email không được trống!"); break; }
                    manager.updateCustomer(custId, new Customer(newName, email));
                    break;

                case 3:
                    System.out.print("ID khách hàng: ");
                    int customerId = readInt(sc);
                    if (customerId <= 0) break;
                    System.out.print("Ngày đặt hàng (yyyy-MM-dd): ");
                    Date orderDate = readDate(sc);
                    if (orderDate == null) break;
                    System.out.print("Tổng tiền đơn hàng: ");
                    double total = readDouble(sc);
                    if (total < 0) break;
                    manager.createOrder(new Order(customerId, orderDate, total));
                    break;

                case 4:
                    manager.listAllOrders();
                    break;

                case 5:
                    System.out.print("ID khách hàng cần tìm: ");
                    int searchId = readInt(sc);
                    if (searchId <= 0) break;
                    manager.getOrdersByCustomer(searchId);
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

    private static Date readDate(Scanner sc) {
        try {
            return DATE_FORMAT.parse(sc.nextLine().trim());
        } catch (ParseException e) {
            System.out.println("Định dạng ngày không đúng! (yyyy-MM-dd)");
            return null;
        }
    }
}
