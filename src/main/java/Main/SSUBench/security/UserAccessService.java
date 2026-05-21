package Main.SSUBench.security;

import Main.SSUBench.entity.User;
import Main.SSUBench.exception_handler.BusinessException;
import Main.SSUBench.repository.UserRepository;
import Main.SSUBench.security.jwt.JwtContextDetails;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component("userAccessService")

public class UserAccessService {
    private final UserRepository userRepository;

    UserAccessService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public boolean canFind(Long userId, Authentication auth) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Пользователь не найдена"));
        JwtContextDetails res = (JwtContextDetails) auth.getPrincipal();
        try {
            boolean isOwner = user.getId().equals(res.claims().get("id", Long.class));
            boolean isAdmin = auth.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

            return isOwner || isAdmin;
        }
        catch (Exception e) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED,  "У вас нет прав на это действие");
        }
    }
    public boolean canUpdate(Long userId, Authentication auth) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Пользователь не найдена"));
        JwtContextDetails res = (JwtContextDetails) auth.getPrincipal();
        try {
            boolean isOwner = user.getId().equals(res.claims().get("id", Long.class));
            boolean isAdmin = auth.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

            return isOwner || isAdmin;
        }
        catch (Exception e) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED,  "У вас нет прав на это действие");
        }
    }


}