import java.nio.file.*;
import java.util.Base64;

public class Read {
    public static void main(String[] a) throws Exception {
        byte[] b = Files.readAllBytes(Paths.get(a[0]));
        System.out.println(Base64.getEncoder().encodeToString(b));
    }
}
