package mini.projectt.BusReservation.controller;

import mini.projectt.BusReservation.model.User;
import mini.projectt.BusReservation.repository.UserRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserRepository userRepository;

    public UserController(UserRepository userRepository) {

        this.userRepository = userRepository;
    }

    @PostMapping("/register")
    public User register(@RequestBody User user) {

        return userRepository.save(user);
    }

    @PostMapping("/login")
    public String login(@RequestBody User user) {
        return userRepository.findByEmail(user.getEmail())
                .filter(u -> u.getPassword().equals(user.getPassword()))
                .map(u -> "Login Successful")
                .orElse("Invalid Credentials");
    }

    @GetMapping
    public List<User> getAllUsers() {

        return userRepository.findAll();
    }
}
