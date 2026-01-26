import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class Task4 {
    public static void main(String[] args) {
        try {
            final String argsText = Arrays.toString(args);
            final String argsForDisplay = argsText.length() > 100 ? argsText.substring(0, 100) + "[скрыто для сокращения записи]" : argsText;
            if (args.length != 1) {
                throw new Exception(String.format("""
                        аргументы должны содержать путь к файлу, но
                        %s""", (args.length > 0 ? "аргументы содержат " + argsForDisplay : "аргументы отсутствуют"))
                        .replace("\n", "\\n")
                        .replace("\t", "\\t")
                        .replace("\r", "\\r"));
            }

            List<Integer> numbers = readFile(args[0]);

            switch (numbers.size()) {
                case 1 -> System.out.println("0");
                case 2 -> System.out.println(safeDiff(numbers.get(0), numbers.get(1)));
                default -> findMinMoves(numbers);
            }
        } catch (Exception e) {
            System.out.println("ошибка: " + e.getMessage());
        }
    }

    private static List<Integer> readFile(String filePath) throws Exception {
        List<Integer> numbers = new ArrayList<>();
        int count = 0;

        try (BufferedReader numberReader = new BufferedReader(new FileReader(filePath))) {
            String line;

            while ((line = numberReader.readLine()) != null) {
                count++;
                line = line.trim();

                if (line.isEmpty()) {
                    throw new Exception(String.format("при чтении файла попалась пустая строка номер %s", count));
                }

                numbers.add(Integer.parseInt(line));
            }

            if (numbers.isEmpty()) {
                throw new Exception(String.format("файл по пути %s не содержит чисел", filePath));
            }

            return numbers;
        } catch (IOException e) {
            throw new Exception(String.format("не получилось прочитать файл по пути %s", filePath));
        } catch (NumberFormatException e) {
            throw new Exception(String.format("нельзя преобразовать строку номер %s файла по пути %s в 32-битное знаковое целое число", count, filePath));
        }
    }

    private static void findMinMoves(List<Integer> numbers) throws Exception {
        Collections.sort(numbers);

        int median = numbers.get(numbers.size() / 2);

        long moves = 0L;

        for (int number : numbers) {
            moves = moves + (safeDiff(number, median));

            if (moves > 20) {
                throw new Exception("20 ходов недостаточно для приведения всех элементов массива к одному числу");
            }
        }

        System.out.println(moves);
    }

    private static long safeDiff(int number, int median) {
        long diff = (long) number - (long) median;
        if (diff < 0) {
            return -diff;
        } else {
            return diff;
        }
    }
}