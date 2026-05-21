package Main.SSUBench.exception_handler;


import lombok.Getter;
import lombok.Setter;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
@Getter
@Setter
public class ErrorResponse {
    private String uri;
    private String message;
    private LocalDateTime time;
    public ErrorResponse(String message, String uri) {
        this.message = message;
        this.time = LocalDateTime.now();
        this.uri = uri;
    }


}
