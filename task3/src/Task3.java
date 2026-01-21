import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

public class Task3 {
    private static final String ID_PATTERN = "\"id\":";
    private static final String VALUE_PATTERN = "\"value\":";
    private static int pos;

    public static void main(String[] args) throws IOException {
        if (args.length != 3) return;

        String tests = Files.readString(Paths.get(args[1]));

        String values = Files.readString(Paths.get(args[0]));

        String report = createReport(tests, fillMap(values));

        Files.writeString(Paths.get(args[2]), report);
    }

    private static Map<String, String> fillMap(String json) {
        pos = 0;

        Map<String, String> map = new HashMap<>();
        while (pos < json.length()) {
            try {
                map.put(parseValue(json, ID_PATTERN), parseValue(json, VALUE_PATTERN));
            } catch (Exception e) {
                break;
            }
        }
        return map;
    }

    private static String createReport(String json, Map<String, String> values) {
        pos = 0;

        while (pos < json.length()) {
            try {
                String id = parseValue(json, ID_PATTERN);
                if (values.containsKey(id)) {
                    int idStart = json.indexOf(ID_PATTERN, pos);
                    int valueStart = json.indexOf(VALUE_PATTERN, pos);

                    if (idStart < valueStart && idStart != -1) break;

                    valueStart += 8;
                    while (valueStart < json.length() &&
                            Character.isWhitespace(json.charAt(valueStart))) {
                        valueStart++;
                    }

                    String val = values.get(id);

                    json = json.substring(0, valueStart + 1) +
                            val +
                            json.substring(valueStart + 1);

                    pos = valueStart + val.length();
                }
            } catch (Exception e) {
                break;
            }
        }

        return json;
    }

    private static String parseValue(String json, String pattern) throws Exception {
        int objStart = json.indexOf(pattern, pos);
        if (objStart == -1) throw new Exception();

        objStart += pattern.length();

        while (objStart < json.length() &&
                (Character.isWhitespace(json.charAt(objStart)) ||
                        json.charAt(objStart) == '"')) {
            objStart++;
        }

        int objEnd = objStart;

        while (objEnd < json.length() &&
                Character.isLetterOrDigit(json.charAt(objEnd))) {
            objEnd++;
        }

        pos = objEnd + 1;

        return json.substring(objStart, objEnd);
    }
}