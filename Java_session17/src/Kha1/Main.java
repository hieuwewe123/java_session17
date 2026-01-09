package Kha1;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        MovieManagement manager = new MovieManagement();
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n=== CHƯƠNG TRÌNH QUẢN LÝ PHIM ===");
            System.out.println("1. Thêm phim mới");
            System.out.println("2. Liệt kê tất cả phim");
            System.out.println("3. Sửa thông tin phim");
            System.out.println("4. Xóa phim");
            System.out.println("0. Thoát chương trình");
            System.out.print("Chọn chức năng: ");

            int choice = readInt(sc);
            if (choice == -1) continue;

            switch (choice) {
                case 1: // Thêm phim
                    System.out.print("Nhập tiêu đề phim: ");
                    String title = sc.nextLine().trim();
                    if (title.isEmpty()) {
                        System.out.println("Tiêu đề không được để trống!");
                        break;
                    }

                    System.out.print("Nhập tên đạo diễn: ");
                    String director = sc.nextLine().trim();
                    if (director.isEmpty()) {
                        System.out.println("Tên đạo diễn không được để trống!");
                        break;
                    }

                    System.out.print("Nhập năm phát hành: ");
                    int year = readInt(sc);
                    if (year == -1 || year < 1888 || year > 2100) {
                        System.out.println("Năm phát hành không hợp lệ!");
                        break;
                    }

                    manager.addMovie(title, director, year);
                    break;

                case 2: // Liệt kê
                    manager.listMovies();
                    break;

                case 3: // Sửa phim
                    System.out.print("Nhập ID phim cần sửa: ");
                    int idUpdate = readInt(sc);
                    if (idUpdate <= 0) break;

                    System.out.print("Tiêu đề mới: ");
                    String newTitle = sc.nextLine().trim();
                    if (newTitle.isEmpty()) {
                        System.out.println("Tiêu đề không được để trống!");
                        break;
                    }

                    System.out.print("Đạo diễn mới: ");
                    String newDirector = sc.nextLine().trim();
                    if (newDirector.isEmpty()) {
                        System.out.println("Tên đạo diễn không được để trống!");
                        break;
                    }

                    System.out.print("Năm phát hành mới: ");
                    int newYear = readInt(sc);
                    if (newYear == -1 || newYear < 1888 || newYear > 2100) {
                        System.out.println("Năm phát hành không hợp lệ!");
                        break;
                    }

                    manager.updateMovie(idUpdate, newTitle, newDirector, newYear);
                    break;

                case 4: // Xóa phim
                    System.out.print("Nhập ID phim cần xóa: ");
                    int idDelete = readInt(sc);
                    if (idDelete <= 0) break;

                    manager.deleteMovie(idDelete);
                    break;

                case 0:
                    System.out.println("Cảm ơn bạn đã sử dụng chương trình. Tạm biệt!");
                    sc.close();
                    return;

                default:
                    System.out.println("Chức năng không hợp lệ! Vui lòng chọn lại.");
            }
        }
    }

    // Đọc số nguyên, xử lý lỗi nhập sai kiểu
    private static int readInt(Scanner sc) {
        try {
            return Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Vui lòng nhập một số nguyên hợp lệ!");
            return -1;
        }
    }
}