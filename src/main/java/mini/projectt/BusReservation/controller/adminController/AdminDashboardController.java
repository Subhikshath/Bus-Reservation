package mini.projectt.BusReservation.controller.adminController;

import mini.projectt.BusReservation.model.bus.Bus;
import mini.projectt.BusReservation.repository.BusRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminDashboardController {

    @Autowired
    private BusRepository busRepo;

    // ADMIN → all buses in system
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @GetMapping("/buses")
    public List<Bus> getAllBuses() {
        return busRepo.findAll();
    }

    // ADMIN → single bus details
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @GetMapping("/buses/{id}")
    public Bus getBus(@PathVariable Long id) {
        return busRepo.findById(id).orElseThrow();
    }
}
