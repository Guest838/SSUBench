package Main.SSUBench.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@AllArgsConstructor
@Getter
@Setter
public class UserDTO {
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long id;
    @NotBlank
    private String username;
    @NotBlank
    private String password;
    Set<String> roles;
    @Email
    private String email;
    @PositiveOrZero
    private Double balance;
    @PositiveOrZero
    private Double reservedBalance;





}