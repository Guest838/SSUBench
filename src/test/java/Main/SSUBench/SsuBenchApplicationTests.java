package Main.SSUBench;

import Main.SSUBench.controller.TaskController;
import Main.SSUBench.dto.TaskDTO;
import Main.SSUBench.entity.User;
import Main.SSUBench.exception_handler.BusinessException;
import Main.SSUBench.repository.TaskRepository;
import Main.SSUBench.repository.UserRepository;
import Main.SSUBench.repository.UserRolesRepository;
import Main.SSUBench.security.jwt.JwtContextDetails;
import Main.SSUBench.service.BidService;
import Main.SSUBench.service.TaskService;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.security.Timestamp;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;


@SpringBootTest
@AutoConfigureMockMvc
class SsuBenchApplicationTests {
	@Autowired
	private MockMvc mockMvc;
	@MockitoBean
	private TaskRepository taskRepository;
	@InjectMocks
	private TaskService taskService;

	@Autowired
	BidService bidService;


	@MockitoBean
	private UserRepository userRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;



	@Test
	void shouldCreateTaskWithRoleCustomer() throws Exception {
		Claims mockClaims = mock(Claims.class);
		when(mockClaims.get("id", Long.class)).thenReturn(42L);
		when(mockClaims.get("role", String.class)).thenReturn("USER");
		when(mockClaims.getSubject()).thenReturn("ivan");
		JwtContextDetails mockUser = new JwtContextDetails(
				"mock-jwt-token",
				mockClaims
		);

		UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
				mockUser,
				null,
				List.of(new SimpleGrantedAuthority("ROLE_CUSTOMER"))
		);
		SecurityContextHolder.getContext().setAuthentication(auth);
		User user = new User();
		user.setId(42L);
		user.setBalance(1000.0);
		user.setReservedBalance(0.0);
		user.setUsername("ivan");
		user.setCreatedAt(OffsetDateTime.now());
		user.setEmail("1@1ya.ru");
		user.setIsBlocked(false);
		user.setPassword(passwordEncoder.encode("123"));
		when(userRepository.findById(42L)).thenReturn(Optional.of(user));
		mockMvc.perform(post("/api/v1/tasks/")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"title\": \"string\",\"description\": \"string\", \"price\": 100}")).andExpect(status().isOk());

	}

	@Test
	@WithMockUser(username = "ivan", roles = {"ADMIN"})
	void shouldReturnNotFoundException() throws Exception {
		mockMvc.perform(get("/api/v1/bids/999"))
				.andExpect(jsonPath("$.message").value("Задача не найдена"))
				.andExpect(status().isNotFound());
	}


	}


