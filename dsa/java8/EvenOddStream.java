import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class EvenOddStream {
    public static void main(String[] args) {
        int[] array = {1,2,3,4,5,6,7,8,9,10};

        Map<Boolean, List<Integer>> partitioned = Arrays.stream(array)
            .boxed()
            .collect(Collectors.partitioningBy(n -> n % 2 == 0));

        System.out.println("Even Numbers: " + partitioned.get(true));
        System.out.println("Odd Numbers: " + partitioned.get(false));
    }
}
