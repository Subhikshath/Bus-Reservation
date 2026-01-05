package mini.projectt.BusReservation.repository;

import mini.projectt.BusReservation.model.message.Message;
import mini.projectt.BusReservation.model.auth.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Long> {

    List<Message> findByReceiver(User receiver);

    List<Message> findBySender(User sender);
}
