import java.io.FileInputStream;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

public class Main {
    // Сигнатуры: первые байты, по которым узнаётся тип файла
    private static final Map<String, int[]> SIGNATURES = new LinkedHashMap<>();

    static {
        SIGNATURES.put("png", new int[]{0x89, 0x50, 0x4E, 0x47});
        SIGNATURES.put("jpg", new int[]{0xFF, 0xD8, 0xFF});
        SIGNATURES.put("gif", new int[]{0x47, 0x49, 0x46, 0x38});
        SIGNATURES.put("mp3", new int[]{0x49, 0x44, 0x33});
    }

    public static String detectFileType(String path) {
        try (FileInputStream in = new FileInputStream(path)) {
            byte[] header = in.readNBytes(4);

            for (Map.Entry<String, int[]> entry : SIGNATURES.entrySet()) {
                if (startsWith(header, entry.getValue())) {
                    return entry.getKey();
                }
            }

            // MP3 без тега ID3 начинается сразу со звукового кадра
            if (header.length >= 2 && (header[0] & 0xFF) == 0xFF
                    && ((header[1] & 0xFF) == 0xFB || (header[1] & 0xFF) == 0xF3
                    || (header[1] & 0xFF) == 0xF2)) {
                return "mp3";
            }
        } catch (IOException e) {
            return "ошибка чтения (" + e.getMessage() + ")";
        }
        return "неизвестно";
    }

    private static boolean startsWith(byte[] header, int[] signature) {
        if (header.length < signature.length) {
            return false;
        }
        for (int i = 0; i < signature.length; i++) {
            // & 0xFF превращает byte (-128..127) в число 0..255
            if ((header[i] & 0xFF) != signature[i]) {
                return false;
            }
        }
        return true;
    }

    public static void main(String[] args) {
        String[] files = {
                "C:\\Users\\user\\Documents\\штуки\\newDownoload\\song.mp3",
                "C:\\Users\\user\\Documents\\штуки\\newDownoload\\wolf.jpg",

        };

        for (String file : files) {
            System.out.println("Тип файла " + file + ": " + detectFileType(file));
        }
    }
}