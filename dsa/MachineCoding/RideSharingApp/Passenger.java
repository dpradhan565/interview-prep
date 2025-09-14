public class Passenger extends User {
    
    public Passenger(Location location, String email, String name) {
        super(location, email, name);
    }

    @Override
    public void notify(String msg) {
        System.out.println("Passenger " + name + " received notification: " + msg);
    }
}
