import java.util.Arrays;

public class Task1 {
    public static void main(String[] args) {
        try {
            final String argsText = Arrays.toString(args);
            final String argsForDisplay = argsText.length() > 100 ? argsText.substring(0, 100) + "[скрыто для сокращения записи]" : argsText;
            if (args.length != 4) {
                throw new Exception(String.format("""
                        аргументы должны содержать четыре 32-битных положительных целых числа, но
                        %s""", (args.length > 0 ? "аргументы содержат " + argsForDisplay : "аргументы отсутствуют"))
                        .replace("\n", "\\n")
                        .replace("\t", "\\t")
                        .replace("\r", "\\r"));
            }

            StringBuilder path1 = buildCyclePath(args[0], args[1], 1000);
            StringBuilder path2 = buildCyclePath(args[2], args[3], 1000);

            StringBuilder combined = path1.append(path2);
            System.out.println(combined);
        } catch (Exception e) {
            System.out.println("ошибка " + e.getMessage());
        }
    }

    public static StringBuilder buildCyclePath(String s1, String s2, int maxCycleLength) throws Exception {
        int n, m;
        try {
            n = Integer.parseInt(s1);
            m = Integer.parseInt(s2);
        } catch (NumberFormatException e) {
            throw new Exception(String.format("нельзя преобразовать один или оба из аргументов %s и %s в 32-битное знаковое целое число", s1,s2));
        }

        if (n < 2 || m < 2) throw new Exception(String.format("аргументы %d и %d должны быть больше 2", n, m));

        int cycleLength = n / greatestCommonDivisor(n, m);
        if (cycleLength > maxCycleLength) {
            return new StringBuilder("[слишком длинный цикл на " + cycleLength + " элементов]");
        }
        int estimatedLength = cycleLength * s1.length();
        StringBuilder path = new StringBuilder(estimatedLength);
        int index = 0;
        do {
            path.append(index + 1);
            index = (index + m - 1) % n;
        } while (index != 0);

        return path;
    }

    private static int greatestCommonDivisor(int a, int b) {
        while (b != 0) {
            int temp = b;
            b = a % b;
            a = temp;
        }
        return a;
    }
}