public class Driver extends User{

    private Vehicle vehicle;

    public Driver(Location location, String email, String name, Vehicle vehicle) {
        super(location, email, name);
        this.vehicle = vehicle;
    }

    @Override
    public void notify(String msg) {
        System.out.println("Driver " + name + " received notification: " + msg);
    }
    
    public Vehicle getVehicle() {
        return vehicle;
    }
    
}
