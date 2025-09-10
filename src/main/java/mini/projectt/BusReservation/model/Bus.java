package mini.projectt.BusReservation.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Data;


@Entity
@Table(name = "buses")
@Data
public class Bus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "bus_no")
    private String busNo;

    @Column(name = "destination")
    private String destination;


    @Column(name = "price")
    private double price;



    @Column(name = "source")
    private String source;



    @Column(name = "travel_date")
    private String travelDate;



    @Column(name = "available_seats") // map DB column
    private int availableSeats;

    @Column(name = "total_seats") // map DB column
    private int seats;
}
