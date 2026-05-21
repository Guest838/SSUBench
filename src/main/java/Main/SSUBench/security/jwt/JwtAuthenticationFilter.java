package Main.SSUBench.security.jwt;

import Main.SSUBench.dto.UserDTO;
import Main.SSUBench.entity.UserRoles;
import Main.SSUBench.exception_handler.BusinessException;
import Main.SSUBench.repository.UserRolesRepository;
import Main.SSUBench.service.UserService;
import io.jsonwebtoken.Claims;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.FilterChain;
import java.io.IOException;
import java.util.List;
import java.util.Optional;


@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {



    private final JwtTokenProvider jwtTokenProvider;
    private final UserRolesRepository userRolesRepository;

    public JwtAuthenticationFilter(JwtTokenProvider jwtTokenProvider, UserRolesRepository userRolesRepository) {
        this.jwtTokenProvider = jwtTokenProvider;
        this.userRolesRepository = userRolesRepository;
    }


    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        var authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return ;
        }
        var jwt = authHeader.substring(7);

        Long id;
        try {
            id = jwtTokenProvider.getClaimsFromToken(jwt).get("id", Long.class);
        } catch (Exception e) {
            filterChain.doFilter(request, response);
            System.out.println(e.getMessage());
            System.out.println(e.getCause());

            throw new BusinessException(HttpStatus.UNAUTHORIZED, "Не валидный токен");
        }
        Optional<List<UserRoles>> roles = userRolesRepository.findByUserId(id);
        if (roles.isPresent()) {

            List<SimpleGrantedAuthority> authorities = roles.get().stream()
                    .map(role -> new SimpleGrantedAuthority(role.getRole().startsWith("ROLE_") ? role.getRole() : "ROLE_" + role.getRole()))
                    .toList();
            UsernamePasswordAuthenticationToken token = new UsernamePasswordAuthenticationToken(
                    new JwtContextDetails(jwt, jwtTokenProvider.getClaimsFromToken(jwt)),
                    null,
                    authorities
            );
            SecurityContextHolder.getContext().setAuthentication(token);
        }



            filterChain.doFilter(request, response);
        }


    }
