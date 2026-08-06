package bg.softuni.booknestadvanced.service;

import bg.softuni.booknestadvanced.exception.UserNotFoundException;
import bg.softuni.booknestadvanced.mapper.UserMapper;
import bg.softuni.booknestadvanced.model.dto.UserDto;
import bg.softuni.booknestadvanced.model.dto.UserEditRequest;
import bg.softuni.booknestadvanced.model.dto.UserRegisterRequest;
import bg.softuni.booknestadvanced.model.entity.User;
import bg.softuni.booknestadvanced.model.enums.UserRole;
import bg.softuni.booknestadvanced.model.security.BookNestUserDetails;
import bg.softuni.booknestadvanced.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class UserService implements UserDetailsService {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(UserService.class);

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
                .orElseThrow(() -> {

                    LOGGER.warn(
                            "Authentication failed because user '{}' was not found.",
                            username
                    );

                    return new UsernameNotFoundException(
                            "User with username '%s' was not found."
                                    .formatted(username)
                    );
                });

        LOGGER.debug(
                "User '{}' was loaded for authentication.",
                username
        );

        return new BookNestUserDetails(
                user.getId(),
                user.getUsername(),
                user.getPassword(),
                user.getRole()
        );
    }

    public boolean register(UserRegisterRequest request) {

        LOGGER.info(
                "Registering user '{}'.",
                request.getUsername()
        );

        if (!request.getPassword().equals(request.getConfirmPassword())) {

            LOGGER.warn(
                    "Registration failed for user '{}': passwords do not match.",
                    request.getUsername()
            );

            return false;
        }

        if (userRepository.findByUsername(request.getUsername()).isPresent()) {

            LOGGER.warn(
                    "Registration failed: username '{}' already exists.",
                    request.getUsername()
            );

            return false;
        }

        if (userRepository.findByEmail(request.getEmail()).isPresent()) {

            LOGGER.warn(
                    "Registration failed: email '{}' already exists.",
                    request.getEmail()
            );

            return false;
        }

        User user = new User()
                .setUsername(request.getUsername())
                .setEmail(request.getEmail())
                .setPassword(passwordEncoder.encode(request.getPassword()))
                .setRole(UserRole.USER);

        User savedUser = userRepository.save(user);

        LOGGER.info(
                "User '{}' with id {} successfully registered.",
                savedUser.getUsername(),
                savedUser.getId()
        );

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
                .orElseThrow(() -> {

                    LOGGER.warn(
                            "User with id {} was not found.",
                            id
                    );

                    return new UserNotFoundException(
                            "User with id '%s' was not found."
                                    .formatted(id)
                    );
                });

        return userMapper.toDto(user);
    }

    public void updateUser(UUID id, UserEditRequest request) {

        LOGGER.info(
                "Updating user with id {}.",
                id
        );

        User user = userRepository.findById(id)
                .orElseThrow(() -> {

                    LOGGER.warn(
                            "User with id {} was not found during update.",
                            id
                    );

                    return new UserNotFoundException(
                            "User with id '%s' was not found."
                                    .formatted(id)
                    );
                });

        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        user.setRole(request.getRole());

        userRepository.save(user);

        LOGGER.info(
                "User with id {} successfully updated.",
                id
        );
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