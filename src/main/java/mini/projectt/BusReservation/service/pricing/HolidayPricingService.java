package mini.projectt.BusReservation.service.pricing;

import lombok.RequiredArgsConstructor;
import mini.projectt.BusReservation.dto.pricing.HolidayPricingRequestDTO;
import mini.projectt.BusReservation.model.owner.Owner;
import mini.projectt.BusReservation.model.pricing.HolidayPricing;
import mini.projectt.BusReservation.repository.HolidayPricingRepository;
import mini.projectt.BusReservation.repository.ownerRepository.OwnerRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class HolidayPricingService {

    private final HolidayPricingRepository repo;
    private final OwnerRepository ownerRepository;

    /* ================= ADD HOLIDAY ================= */

    @Transactional
    public HolidayPricing addHoliday(
            HolidayPricingRequestDTO dto,
            Long ownerId
    ) {
        Owner owner = ownerRepository.findById(ownerId)
                .orElseThrow(() -> new RuntimeException("Owner not found"));

        HolidayPricing h = new HolidayPricing();
        h.setHolidayDate(dto.getHolidayDate());
        h.setHolidayName(dto.getHolidayName());
        h.setState(dto.getState());
        h.setSource(dto.getSource());
        h.setDestination(dto.getDestination());
        h.setSurgePercent(dto.getSurgePercent());
        h.setOwner(owner);   // ✅ FIXED
        h.setActive(true);

        return repo.save(h);
    }

    /* ================= GET OWNER HOLIDAYS ================= */

    public List<HolidayPricing> getOwnerHolidays(Long ownerId) {
        return repo.findByOwner_Id(ownerId);  // ✅ FIXED
    }

    /* ================= ENABLE / DISABLE ================= */

    @Transactional
    public void toggleHoliday(Long id, boolean active) {
        HolidayPricing h = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Holiday not found"));
        h.setActive(active);
    }
}
