
package dsa_game_project;


public class PathNode {
    private Location location;
    private int distance;
    private PathNode parent;
    
    public PathNode(Location location, int distance) {
        this.location = location;
        this.distance = distance;
        this.parent = null;
    }
    
    public PathNode(Location location, int distance, PathNode parent) {
        this.location = location;
        this.distance = distance;
        this.parent = parent;
    }
    
    // Getters and setters
    public Location getLocation() { return location; }
    public int getDistance() { return distance; }
    public PathNode getParent() { return parent; }
    
    public void setLocation(Location location) { this.location = location; }
    public void setDistance(int distance) { this.distance = distance; }
    public void setParent(PathNode parent) { this.parent = parent; }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        PathNode pathNode = (PathNode) obj;
        return location.equals(pathNode.location);
    }
    
    @Override
    public int hashCode() {
        return location.hashCode();
    }
    
    @Override
    public String toString() {
        return "PathNode{location=" + location + ", distance=" + distance + "}";
    }
}
