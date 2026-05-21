package Main.SSUBench.controller;

import Main.SSUBench.dto.BidDTO;
import Main.SSUBench.dto.PageResponse;
import Main.SSUBench.dto.UserDTO;
import Main.SSUBench.security.jwt.JwtContextDetails;
import Main.SSUBench.service.UserService;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@Validated
@RequestMapping("/api/v1/users")
@SecurityRequirement(name = "bearer-jwt")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PageResponse<UserDTO>> getUsers(@PageableDefault(size = 20, sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<UserDTO> result = userService.findAll(pageable);
        if (result != null) {
            return ResponseEntity.ok(PageResponse.from(result));
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/{id}")

    @PreAuthorize("@userAccessService.canFind(#id, authentication)")
    public ResponseEntity<UserDTO> getUserByID(@PathVariable Long id) {
        UserDTO result = userService.findById(id);
        if (result != null) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    @GetMapping("/me")
    @PreAuthorize("hasRole('ADMIN') or hasRole('CUSTOMER') or hasRole('EXECUTOR')")
    public ResponseEntity<PageResponse<UserDTO>> getMe(@PageableDefault(size = 20, sort = "id", direction = Sort.Direction.DESC) Pageable pageable, @AuthenticationPrincipal JwtContextDetails user) {

        Page<UserDTO> result = userService.findByUserId(pageable, user);
        if (result != null) {
            return ResponseEntity.ok(PageResponse.from(result));
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping ("/block/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Пользователь успешно заблокирован"),
            @ApiResponse(responseCode = "404", description = "Пользователь не найден"),
    })
    public ResponseEntity<String> block(Long id) {
        return ResponseEntity.ok(userService.block(id));
    }

    @PostMapping ("/unblock/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Пользователь успешно разблокирован"),
            @ApiResponse(responseCode = "404", description = "Пользователь не найден"),
    })
    public ResponseEntity<String> unblock(Long id) {
        return ResponseEntity.ok(userService.unblock(id));
    }

    @PostMapping("/")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Пользователь успешно создан"),
            @ApiResponse(responseCode = "409", description = "Пользователь с таким именем уже существует"),
    })
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserDTO> create(@Valid @RequestBody UserDTO userDTO) {
        return ResponseEntity.ok(userService.create(userDTO));
    }

    @PatchMapping("/{id}")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Пользователь успешно изменен"),
            @ApiResponse(responseCode = "404", description = "Пользователь не найден"),
    })
    @PreAuthorize("@userAccessService.canUpdate(#id, authentication)")
    ResponseEntity<UserDTO> update(@PathVariable Long id, @Valid @RequestBody UserDTO userDTO) {
        return ResponseEntity.ok(userService.update(id, userDTO));

    }


    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Пользователь успешно удален"),
            @ApiResponse(responseCode = "404", description = "Пользователь не найден"),
    })
    ResponseEntity<String> delete(@PathVariable Long id) {
        userService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

}



