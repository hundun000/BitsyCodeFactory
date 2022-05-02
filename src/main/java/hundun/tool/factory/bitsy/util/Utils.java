package hundun.tool.factory.bitsy.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

public class Utils {
    
    public static List<String> readList(String filePathName) throws IOException {
        Path path = Paths.get(filePathName);
        return Files.readAllLines(path);
    }
    
    public static String readString(String filePathName) throws IOException {
        Path path = Paths.get(filePathName);
        return Files.readString(path);
    }
    
    public static void writeList(List<String> lines, String filePathName) throws IOException {
        Path path = Paths.get(filePathName);
        Files.write(path, lines);
    }
}
