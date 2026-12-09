import java.nio.file.*; import java.util.*; import java.util.stream.*; import java.nio.charset.StandardCharsets;
public class Dump5 {
  public static void main(String[] a) throws Exception {
    Path root = Paths.get(a[0]);
    Set<String> skip = Set.of("target","node_modules",".git",".idea","logs",".dsh-tmp",".mvn");
    List<Path> files = Files.walk(root).filter(Files::isRegularFile).filter(p -> {
      for (Path seg : root.relativize(p)) if (skip.contains(seg.toString())) return false; return true;
    }).filter(p -> { String n = p.getFileName().toString().toLowerCase();
      return n.endsWith(".java")||n.endsWith(".xml")||n.endsWith(".yml")||n.endsWith(".sql")
        ||n.endsWith(".properties")||n.endsWith(".md")||n.endsWith(".json")||n.endsWith(".vue")
        ||n.endsWith(".txt")||n.equals(".gitignore"); }).sorted().collect(Collectors.toList());
    StringBuilder sb = new StringBuilder();
    for (Path p : files) { sb.append("===== FILE: ").append(root.relativize(p).toString().replace('\\','/')).append(" =====\n");
      sb.append(new String(Files.readAllBytes(p), StandardCharsets.UTF_8)).append("\n"); }
    System.out.println(Base64.getEncoder().encodeToString(sb.toString().getBytes(StandardCharsets.UTF_8)));
    System.err.println("FILES=" + files.size() + " CHARS=" + sb.length());
  }
}