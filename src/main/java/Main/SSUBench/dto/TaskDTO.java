package Main.SSUBench.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;
import org.hibernate.validator.constraints.UUID;
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskDTO {
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    Long id;
    @NotBlank  String title;
    @NotNull private String description;
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    String status;
    @PositiveOrZero Double price;
    @JsonIgnore
    Long creator_id;

}