package Gioi1.Presentation;

import Gioi1.Entity.Book;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        BookManager manager = new BookManager();
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n=== QUẢN LÝ SÁCH THƯ VIỆN ===");
            System.out.println("1. Thêm sách mới");
            System.out.println("2. Cập nhật thông tin sách");
            System.out.println("3. Xóa sách");
            System.out.println("4. Tìm kiếm sách theo tác giả");
            System.out.println("5. Hiển thị tất cả sách");
            System.out.println("0. Thoát");
            System.out.print("Chọn chức năng: ");

            int choice = readInt(sc);
            if (choice == -1) continue;

            switch (choice) {
                case 1:
                    System.out.print("Tựa đề: ");
                    String title = sc.nextLine().trim();
                    if (title.isEmpty()) { System.out.println("Tựa đề không được trống!"); break; }

                    System.out.print("Tác giả: ");
                    String author = sc.nextLine().trim();
                    if (author.isEmpty()) { System.out.println("Tác giả không được trống!"); break; }

                    System.out.print("Năm xuất bản: ");
                    int year = readInt(sc);
                    if (year < 1000 || year > 2100) { System.out.println("Năm không hợp lệ!"); break; }

                    System.out.print("Giá tiền: ");
                    double price = readDouble(sc);
                    if (price < 0) break;

                    manager.addBook(new Book(title, author, year, price));
                    break;

                case 2:
                    System.out.print("ID sách cần cập nhật: ");
                    int id = readInt(sc);
                    if (id <= 0) break;

                    System.out.print("Tựa đề mới: ");
                    String newTitle = sc.nextLine().trim();
                    if (newTitle.isEmpty()) { System.out.println("Tựa đề không được trống!"); break; }

                    System.out.print("Tác giả mới: ");
                    String newAuthor = sc.nextLine().trim();
                    if (newAuthor.isEmpty()) { System.out.println("Tác giả không được trống!"); break; }

                    System.out.print("Năm xuất bản mới: ");
                    int newYear = readInt(sc);
                    if (newYear < 1000 || newYear > 2100) { System.out.println("Năm không hợp lệ!"); break; }

                    System.out.print("Giá mới: ");
                    double newPrice = readDouble(sc);
                    if (newPrice < 0) break;

                    manager.updateBook(id, new Book(newTitle, newAuthor, newYear, newPrice));
                    break;

                case 3:
                    System.out.print("ID sách cần xóa: ");
                    int deleteId = readInt(sc);
                    if (deleteId <= 0) break;
                    manager.deleteBook(deleteId);
                    break;

                case 4:
                    System.out.print("Nhập tên tác giả cần tìm: ");
                    String searchAuthor = sc.nextLine().trim();
                    if (searchAuthor.isEmpty()) { System.out.println("Tên tác giả không được trống!"); break; }
                    manager.findBooksByAuthor(searchAuthor);
                    break;

                case 5:
                    manager.listAllBooks();
                    break;

                case 0:
                    System.out.println("Tạm biệt! Cảm ơn bạn đã sử dụng hệ thống.");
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
            System.out.println("Vui lòng nhập số nguyên hợp lệ!");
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
