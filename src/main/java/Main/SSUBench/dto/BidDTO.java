package Main.SSUBench.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;

@AllArgsConstructor
@Getter
@Setter
public class BidDTO  {
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long id;
    @Min(1)
    private Long task_id;
    @Min(1)
    private Long customer_id;
    @Min(1)
    private Long executor_id;
    @JsonIgnore
    private OffsetDateTime createdAt;
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Boolean accepted;



}
