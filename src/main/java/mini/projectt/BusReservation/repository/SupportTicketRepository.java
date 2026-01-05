package mini.projectt.BusReservation.repository;

import mini.projectt.BusReservation.model.message.SupportTicket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.transaction.Transactional;

import java.util.List;

public interface SupportTicketRepository extends JpaRepository<SupportTicket, Long> {

    @Query("""
        SELECT t FROM SupportTicket t
        WHERE t.receiverId = :userId
          AND t.receiverRole = :role
        ORDER BY t.createdAt DESC
    """)
    List<SupportTicket> findInbox(
            @Param("userId") Long userId,
            @Param("role") String role
    );

    @Query("""
        SELECT t FROM SupportTicket t
        WHERE t.senderId = :userId
          AND t.senderRole = :role
        ORDER BY t.createdAt DESC
    """)
    List<SupportTicket> findSent(
            @Param("userId") Long userId,
            @Param("role") String role
    );

    @Query("""
        SELECT t FROM SupportTicket t
        WHERE t.parentTicket.id = :parentId
           OR t.id = :parentId
        ORDER BY t.createdAt ASC
    """)
    List<SupportTicket> findConversation(
            @Param("parentId") Long parentId
    );

    @Query("""
        SELECT COUNT(t) FROM SupportTicket t
        WHERE t.receiverId = :userId
          AND t.receiverRole = :role
          AND t.isRead = false
    """)
    long countUnread(
            @Param("userId") Long userId,
            @Param("role") String role
    );

    @Transactional
    @Modifying
    @Query("""
        UPDATE SupportTicket t
        SET t.isRead = true
        WHERE t.id = :ticketId
    """)
    void markAsRead(
            @Param("ticketId") Long ticketId
    );
}
