public abstract class User implements Observer{
    
    String name;
    Location location;

    String email;

    public User(Location location, String email, String name) {
        this.location = location;
        this.email = email;
        this.name = name;
    }

    public Location getLocation() {
        return location;
    }

    public void setLocation(Location location) {
        this.location = location;
    }




}
