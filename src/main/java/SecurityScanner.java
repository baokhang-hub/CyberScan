import java.util.Arrays;
import java.util.Random;

/** Quet tai khoan va so sanh chi phi dung vong lap bang break. */
public class SecurityScanner {
    private static final int TOTAL_USERS = 1_000_000;
    private static final int ADMIN_INDEX = 10;
    private static final int WARMUP_ROUNDS = 10;
    private static final int MEASURED_ROUNDS = 15;
    private static final int SCANS_PER_ROUND = 100;
    private static volatile long benchmarkSink;

    private static final class ScanResult {
        final long alerts;
        final int adminIndex;

        ScanResult(long alerts, int adminIndex) {
            this.alerts = alerts;
            this.adminIndex = adminIndex;
        }

        long checksum() {
            return alerts * 31 + adminIndex;
        }
    }

    private static final class Dataset {
        final String[] users;
        final int[] loginAttempts;
        final boolean[] isLocked;

        Dataset(String[] users, int[] loginAttempts, boolean[] isLocked) {
            this.users = users;
            this.loginAttempts = loginAttempts;
            this.isLocked = isLocked;
        }
    }

    private static Dataset generateData() {
        String[] users = new String[TOTAL_USERS];
        int[] loginAttempts = new int[TOTAL_USERS];
        boolean[] isLocked = new boolean[TOTAL_USERS];
        Random random = new Random(12345L);

        for (int i = 0; i < TOTAL_USERS; i++) {
            int type = random.nextInt(1_000);
            if (type < 2) {
                users[i] = null;
            } else if (type < 52) {
                users[i] = "BANNED_" + i;
            } else {
                users[i] = "USER_" + i;
            }
            loginAttempts[i] = random.nextInt(10);
            isLocked[i] = random.nextInt(100) < 10;
        }

        // Khong tao ADMIN ngau nhien: ADMIN dau tien luon o index 10.
        users[ADMIN_INDEX] = "ADMIN_FIXED";
        loginAttempts[ADMIN_INDEX] = 0;
        isLocked[ADMIN_INDEX] = false;
        return new Dataset(users, loginAttempts, isLocked);
    }

    /** Ban rut gon: bo qua truong hop khong hop le va dung tai ADMIN dau tien. */
    private static ScanResult scanWithBreak(Dataset data) {
        long alerts = 0;
        for (int i = 0; i < data.users.length; i++) {
            String user = data.users[i];
            if (user == null || user.startsWith("BANNED") || data.isLocked[i]) {
                continue;
            }
            if (data.loginAttempts[i] > 3) {
                alerts++;
            }
            if (user.startsWith("ADMIN")) {
                return new ScanResult(alerts, i);
            }
        }
        return new ScanResult(alerts, -1);
    }

    /** Ban doi chung: cung ket qua, nhung tiep tuc duyet toi cuoi mang. */
    private static ScanResult scanWithoutBreak(Dataset data) {
        long alerts = 0;
        int firstAdminIndex = -1;
        for (int i = 0; i < data.users.length; i++) {
            String user = data.users[i];
            if (user == null || user.startsWith("BANNED") || data.isLocked[i]) {
                continue;
            }
            if (firstAdminIndex == -1) {
                if (data.loginAttempts[i] > 3) {
                    alerts++;
                }
                if (user.startsWith("ADMIN")) {
                    firstAdminIndex = i;
                }
            }
        }
        return new ScanResult(alerts, firstAdminIndex);
    }

    private static long timeBatch(Dataset data, boolean useBreak) {
        long checksum = 0;
        long start = System.nanoTime();
        for (int i = 0; i < SCANS_PER_ROUND; i++) {
            ScanResult result = useBreak ? scanWithBreak(data) : scanWithoutBreak(data);
            checksum += result.checksum();
        }
        long elapsed = System.nanoTime() - start;
        benchmarkSink = checksum;
        return elapsed / SCANS_PER_ROUND;
    }

    private static long median(long[] values) {
        long[] sorted = values.clone();
        Arrays.sort(sorted);
        return sorted[sorted.length / 2];
    }

    private static void benchmark(Dataset data) {
        ScanResult fast = scanWithBreak(data);
        ScanResult full = scanWithoutBreak(data);
        if (fast.alerts != full.alerts || fast.adminIndex != full.adminIndex) {
            throw new IllegalStateException("Ket qua hai cach quet khong khop.");
        }

        for (int i = 0; i < WARMUP_ROUNDS; i++) {
            timeBatch(data, (i & 1) == 0);
            timeBatch(data, (i & 1) != 0);
        }

        long[] breakTimes = new long[MEASURED_ROUNDS];
        long[] fullTimes = new long[MEASURED_ROUNDS];
        for (int i = 0; i < MEASURED_ROUNDS; i++) {
            if ((i & 1) == 0) {
                breakTimes[i] = timeBatch(data, true);
                fullTimes[i] = timeBatch(data, false);
            } else {
                fullTimes[i] = timeBatch(data, false);
                breakTimes[i] = timeBatch(data, true);
            }
        }

        long breakMedian = median(breakTimes);
        long fullMedian = median(fullTimes);
        System.out.println("So tai khoan: " + data.users.length);
        System.out.println("ADMIN dau tien: index " + fast.adminIndex + " (" + data.users[fast.adminIndex] + ")");
        System.out.println("Canh bao truoc ADMIN: " + fast.alerts);
        System.out.println("Warm-up: " + WARMUP_ROUNDS + " vong; do: " + MEASURED_ROUNDS
                + " vong, moi vong " + SCANS_PER_ROUND + " lan quet; so lieu la ns/lan quet.");
        System.out.println("Trung vi co break: " + breakMedian + " ns");
        System.out.println("Trung vi quet het: " + fullMedian + " ns");
        System.out.printf(java.util.Locale.ROOT, "Quet het cham hon: %.2fx%n", (double) fullMedian / breakMedian);
    }

    public static void main(String[] args) {
        Dataset data = generateData();
        benchmark(data);
    }
}
