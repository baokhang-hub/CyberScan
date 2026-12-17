public class SecurityScanner {

    public static void main(String[] args) {

        String[] users = {"USER_01", null, "BANNED_01", "USER_02", "ADMIN_01", "USER_03", "USER_04"};

        int[] loginAttempts = {1, 0, 8, 4, 0, 5, 2};

        boolean[] isLocked = {false, false, true, false, false, false, false};

 

        System.out.println("--- BẮT ĐẦU QUÉT HỆ THỐNG ---");

        long startTime = System.nanoTime();

 

        // MỤC TIÊU 1: Báo động user không bị khóa, không bị ban, nhưng đăng nhập sai > 3 lần.

        // MỤC TIÊU 2: Tìm thấy ADMIN đầu tiên đang online để gửi báo cáo.

 

        for (int i = 0; i < users.length; i++) {

            if (users[i] == null || users[i].startsWith("BANNED") || isLocked[i] == true) {

                continue;

            }

 

            if (isLocked[i] == false) {

                if (loginAttempts[i] > 3) {

                    System.out.println("Cảnh báo: " + users[i] + " sai mật khẩu " + loginAttempts[i] + " lần.");

                }

            }

 

            if (users[i].startsWith("ADMIN")) {

                System.out.println("Đã tìm thấy Admin hệ thống: " + users[i]);

                break;

            }

        }

 

        long endTime = System.nanoTime();

        System.out.println("Thời gian quét: " + (endTime - startTime) + " nano giây.");

    }

}

 

đây là code của tôi dùng để làm bài bạn có thể sinh ra cho mình 1 triệu user để mình cho vào test được không

//kỹ thuật Guard Clause (Mệnh đề bảo vệ) là gì trong java
Ai trả lời: Guard Clause (Mệnh đề bảo vệ) là kỹ thuật viết code bằng cách kiểm tra sớm các điều kiện không hợp lệ, trường hợp biên hoặc điều kiện loại trừ ngay ở đầu hàm / đầu vòng lặp và thoát sớm (return, continue, throw) — thay vì nhét toàn bộ luồng xử lý chính vào bên trong nhiều tầng if - else lồng nhau (thường gọi là Arrow Code / Nested If).