import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

public class Task4 {
    public static void main(String[] args) {
        if (args.length == 0) return;

        List<Integer> nums = new ArrayList<>();

        try (Scanner fileScanner = new Scanner(new File(args[0]))) {
            while (fileScanner.hasNextInt()) {
                nums.add(fileScanner.nextInt());
            }
        } catch (FileNotFoundException e) {
            return;
        }

        Collections.sort(nums);

        int min = nums.get(0);
        int max = nums.get(nums.size() - 1);
        int median = nums.get(nums.size() / 2);

        int movesForMedian = 0;
        for (int num : nums) {
            movesForMedian += Math.abs(num - median);
            if (movesForMedian > 20) {
                System.out.println("20 steps are not enough");
                return;
            }
        }

        int bestMoves = movesForMedian;
        for (int target = min; target <= max; target++) {
            int moves = 0;
            for (int num : nums) {
                moves += Math.abs(num - target);
                if (moves > bestMoves) break;
            }
            if (moves < bestMoves) {
                bestMoves = moves;
            }
        }
        System.out.println(bestMoves);
    }
}