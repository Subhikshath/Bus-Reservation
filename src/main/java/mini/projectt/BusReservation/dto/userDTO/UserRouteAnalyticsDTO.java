package mini.projectt.BusReservation.dto.userDTO;

public class UserRouteAnalyticsDTO {

    private String source;
    private String destination;
    private long trips;
    private long tickets;
    private double totalSpent;

    // 🔥 REQUIRED by JPQL constructor expression
    public UserRouteAnalyticsDTO(
            String source,
            String destination,
            long trips,
            long tickets,
            double totalSpent
    ) {
        this.source = source;
        this.destination = destination;
        this.trips = trips;
        this.tickets = tickets;
        this.totalSpent = totalSpent;
    }

    // getters (mandatory if serialized)
    public String getSource() { return source; }
    public String getDestination() { return destination; }
    public long getTrips() { return trips; }
    public long getTickets() { return tickets; }
    public double getTotalSpent() { return totalSpent; }
}
