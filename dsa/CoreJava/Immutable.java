final class Immutable {
    private final int name;
    private final Address address;
    Immutable(int name, Address address) {
        this.name = name;
        this.address = new Address(address.getStreet(), address.getCity());
    }
    public int getName() {
        return name;
    }
    public Address getAddress() {
        return new Address(address.getStreet(), address.getCity());
    }

    public static void main(String[] args) {
        Address address = new Address("123 Main St", "New York");
        Immutable immutable = new Immutable(1, address);
        System.out.println("Name: " + immutable.getName());
        System.out.println("Street: " + immutable.getAddress().getStreet());
        System.out.println("City: " + immutable.getAddress().getCity());

        // Attempting to modify the address will not affect the original object, since we are return in a new object
        System.out.println("After modification:");
        immutable.getAddress().setStreet("Thana road");
        System.out.println("Street: " + immutable.getAddress().getStreet());
    }

}
class Address {
    private String street;
    private String city;

    public Address(String street, String city) {
        this.street = street;
        this.city = city;
    }
    public void setStreet(String street) {
        this.street = street;
    }

    public String getStreet() {
        return street;
    }
    public void setCity(String city) {
        this.city = city;
    }
    public String getCity() {
        return city;
    }
}
