package bg.softuni.booknestadvanced.service;

import bg.softuni.booknestadvanced.mapper.UserMapper;
import bg.softuni.booknestadvanced.model.dto.UserDto;
import bg.softuni.booknestadvanced.model.dto.UserEditRequest;
import bg.softuni.booknestadvanced.model.dto.UserRegisterRequest;
import bg.softuni.booknestadvanced.model.entity.User;
import bg.softuni.booknestadvanced.model.enums.UserRole;
import bg.softuni.booknestadvanced.model.security.BookNestUserDetails;
import bg.softuni.booknestadvanced.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.Collection;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            UserMapper userMapper
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.userMapper = userMapper;
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "User with username '%s' was not found."
                                        .formatted(username)
                        )
                );

        return new BookNestUserDetails(
                user.getId(),
                user.getUsername(),
                user.getPassword(),
                user.getRole()
        );
    }

    public boolean register(UserRegisterRequest request) {
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            return false;
        }

        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            return false;
        }

        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            return false;
        }

        User user = new User()
                .setUsername(request.getUsername())
                .setEmail(request.getEmail())
                .setPassword(passwordEncoder.encode(request.getPassword()))
                .setRole(UserRole.USER);

        userRepository.save(user);

        return true;
    }

    public List<UserDto> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(userMapper::toDto)
                .toList();
    }

    public UserDto getUserById(UUID id) {
        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found")
                );

        return userMapper.toDto(user);
    }

    public void updateUser(UUID id, UserEditRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found")
                );

        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        user.setRole(request.getRole());

        userRepository.save(user);
    }

    public long getUsersCount() {
        return userRepository.count();
    }

    public Map<UUID, String> getUsernamesByIds(Collection<UUID> userIds) {
        return userRepository.findAllById(userIds)
                .stream()
                .collect(Collectors.toMap(
                        User::getId,
                        User::getUsername
                ));
    }
}