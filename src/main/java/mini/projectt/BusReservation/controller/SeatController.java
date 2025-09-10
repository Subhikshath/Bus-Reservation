package mini.projectt.BusReservation.controller;

import mini.projectt.BusReservation.model.Seat;
import mini.projectt.BusReservation.repository.SeatRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/seats")
public class SeatController {

    @Autowired
    private SeatRepository seatRepository;

    // Get all seats
    @GetMapping
    public List<Seat> getAllSeats() {
        return seatRepository.findAll();
    }

    // Get seats by Bus ID
    @GetMapping("/bus/{busId}")
    public List<Seat> getSeatsByBus(@PathVariable Long busId) {
        return seatRepository.findByBusId(busId);
    }
}
