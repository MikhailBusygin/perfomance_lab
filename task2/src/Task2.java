import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

public class Task2 {
    private static final double EPSILON = 1e-8;

    public static void main(String[] args) {
        if (args.length == 0) return;

        try (Scanner ellipseScanner = new Scanner(new File(args[0]));
             Scanner pointsScanner = new Scanner(new File(args[1]))) {

            double x0 = ellipseScanner.nextDouble();
            double y0 = ellipseScanner.nextDouble();
            double a = ellipseScanner.nextDouble();
            double b = ellipseScanner.nextDouble();

            if (a <= 0 || b <= 0) {
                return;
            }

            while (pointsScanner.hasNextDouble()) {
                double x = pointsScanner.nextDouble();
                double y = pointsScanner.nextDouble();

                double dx = x - x0;
                double dy = y - y0;
                double value = (dx * dx) / (a * a) + (dy * dy) / (b * b);

                if (Double.isNaN(value) || Double.isInfinite(value)) {
                    System.out.println(2);
                    continue;
                }

                if (Math.abs(value - 1.0) < EPSILON) {
                    System.out.println(0);
                } else if (value < 1.0) {
                    System.out.println(1);
                } else {
                    System.out.println(2);
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("Error " + e.getMessage());
        }
    }
}