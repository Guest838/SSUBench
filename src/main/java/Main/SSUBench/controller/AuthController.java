package Main.SSUBench.controller;

import Main.SSUBench.dto.LoginRequestDTO;
import Main.SSUBench.dto.RegistrationRequestDTO;
import Main.SSUBench.dto.UserDTO;
import Main.SSUBench.exception_handler.BusinessException;
import Main.SSUBench.service.AuthService;
import jakarta.servlet.Registration;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
public class AuthController {

    private  final AuthService authService;

    public AuthController(AuthService authService) {

        this.authService = authService;
    }
    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody LoginRequestDTO loginRequest) {
        String result = authService.login(loginRequest);
        return new ResponseEntity<>(result, HttpStatus.OK);
    }
    @PostMapping("/register")
    public ResponseEntity<UserDTO> register(@RequestBody RegistrationRequestDTO registerRequest)
    {return ResponseEntity.status(HttpStatus.CREATED)
            .body(authService.register(registerRequest));
    }

}