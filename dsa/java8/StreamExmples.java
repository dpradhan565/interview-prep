
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class StreamExmples {

    public static void main(String[] args) {
        String s = "raman";

    }

    public String reverseString(String s) {
        String reverse = IntStream.range(0, s.length())
                .mapToObj(i -> s.charAt(s.length() - i - 1))
                .map(String::valueOf)
                .collect(Collectors.joining());
        return reverse;
    }

    public Character findFirstUniqueCharacter(String s) {
        Character charvalue = s.chars().mapToObj(c -> (char) c)
                .collect(
                        Collectors.groupingBy(Function.identity(), LinkedHashMap::new, Collectors.counting())
                )
                .entrySet().stream().filter(entry -> entry.getValue() == 1).map(Map.Entry::getKey).findFirst().orElse(null);
        return charvalue;
    }

    public Character findSecondUniqueCharacter(String s) {
        Character charvalue = s.chars().mapToObj(c -> (char) c)
                .collect(
                        Collectors.groupingBy(Function.identity(), LinkedHashMap::new, Collectors.counting())
                )
                .entrySet().stream().filter(entry -> entry.getValue() == 1).map(Map.Entry::getKey).skip(1).findFirst().orElse(null);
        return charvalue;
    }

        public void printWithFrequency(String s) {
        s.chars().mapToObj(c -> (char) c)
                .collect(
                        Collectors.groupingBy(Function.identity(), LinkedHashMap::new, Collectors.counting())
                ).entrySet().stream().filter(entry -> entry.getValue() > 3).forEach(entry -> System.out.println(entry.getKey() +" "+entry.getValue()));
                
    }

    public Character findMostFrequentCharacter(String s) {
        Character c = s.chars()
                .mapToObj(ch -> (char) ch)
                .collect(Collectors.groupingBy(
                        Function.identity(),
                        Collectors.counting()
                ))
                .entrySet()
                .stream()
                .max(Comparator.comparing(Map.Entry::getValue))
                .get()
                .getKey();
        return c;
    }

}
