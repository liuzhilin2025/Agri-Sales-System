import java.nio.charset.StandardCharsets;
import java.nio.file.*;

public class Patch {
    public static void main(String[] args) throws Exception {
        String mode = args[0];
        Path target = Paths.get(args[1]);
        String neu = Files.readString(Paths.get(args[3]), StandardCharsets.UTF_8);
        if ("write".equals(mode)) {
            Files.writeString(target, neu, StandardCharsets.UTF_8);
            System.out.println("WROTE " + neu.length());
            return;
        }
        String old = Files.readString(Paths.get(args[2]), StandardCharsets.UTF_8);
        String src = Files.readString(target, StandardCharsets.UTF_8);
        boolean crlf = src.contains("\r\n");
        old = norm(old, crlf);
        neu = norm(neu, crlf);
        int cnt = count(src, old);
        if (cnt != 1) {
            System.out.println("FAIL count=" + cnt);
            System.exit(1);
        }
        Files.writeString(target, src.replace(old, neu), StandardCharsets.UTF_8);
        System.out.println("PATCHED " + cnt);
    }

    private static String norm(String s, boolean crlf) {
        s = s.replace("\r\n", "\n");
        int n = s.length();
        while (n > 0 && s.charAt(n - 1) == '\n') {
            n--;
        }
        s = s.substring(0, n);
        return crlf ? s.replace("\n", "\r\n") : s;
    }

    private static int count(String src, String old) {
        int c = 0;
        int from = 0;
        int i;
        while ((i = src.indexOf(old, from)) >= 0) {
            c++;
            from = i + 1;
        }
        return c;
    }
}
