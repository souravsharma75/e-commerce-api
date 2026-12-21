package in.souravcom.service;

import in.souravcom.dto.RegisterRequest;
import in.souravcom.dto.UserResponse;
import in.souravcom.entity.User;
import in.souravcom.enums.Role;
import in.souravcom.exception.EmailAlreadyExistsException;
import in.souravcom.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public UserResponse register(RegisterRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase(Locale.ROOT);
        if(userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new EmailAlreadyExistsException("Email already exists");
        }
        String encodedPassword = passwordEncoder.encode(request.password());
        User user = new User();
        user.setFullName(request.fullName().trim());
        user.setEmail(normalizedEmail);
        user.setPassword(encodedPassword);
        user.setRole(Role.CUSTOMER);
        User savedUser = userRepository.save(user);
        return UserResponse.from(savedUser);
    }
}
