package mini.projectt.BusReservation.service;

import mini.projectt.BusReservation.model.User;
import mini.projectt.BusReservation.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    // 🔹 Save new user
    public User createUser(User user) {
        return userRepository.save(user);
    }

    // 🔹 Find user by email
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    // 🔹 Find user by ID
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }
}
