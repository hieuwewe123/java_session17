package Kha2;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        TaskManagement manager = new TaskManagement();
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n=== HỆ THỐNG QUẢN LÝ TO-DO LIST ===");
            System.out.println("1. Thêm công việc mới");
            System.out.println("2. Liệt kê tất cả công việc");
            System.out.println("3. Cập nhật trạng thái công việc");
            System.out.println("4. Xóa công việc");
            System.out.println("5. Tìm kiếm công việc theo tên");
            System.out.println("6. Thống kê công việc");
            System.out.println("0. Thoát");
            System.out.print("Chọn chức năng: ");

            int choice = readInt(sc);
            if (choice == -1) continue;

            switch (choice) {
                case 1:
                    System.out.print("Nhập tên công việc: ");
                    String name = sc.nextLine().trim();
                    if (name.isEmpty()) {
                        System.out.println("Tên công việc không được để trống!");
                        break;
                    }
                    System.out.print("Trạng thái (chưa hoàn thành / đã hoàn thành): ");
                    String status = sc.nextLine().trim();
                    if (!status.equals("chưa hoàn thành") && !status.equals("đã hoàn thành")) {
                        System.out.println("Trạng thái chỉ được là: 'chưa hoàn thành' hoặc 'đã hoàn thành'");
                        break;
                    }
                    manager.addTask(name, status);
                    break;

                case 2:
                    manager.listTasks();
                    break;

                case 3:
                    System.out.print("Nhập ID công việc: ");
                    int id = readInt(sc);
                    if (id <= 0) break;
                    System.out.print("Trạng thái mới (chưa hoàn thành / đã hoàn thành): ");
                    String newStatus = sc.nextLine().trim();
                    if (!newStatus.equals("chưa hoàn thành") && !newStatus.equals("đã hoàn thành")) {
                        System.out.println("Trạng thái không hợp lệ!");
                        break;
                    }
                    manager.updateTaskStatus(id, newStatus);
                    break;

                case 4:
                    System.out.print("Nhập ID công việc cần xóa: ");
                    int deleteId = readInt(sc);
                    if (deleteId <= 0) break;
                    manager.deleteTask(deleteId);
                    break;

                case 5:
                    System.out.print("Nhập từ khóa tìm kiếm: ");
                    String keyword = sc.nextLine().trim();
                    if (keyword.isEmpty()) {
                        System.out.println("Từ khóa không được để trống!");
                        break;
                    }
                    manager.searchTaskByName(keyword);
                    break;

                case 6:
                    manager.taskStatistics();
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
}