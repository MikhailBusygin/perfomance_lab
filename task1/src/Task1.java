import java.util.Scanner;

public class Task1 {
    public static void main(String[] args) {
        if (args.length != 4) return;

        String argsAsString = String.join(" ", args);
        Scanner sc = new Scanner(argsAsString);

        int n1 = sc.nextInt();
        int m1 = sc.nextInt();
        int n2 = sc.nextInt();
        int m2 = sc.nextInt();

        processArray(n1, m1);
        processArray(n2, m2);
    }

    public static void processArray(int n, int m) {
        int current = 0;
        do {
            System.out.print(current + 1);
            current = (current + m - 1) % n;
        } while (current != 0);
    }
}