package Main.SSUBench;

import Main.SSUBench.entity.User;
import Main.SSUBench.entity.UserRoles;
import Main.SSUBench.mapper.TaskMapper;
import Main.SSUBench.repository.TaskRepository;
import Main.SSUBench.repository.UserRepository;
import Main.SSUBench.repository.UserRolesRepository;
import Main.SSUBench.security.jwt.JwtContextDetails;
import Main.SSUBench.service.TaskService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.mock;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.springframework.http.MediaType;

import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.*;


import java.time.OffsetDateTime;
import java.util.*;

@SpringBootTest
@AutoConfigureMockMvc
public class ControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @MockitoBean
    private UserRolesRepository userRolesRepository;

    @Test
    @WithMockUser(username = "ivan", roles = {"ADMIN"})
    void accessBidsGet() throws Exception {

        mockMvc.perform(get("/api/v1/bids/")
        ).andExpect(status().isOk());
    }

    @Test
    void shouldCreateTokenAfterLogin() throws Exception {
        MockHttpSession session = new MockHttpSession();
        User fakeUser = new User();
        fakeUser.setId(1L);
        fakeUser.setUsername("ivan");
        fakeUser.setPassword(passwordEncoder.encode("123"));
        fakeUser.setBalance(1000.0);
        fakeUser.setCreatedAt(OffsetDateTime.now());
        fakeUser.setIsBlocked(false);
        when(userRepository.findByUsername("ivan")).thenReturn(Optional.of(fakeUser));
        UserRoles fakeUserRoles = new UserRoles();
        fakeUserRoles.setId(1L);
        fakeUserRoles.setUser_id(1L);
        fakeUserRoles.setRole("CUSTOMER");
        List<UserRoles> fakeUserRolesList = new ArrayList<>();
        fakeUserRolesList.add(fakeUserRoles);
        when(userRolesRepository.findByUserId(1L)).thenReturn(Optional.of(fakeUserRolesList));
        String token = mockMvc.perform(post("/api/v1/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"ivan\",\"password\":\"123\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertNotNull(token, "Токен не создан");
    }

    @Test
    void shouldReturnUnauthorized() throws Exception {
        mockMvc.perform(get("/api/v1/payments/")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "ivan", roles = {"CUSTOMER"})
    void customerNotPass() throws Exception {
        mockMvc.perform(get("/api/v1/bids/")).andExpect(status().isForbidden());
    }
    @Test
    @WithMockUser(username = "ivan", roles = {"ADMIN"})
    void adminPass() throws Exception {
        mockMvc.perform(get("/api/v1/bids/")).andExpect(status().isOk());
    }


}





