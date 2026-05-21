package Main.SSUBench.service;

import Main.SSUBench.entity.User;
import Main.SSUBench.entity.UserRoles;
import Main.SSUBench.exception_handler.BusinessException;
import Main.SSUBench.repository.UserRepository;
import Main.SSUBench.repository.UserRolesRepository;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;
    private final UserRolesRepository userRolesRepository;




    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(@NotNull String username) throws UsernameNotFoundException {
        User dbUser = userRepository.findByUsername(username)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND,"Пользователь не найден: " + username));
        Long user_id = dbUser.getId();
        Optional<List<UserRoles>> dbRoles = userRolesRepository.findByUserId(user_id);
        Set<String> roles = new HashSet<>();
        if (dbRoles.isPresent()){
            for (UserRoles dbRole : dbRoles.get()) {
                roles.add(dbRole.getRole());
            }
        }
        else
        {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "У пользователя нет ролей");
        }
        Set<SimpleGrantedAuthority>authorities = mapRolesToAuthorities(roles);
        dbUser.setAuthorities(authorities);
        return dbUser;
    }

    private Set<SimpleGrantedAuthority> mapRolesToAuthorities(Set<String> roles) {
        return roles.stream()
                .map(role -> new SimpleGrantedAuthority(role.startsWith("ROLE_") ? role : "ROLE_" + role))
                .collect(Collectors.toSet());
    }
}