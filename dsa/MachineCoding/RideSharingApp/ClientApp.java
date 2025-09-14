public class ClientApp {
    public static void main(String[] args) {
        RideSharingApplication app = new RideSharingApplication();  
        Driver driver = new Driver(new Location(1, 1), "abc", "Aman", new Car("KA-01-12345"));
        Passenger passenger = new Passenger(new Location(2, 2), "xyz", "Dhaneshwar");
        FareStrategy fareStrategy = new StandardStrategy();
        Location destination = new Location(5, 5);
        app.addDriver(driver);
        app.requestRide(passenger, destination, fareStrategy);
    }
}
