import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;

class RouteNotFoundException extends Exception {
    public RouteNotFoundException(String message) { super(message); }
}

class ResourceUnavailableException extends Exception {
    public ResourceUnavailableException(String message) { super(message); }
}

abstract class Vehicle {
    protected String vehicleId;
    protected int modelYear;
    protected double mileage;
    protected int capacity;
    
    public Vehicle(String vehicleId, int modelYear, double mileage, int capacity) {
        this.vehicleId = vehicleId;
        this.modelYear = modelYear;
        this.mileage = mileage;
        this.capacity = capacity;
    }

    public int getModelYear() { return modelYear; }
    public String getVehicleId() { return vehicleId; }
    public double getMileage() { return mileage; }
    public int getCapacity() { return capacity; }
    public abstract String getType();
    
    public double calculateCost(double distance, double fuelRate) {
        return (distance * fuelRate) / mileage;
    }
}

class Truck extends Vehicle {
    public Truck(String id, int year, double mileage, int capacity) { super(id, year, mileage, capacity); }
    @Override public String getType() { return "Truck"; }
}

class Van extends Vehicle {
    public Van(String id, int year, double mileage, int capacity) { super(id, year, mileage, capacity); }
    @Override public String getType() { return "Van"; }
}

class Driver {
    private String id;
    private String name;
    private int experienceYears;
    private int age; 
    private boolean isAvailable;

    public Driver(String id, String name, int experienceYears, int age) {
        this.id = id;
        this.name = name;
        this.experienceYears = experienceYears;
        this.age = age;
        this.isAvailable = true;
    }

    public int getExperienceYears() { return experienceYears; }
    public int getAge() { return age; }
    public String getName() { return name; }
    public boolean isAvailable() { return isAvailable; }
}

class Customer {
    private String id;
    private String name;
    private int loyaltyYears;

    public Customer(String id, String name, int loyaltyYears) {
        this.id = id;
        this.name = name;
        this.loyaltyYears = loyaltyYears;
    }

    public boolean isLoyal() { return loyaltyYears > 2; }
    public String getName() { return name; }
}

class Route {
    String id;
    String start;
    String end;
    double distance;

    public Route(String id, String start, String end, double distance) {
        this.id = id;
        this.start = start;
        this.end = end;
        this.distance = distance;
    }
}


public class TransportLogisticsSystem {

    static List<Vehicle> fleet = new ArrayList<>();
    static List<Driver> drivers = new ArrayList<>();
    static Map<String, Customer> customers = new HashMap<>();
    static List<Route> routes = new ArrayList<>();

    public static void main(String[] args) {
        try {
            loadCsvData();
            System.out.println("✅ Data loaded successfully.\n");
        } catch (IOException e) {
            System.out.println("❌ Error: " + e.getMessage());
            return;
        }

        Scanner scanner = new Scanner(System.in);
        System.out.println("=== Smart Logistics Optimization System ===");

        try {
            // Inputs
            System.out.print("Enter Customer ID: ");
            String custId = scanner.nextLine().trim();
            if (!customers.containsKey(custId)) {
                System.out.println("Error: Customer not found.");
                return;
            }
            Customer customer = customers.get(custId);

            System.out.print("Enter Start Location: ");
            String start = scanner.nextLine().trim();
            
            System.out.print("Enter End Location: ");
            String end = scanner.nextLine().trim();

            System.out.print("Enter Load Amount (kg): "); 
            int load = Integer.parseInt(scanner.nextLine().trim());

            processTransportRequest(customer, start, end, load);

        } catch (Exception e) {
            System.out.println("An error occurred: " + e.getMessage());
        } finally {
            scanner.close();
        }
    }

    public static void loadCsvData() throws IOException {
        String line;
        
        // Fleet
        BufferedReader fleetReader = new BufferedReader(new FileReader("fleet.csv"));
        while ((line = fleetReader.readLine()) != null) {
            if(line.startsWith("VehicleID")) continue; 
            String[] data = line.split(",");
            if(data[1].equalsIgnoreCase("Truck")) {
                fleet.add(new Truck(data[0], Integer.parseInt(data[2]), Double.parseDouble(data[3]), Integer.parseInt(data[4])));
            } else {
                fleet.add(new Van(data[0], Integer.parseInt(data[2]), Double.parseDouble(data[3]), Integer.parseInt(data[4])));
            }
        }
        fleetReader.close();

        BufferedReader driverReader = new BufferedReader(new FileReader("drivers.csv"));
        while ((line = driverReader.readLine()) != null) {
            if(line.startsWith("DriverID")) continue;
            String[] data = line.split(",");
            drivers.add(new Driver(data[0], data[1], Integer.parseInt(data[2]), Integer.parseInt(data[3])));
        }
        driverReader.close();

        
        BufferedReader custReader = new BufferedReader(new FileReader("customers.csv"));
        while ((line = custReader.readLine()) != null) {
            if(line.startsWith("CustomerID")) continue;
            String[] data = line.split(",");
            customers.put(data[0], new Customer(data[0], data[1], Integer.parseInt(data[2])));
        }
        custReader.close();

        
        BufferedReader routeReader = new BufferedReader(new FileReader("routes.csv"));
        while ((line = routeReader.readLine()) != null) {
            if(line.startsWith("RouteID")) continue;
            String[] data = line.split(",");
            routes.add(new Route(data[0], data[1], data[2], Double.parseDouble(data[3])));
        }
        routeReader.close();
    }

    public static void processTransportRequest(Customer customer, String start, String end, int load) 
            throws RouteNotFoundException, ResourceUnavailableException {
        
        
        Route selectedRoute = null;
        for(Route r : routes) {
            if((r.start.equalsIgnoreCase(start) && r.end.equalsIgnoreCase(end)) ||
               (r.start.equalsIgnoreCase(end) && r.end.equalsIgnoreCase(start))) {
                selectedRoute = r;
                break;
            }
        }
        if (selectedRoute == null) throw new RouteNotFoundException("No route found.");

        System.out.println("\n--- Calculating Logistics ---");
        System.out.println("Route: " + start + " -> " + end + " (" + selectedRoute.distance + " km)");
        System.out.println("Load: " + load + " kg");

        boolean isLongDistance = selectedRoute.distance > 200;
        Vehicle selectedVehicle = getOptimalVehicle(load, isLongDistance);

        boolean needsExpert = customer.isLoyal() || isLongDistance;
        Driver selectedDriver = getOptimalDriver(needsExpert);

        double fuelRate = 100.0;
        double totalCost = selectedVehicle.calculateCost(selectedRoute.distance, fuelRate);

        System.out.println("\n=== Final Trip Manifest ===");
        System.out.println("Customer Status: " + (customer.isLoyal() ? "VIP (Loyal)" : "Standard"));
        System.out.println("Vehicle Allocated: " + selectedVehicle.getType() + " [" + selectedVehicle.getVehicleId() + "]");
        System.out.println("   -> Capacity: " + selectedVehicle.getCapacity() + "kg (Efficient fit for " + load + "kg)");
        System.out.println("   -> Model: " + selectedVehicle.getModelYear() + " (" + (selectedVehicle.getModelYear() > 2020 ? "Newer" : "Older") + ")");
        System.out.println("Driver Assigned: " + selectedDriver.getName());
        System.out.println("   -> Age: " + selectedDriver.getAge() + " | Exp: " + selectedDriver.getExperienceYears() + " yrs");
        System.out.printf("Total Cost: Rs. %.2f\n", totalCost);
    }

    private static Vehicle getOptimalVehicle(int load, boolean isLongDistance) throws ResourceUnavailableException {

        List<Vehicle> capableVehicles = new ArrayList<>();
        for(Vehicle v : fleet) {
            if (v.getCapacity() >= load) {
                capableVehicles.add(v);
            }
        }

        if (capableVehicles.isEmpty()) {
            throw new ResourceUnavailableException("Load too heavy! No vehicle in fleet can carry " + load + "kg.");
        }

        boolean canFitInVan = false;
        for (Vehicle v : capableVehicles) {
            if (v.getType().equals("Van")) {
                canFitInVan = true;
                break;
            }
        }

        List<Vehicle> bestTypeVehicles = new ArrayList<>();
        if (canFitInVan) {

            for(Vehicle v : capableVehicles) {
                if(v.getType().equals("Van")) bestTypeVehicles.add(v);
            }
        } else {

            bestTypeVehicles.addAll(capableVehicles);
        }


        bestTypeVehicles.sort((v1, v2) -> Integer.compare(v2.getModelYear(), v1.getModelYear()));

        if (isLongDistance) {
            return bestTypeVehicles.get(0); 
        } else {
            return bestTypeVehicles.get(bestTypeVehicles.size() - 1); 
        }
    }

    private static Driver getOptimalDriver(boolean needsExpert) throws ResourceUnavailableException {
        List<Driver> available = new ArrayList<>(drivers);
        if (available.isEmpty()) throw new ResourceUnavailableException("No drivers");

        available.sort((d1, d2) -> Integer.compare(d2.getExperienceYears(), d1.getExperienceYears()));

        if (needsExpert) {
            return available.get(0);
        } else {
            return available.get(available.size() - 1);
        }
    }
}