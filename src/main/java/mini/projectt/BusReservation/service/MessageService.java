package mini.projectt.BusReservation.service;

import mini.projectt.BusReservation.model.auth.User;
import mini.projectt.BusReservation.model.message.Message;
import mini.projectt.BusReservation.repository.MessageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class MessageService {

    @Autowired
    private MessageRepository messageRepo;

    public void sendMessage(String subject, String content, User receiver) {
        Message msg = new Message();
        msg.setSubject(subject);
        msg.setContent(content);
        msg.setReceiver(receiver);
        msg.setSentAt(LocalDateTime.now());
        messageRepo.save(msg);
    }
}
