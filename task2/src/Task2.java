import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.Arrays;

public class Task2 {
    private static final double MIN = 1e-38;
    private static final double MAX = 1e38;
    private static final double EPS = 1e-8;

    record Point(double x, double y) {}

    public static void main(String[] args) {
        try {
            final String argsText = Arrays.toString(args);
            final String argsForDisplay = argsText.length() > 100 ? argsText.substring(0, 100) + "[скрыто для сокращения записи]" : argsText;
            if (args.length != 2) {
                throw new Exception(String.format("""
                        аргументы должны содержать два пути к файлам, но
                        %s""", (args.length > 0 ? "аргументы содержат " + argsForDisplay : "аргументы отсутствуют"))
                        .replace("\n", "\\n")
                        .replace("\t", "\\t")
                        .replace("\r", "\\r"));
            }

            classifyEllipsePoints(args[0], args[1]);
        } catch (Exception e) {
            System.out.println("ошибка: " + e.getMessage());
        }
    }

    private static void classifyEllipsePoints(String ellipsePath, String pointsPath) throws Exception {
        try (BufferedReader ellipseReader = new BufferedReader(new FileReader(ellipsePath));
             BufferedReader pointsReader = new BufferedReader(new FileReader(pointsPath))) {
            int count = 0;

            Point center = parsePoint(ellipseReader.readLine(), ++count);
            Point radii = parsePoint(ellipseReader.readLine(), ++count);

            if (radii.x <= 0 || radii.y <= 0) {
                throw new Exception(String.format("радиусы отрицательны или равны нулю, радиусы: %s %s", radii.x, radii.y));
            }

            String line;
            count = 0;

            while ((line = pointsReader.readLine()) != null && count < 100) {
                Point p = parsePoint(line, ++count);

                validPoint(p);
                double dx = p.x - center.x;
                double dy = p.y - center.y;
                double a = radii.x;
                double b = radii.y;
                double value = (dx * dx) / (a * a) + (dy * dy) / (b * b);

                if (Math.abs(value - 1.0) < EPS) {
                    System.out.println(0);
                } else if (value < 1.0) {
                    System.out.println(1);
                } else {
                    System.out.println(2);
                }
            }
        } catch (IOException e) {
            throw new Exception(String.format("не получилось прочитать файл по пути %s или файл по пути %s", ellipsePath, pointsPath));
        }
    }

    private static Point parsePoint(String line, int count) throws Exception {
        if (line == null || line.isEmpty()) {
            throw new Exception(String.format("строка номер %s пустая", count));
        }
        String[] pair = line.trim().split("\\s+");
        if (pair.length != 2) {
            throw new Exception(String.format("на строке номер %s должно быть два числа через пробел, содержание строки: %s", count, line));
        }
        try {
            return new Point(Double.parseDouble(pair[0]), Double.parseDouble(pair[1]));
        } catch (NumberFormatException e) {
            throw new Exception(String.format("неверный формат чисел на строке номер %s, содержание строки: %s", count, line));
        }
    }

    private static void validPoint(Point p) throws Exception {
        double absX = Math.abs(p.x);
        double absY = Math.abs(p.y);
        if ((!(absX >= MIN && absX <= MAX) && absX > 0) ||
                (!(absY >= MIN && absY <= MAX) && absY > 0)) {
            throw new Exception(String.format("координаты вышли за пределы задачи от min = %f до max = %f", MIN, MAX));
        }
    }
}