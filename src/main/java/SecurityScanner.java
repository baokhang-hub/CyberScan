import java.util.Random;

public class SecurityScanner {
    private static final int TOTAL_USERS = 1_000_000;
    private static final long SEED = 12345L; // Cố định seed để dữ liệu luôn giống nhau mỗi lần chạy

    private String[] generateUsers() {
        String[] users = new String[TOTAL_USERS];
        Random rand = new Random(SEED);

        for (int i = 0; i < TOTAL_USERS; i++) {
            int type = rand.nextInt(1000);
            if (type < 2) {
                users[i] = null;
            } else if (type < 52) {
                users[i] = "BANNED_" + i;
            } else if (type < 56) {
                users[i] = "ADMIN_" + i;
            } else {
                users[i] = "USER_" + i;
            }
        }

        // Cố định 1 ADMIN gần cuối để test quét dài
        users[TOTAL_USERS - 10] = "ADMIN_999990";
        return users;
    }

    private int[] generateLoginAttempts() {
        String[] ignoredUsers = new String[TOTAL_USERS];
        Random rand = new Random(SEED);
        int[] attempts = new int[TOTAL_USERS];

        for (int i = 0; i < TOTAL_USERS; i++) {
            rand.nextInt(1000); // Đồng bộ bước random với generateUsers()
            attempts[i] = rand.nextInt(10);
            rand.nextInt(100);
        }
        return attempts;
    }

    private boolean[] generateIsLocked() {
        Random rand = new Random(SEED);
        boolean[] locked = new boolean[TOTAL_USERS];

        for (int i = 0; i < TOTAL_USERS; i++) {
            rand.nextInt(1000);
            rand.nextInt(10);
            locked[i] = rand.nextInt(100) < 10;
        }

        locked[TOTAL_USERS - 10] = false;
        return locked;
    }

    public static void main(String[] args) {
        SecurityScanner scanner = new SecurityScanner();
        String[] users = scanner.generateUsers();
        int[] loginAttempts = scanner.generateLoginAttempts();
        boolean[] isLocked = scanner.generateIsLocked();

        System.out.println("--- BẮT ĐẦU QUÉT HỆ THỐNG ---");
        long startTime = System.nanoTime();

        // MỤC TIÊU 1: Báo động user không bị khóa, không bị ban, nhưng đăng nhập sai >
        // 3 lần.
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
