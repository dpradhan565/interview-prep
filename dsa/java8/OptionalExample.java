import java.util.Optional;

public class OptionalExample {

    public static void main(String[] args) {
        // Create an Optional with a non-null value
        Optional<String> name = Optional.of("Amdocs");

        String value = "SomeValue";
        String resultString = Optional.ofNullable(value).map(val -> val.toUpperCase()).orElse("Default");

        // Create an empty Optional
        Optional<String> empty = Optional.empty();

        // Create an Optional that may be null
        String possibleNull = getNullableValue();
        Optional<String> optionalValue = Optional.ofNullable(possibleNull);

        // Check if value is present
        if (name.isPresent()) {
            System.out.println("Name is: " + name.get());
        }

        // Use ifPresent to avoid explicit null checks
        optionalValue.ifPresent(val -> System.out.println("Value is: " + val));

        // Provide a default value if empty
        String result = optionalValue.orElse("Default Value");
        System.out.println("Result: " + result);

        // Use map to transform the value
        String upper = name.map(String::toUpperCase).orElse("No Name");
        System.out.println("Uppercase Name: " + upper);
    }

    private static String getNullableValue() {
        return null; // Simulate a method that might return null
    }
}
