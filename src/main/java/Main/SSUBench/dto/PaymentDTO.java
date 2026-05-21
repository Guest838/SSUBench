package Main.SSUBench.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter
@Setter
public class PaymentDTO {
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long id;
    @Positive
    private Long fromUserId;
    @Positive
    private Long toUserId;
    @Positive
    private Double amount;
    @Positive
    private Long taskId;

}
