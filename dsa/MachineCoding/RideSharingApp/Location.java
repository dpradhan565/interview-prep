
class Location {

    double lattitude;
    double longitude;

    public Location(double longitude, double lattitude) {
        this.longitude = longitude;
        this.lattitude = lattitude;
    }


    public double findDistance(Location two){
        //Eucledian distance formula
        double dx = this.lattitude-two.lattitude;
        double dy = this.longitude-two.longitude;
        return Math.sqrt(dx*dx+dy*dy);

    }

}
