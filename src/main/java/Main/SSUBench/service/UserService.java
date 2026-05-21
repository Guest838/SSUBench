package Main.SSUBench.service;

import Main.SSUBench.dto.BidDTO;
import Main.SSUBench.dto.UserDTO;
import Main.SSUBench.entity.User;
import Main.SSUBench.entity.UserRoles;
import Main.SSUBench.exception_handler.BusinessException;
import Main.SSUBench.mapper.UserMapper;
import Main.SSUBench.repository.UserRepository;
import Main.SSUBench.repository.UserRolesRepository;
import Main.SSUBench.security.jwt.JwtContextDetails;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;


@Service
public class UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final UserRolesRepository userRolesRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, UserMapper userMapper, UserRolesRepository userRolesRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.userRolesRepository =userRolesRepository;
        this.passwordEncoder = passwordEncoder;
    }
    public Page<UserDTO> findByUserId(@PageableDefault(size = 20, sort = "id", direction = Sort.Direction.DESC)Pageable pageable, JwtContextDetails user) {
        Long id = user.claims().get("id", Long.class);
        return userMapper.toDtoPage(userRepository.findByUserId(id,pageable));
    }
    public Page<UserDTO> findAll(Pageable pageable) {
        return userMapper.toDtoPage(userRepository.findAll(pageable));
    }

    @Transactional
    public UserDTO create(UserDTO userDTO) {


        if (userRepository.findByUsername(userDTO.getUsername()).isPresent())
        {
           throw new BusinessException(HttpStatus.CONFLICT, "Пользователь с таким именем уже существует");
        }
        userDTO.setPassword(passwordEncoder.encode(userDTO.getPassword()));

        User user = userMapper.toEntity(userDTO);
        user.setCreatedAt(OffsetDateTime.now());
        if (user.getBalance()==null) {
            user.setBalance(0.0);
        }
        if (user.getReservedBalance()==null) {
            user.setReservedBalance(0.0);
        }
        user.setIsBlocked(false);
        for (String  element :user.getRoles()) {
            if (!element.equals("CUSTOMER") && !element.equals("EXECUTOR") && !element.equals("ADMIN")) {
                throw new BusinessException(HttpStatus.BAD_REQUEST, "Пользователь не может иметь роль, отличную от customer и executor");
            }

        }
        User result = userRepository.save(user);
        for (String  element :userDTO.getRoles()) {
            UserRoles userRoles = new UserRoles();
            userRoles.setRole(element);
            userRoles.setUser_id(result.getId());
            userRolesRepository.save(userRoles);
        }

        return userMapper.toDto(result);

    }

    public UserDTO findById(Long id) throws BusinessException {
        return userMapper.toDto(userRepository.findById(id).orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Пользователь с таким ID не найден")));
    }

    public String block(Long id) throws BusinessException {
        User entity = userRepository.findById(id).orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Пользователь не найден"));
        entity.setIsBlocked(true);
        userRepository.save(entity);
        return "Пользователь заблокирован";
    }

    public String unblock(Long id) throws BusinessException {
        User entity = userRepository.findById(id).orElseThrow(() ->  new BusinessException(HttpStatus.NOT_FOUND, "Пользователь не найден"));
        entity.setIsBlocked(false);
        userRepository.save(entity);
        return "Пользователь разблокирован";
    }


    public void deleteById(Long id) {
        if (userRepository.findById(id).isEmpty())
        {
            throw new BusinessException(HttpStatus.NOT_FOUND, "Пользователя с таким именем не существует");
        }
        userRepository.deleteById(id);
    }

    public UserDTO update(Long id, UserDTO userDTO) {
        userDTO.setPassword(passwordEncoder.encode(userDTO.getPassword()));
        User entity = userRepository.findById(id)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Пользователь не найден"));
        userMapper.updateEntity(userDTO, entity);
        entity.setId(id);
        if (entity.getBalance()==null)
        {
            entity.setBalance(0.0);
        }
        if (entity.getReservedBalance()==null)
        {
            entity.setReservedBalance(0.0);
        }
        userRepository.save(entity);

        return userMapper.toDto(entity);
    }


}

