package mini.projectt.BusReservation.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import mini.projectt.BusReservation.model.bus.BusRequest;
import mini.projectt.BusReservation.model.bus.BusRequestDocument;

public interface BusRequestDocumentRepository
        extends JpaRepository<BusRequestDocument, Long> {

    // 🔹 Get all documents for a bus request
    List<BusRequestDocument> findByBusRequest(BusRequest busRequest);

    // 🔹 Get documents by type (RC, INSURANCE, PERMIT, etc.)
    List<BusRequestDocument> findByBusRequestAndDocumentType(
            BusRequest busRequest,
            String documentType
    );

    // 🔹 Check if a document already exists for a request
    boolean existsByBusRequestAndDocumentType(
            BusRequest busRequest,
            String documentType
    );
}
