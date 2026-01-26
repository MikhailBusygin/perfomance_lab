import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class Task3 {
    private static final String ID_PATTERN = "\"id\":";
    private static final String VALUE_PATTERN = "\"value\":";
    private static int pos;

    public static void main(String[] args) {
        try {
            final String argsText = Arrays.toString(args);
            final String argsForDisplay = argsText.length() > 100 ? argsText.substring(0, 100) + "[скрыто для сокращения записи]" : argsText;
            if (args.length != 3) {
                throw new Exception(String.format("""
                        аргументы должны содержать три пути к файлам, но
                        %s""", (args.length > 0 ? "аргументы содержат " + argsForDisplay : "аргументы отсутствуют"))
                        .replace("\n", "\\n")
                        .replace("\t", "\\t")
                        .replace("\r", "\\r"));
            }

            String tests = Files.readString(Paths.get(args[1]));

            String values = Files.readString(Paths.get(args[0]));

            String report = createReport(tests, buildMap(values));

            try {
                Files.writeString(Paths.get(args[2]), report);
            } catch (IOException e) {
                throw new Exception(String.format("""
                        проверьте правильность путей и целостность файлов по путям
                        первый путь: %s
                        второй путь: %s
                        третий путь: %s
                        """, args[0], args[1], args[2]));
            }
        } catch (Exception e) {
            System.out.println("ошибка: " + e.getMessage());
        }
    }

    private static Map<String, String> buildMap(String json) throws Exception {
        pos = 0;

        Map<String, String> map = new HashMap<>();
        String id = "";
        String value;
        while (pos < json.length()) {
            try {
                id = parseValue(json, ID_PATTERN);

                int idStart = json.indexOf(ID_PATTERN, pos);
                int valueStart = json.indexOf(VALUE_PATTERN, pos);
                if (idStart < valueStart && idStart != -1) throw new Exception(String.format("для id = %s не найдено поле value", id));

                value = parseValue(json, VALUE_PATTERN);

                idStart = json.indexOf(ID_PATTERN, pos);
                valueStart = json.indexOf(VALUE_PATTERN, pos);
                if (valueStart < idStart && valueStart != -1) {
                    findDuplicates(json, pos, id);
                }
                if (value.isEmpty()) throw new Exception("в качестве значения value пустая строка");

                map.put(id, value);
            } catch (Exception e) {
                if (id.isEmpty()) {
                    throw new Exception("не найдено id для чтения");
                } else if (Objects.equals(e.getMessage(), VALUE_PATTERN)) {
                    throw new Exception(String.format("для id = %s не найдено поле value", id));
                } else if (Objects.equals(e.getMessage(), ID_PATTERN)) {
                    break;
                } else {
                    throw new Exception(e.getMessage());
                }
            }
        }
        return map;
    }

    private static String createReport(String json, Map<String, String> values) throws Exception {
        pos = 0;

        String id = "";
        while (pos < json.length()) {
            try {
                id = parseValue(json, ID_PATTERN);
                if (values.containsKey(id)) {
                    int nestedStart = json.indexOf("{", pos);
                    int valueStart = json.indexOf(VALUE_PATTERN, pos);

                    if (valueStart == -1) {
                        throw new Exception(String.format("для id = %s с value = %s в файле для записи отсутствует поле value", id, values.get(id)));
                    }

                    if (nestedStart < valueStart && nestedStart != -1) {
                        throw new Exception(
                                String.format("для id = %s с value = %s поле для записи value должно быть до вложенных структур", id, values.get(id))
                        );
                    }

                    valueStart += 8;
                    while (valueStart < json.length() &&
                            Character.isWhitespace(json.charAt(valueStart))) {
                        valueStart++;
                    }

                    findDuplicates(json, valueStart + 2, id);

                    String value = values.get(id);

                    json = json.substring(0, valueStart + 1) +
                            value +
                            json.substring(valueStart + 1);

                    pos = valueStart + value.length();
                }
            } catch (Exception e) {
                if (id.isEmpty()) {
                    throw new Exception("файл tests.txt не содержит полей id");
                } else if (Objects.equals(e.getMessage(), ID_PATTERN)) {
                    break;
                } else {
                    throw new Exception(e.getMessage());
                }
            }
        }

        return json;
    }

    private static String parseValue(String json, String pattern) throws Exception {
        int objStart = json.indexOf(pattern, pos);
        if (objStart == -1) throw new Exception(pattern);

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

    private static void findDuplicates(String json, int objectStart, String id) throws Exception {
        int duplicateValueStart = json.indexOf(VALUE_PATTERN, objectStart);

        int nestedStart = json.indexOf("{", objectStart);
        int objectEnd = json.indexOf("}", objectStart);

        if ((nestedStart > duplicateValueStart && objectEnd > duplicateValueStart)) {
            while (duplicateValueStart < json.length()) {
                if (json.charAt(duplicateValueStart) == ':') {
                    duplicateValueStart++;
                    break;
                }
                duplicateValueStart++;
            }
            while (duplicateValueStart < json.length() &&
                    Character.isWhitespace(json.charAt(duplicateValueStart))) {
                duplicateValueStart++;
            }

            if (json.charAt(duplicateValueStart) == '\"') {
                throw new Exception(String.format("для id = %s найдено второе поле value", id));
            }
        }
    }
}