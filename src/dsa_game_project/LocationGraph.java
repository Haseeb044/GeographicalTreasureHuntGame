

package dsa_game_project;

import java.util.*;

public class LocationGraph {
    private HashMap<Location, ArrayList<Location>> adjacencyList;
    
    public LocationGraph() {
        adjacencyList = new HashMap<>();
    }
    
    public void addLocation(Location location) {
        if (!adjacencyList.containsKey(location)) {
            adjacencyList.put(location, new ArrayList<>());
        }
    }
    
    public void addConnection(Location loc1, Location loc2) {
        addLocation(loc1);
        addLocation(loc2);
        
        adjacencyList.get(loc1).add(loc2);
        adjacencyList.get(loc2).add(loc1);
    }
    
    public ArrayList<Location> getConnections(Location location) {
        return adjacencyList.getOrDefault(location, new ArrayList<>());
    }
    
    public boolean areConnected(Location loc1, Location loc2) {
        if (!adjacencyList.containsKey(loc1)) {
            return false;
        }
        return adjacencyList.get(loc1).contains(loc2);
    }
    
    public Set<Location> getAllLocations() {
        return adjacencyList.keySet();
    }
    
    // Find shortest path using BFS
    public ArrayList<Location> findShortestPath(Location start, Location end) {
        if (!adjacencyList.containsKey(start) || !adjacencyList.containsKey(end)) {
            return new ArrayList<>();
        }
        
        Queue<Location> queue = new LinkedList<>();
        HashMap<Location, Location> parent = new HashMap<>();
        HashSet<Location> visited = new HashSet<>();
        
        queue.offer(start);
        visited.add(start);
        parent.put(start, null);
        
        while (!queue.isEmpty()) {
            Location current = queue.poll();
            
            if (current.equals(end)) {
                // Reconstruct path
                ArrayList<Location> path = new ArrayList<>();
                Location node = end;
                while (node != null) {
                    path.add(0, node);
                    node = parent.get(node);
                }
                return path;
            }
            
            for (Location neighbor : adjacencyList.get(current)) {
                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    parent.put(neighbor, current);
                    queue.offer(neighbor);
                }
            }
        }
        
        return new ArrayList<>(); // No path found
    }
    
    // Calculate distance between two locations
    public int calculateDistance(Location loc1, Location loc2) {
        return Math.abs(loc1.getRow() - loc2.getRow()) + Math.abs(loc1.getCol() - loc2.getCol());
    }
}
