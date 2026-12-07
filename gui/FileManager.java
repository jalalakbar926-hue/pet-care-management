import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/** Reads and writes UTF-8, tab-separated Base64 records so user text is safe. */
public class FileManager {
    private final Path directory = Paths.get("data");
    public FileManager() { try { Files.createDirectories(directory); } catch (IOException e) { throw new IllegalStateException("Cannot create data folder", e); } }
    public synchronized List<String[]> read(String file) {
        Path path = directory.resolve(file); List<String[]> rows = new ArrayList<>();
        if (!Files.exists(path)) return rows;
        try { for (String line : Files.readAllLines(path, StandardCharsets.UTF_8)) { if (line.isBlank()) continue; String[] parts=line.split("\\t",-1); String[] row=new String[parts.length]; for(int i=0;i<parts.length;i++) row[i]=new String(Base64.getDecoder().decode(parts[i]),StandardCharsets.UTF_8); rows.add(row); } }
        catch (IOException | IllegalArgumentException e) { System.err.println("Could not safely read " + file + ": " + e.getMessage()); }
        return rows;
    }
    public synchronized void write(String file, List<String[]> rows) {
        Path path=directory.resolve(file); List<String> lines=new ArrayList<>();
        for(String[] row:rows){StringJoiner j=new StringJoiner("\t");for(String value:row)j.add(Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8)));lines.add(j.toString());}
        try { Files.write(path, lines, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING); }
        catch(IOException e){throw new IllegalStateException("Could not save " + file,e);}
    }
}
