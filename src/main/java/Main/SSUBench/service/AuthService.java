package Main.SSUBench.service;

import Main.SSUBench.dto.LoginRequestDTO;
import Main.SSUBench.dto.RegistrationRequestDTO;
import Main.SSUBench.dto.UserDTO;
import Main.SSUBench.entity.User;
import Main.SSUBench.entity.UserRoles;
import Main.SSUBench.exception_handler.BusinessException;
import Main.SSUBench.mapper.UserMapper;
import Main.SSUBench.repository.UserRepository;
import Main.SSUBench.repository.UserRolesRepository;
import Main.SSUBench.security.jwt.JwtTokenProvider;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final UserRolesRepository userRolesRepository;

    public AuthService(UserRepository userRepository, UserMapper userMapper, PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager, JwtTokenProvider jwtTokenProvider, UserRolesRepository userRolesRepository) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
        this.userRolesRepository = userRolesRepository;
    }

    @Transactional
    public UserDTO register(RegistrationRequestDTO registrationRequestDTO) throws BusinessException {
        if (!registrationRequestDTO.getRoles().contains("CUSTOMER") && !registrationRequestDTO.getRoles().contains("EXECUTOR")) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Пользователь не может иметь роль, отличную от customer и executor");
        } else {
            for (String element : registrationRequestDTO.getRoles()) {
                if (!element.equals("CUSTOMER") && !element.equals("EXECUTOR")) {
                    throw new BusinessException(HttpStatus.BAD_REQUEST, "Пользователь не может иметь роль, отличную от customer и executor");
                }
            }
            registrationRequestDTO.setPassword(passwordEncoder.encode(registrationRequestDTO.getPassword()));
            User user = new User();
            user.setUsername(registrationRequestDTO.getUsername());
            user.setPassword(registrationRequestDTO.getPassword());
            user.setIsBlocked(false);
            user.setEmail(registrationRequestDTO.getEmail());
            user.setBalance(0.0);
            user.setReservedBalance(0.0);
            user.setCreatedAt(OffsetDateTime.now());
            User result = userRepository.save(user);
            for (String element : registrationRequestDTO.getRoles()) {
                UserRoles userRoles = new UserRoles();
                userRoles.setRole(element);
                userRoles.setUser_id(result.getId());
                userRolesRepository.save(userRoles);
            }
            return userMapper.toDto(result);
        }
    }

    public String login(LoginRequestDTO loginRequestDTO) throws BusinessException {

        UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken = new UsernamePasswordAuthenticationToken(loginRequestDTO.getUsername(), loginRequestDTO.getPassword());
        Authentication auth = authenticationManager.authenticate(usernamePasswordAuthenticationToken);
        User user = (User) auth.getPrincipal();
        try {
            return jwtTokenProvider.generateToken(user.getUsername(), user.getRoles(), user.getId());
        } catch (Exception e) {
            throw new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR, "NullPointerException");
        }

    }
}





