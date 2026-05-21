package Main.SSUBench.controller;

import Main.SSUBench.dto.PageResponse;
import Main.SSUBench.dto.PaymentDTO;
import Main.SSUBench.entity.User;
import Main.SSUBench.security.jwt.JwtContextDetails;
import Main.SSUBench.service.PaymentService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Validated
@RestController
@RequestMapping("/api/v1/payments")
@SecurityRequirement(name = "bearer-jwt")
public class PaymentController {
    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @GetMapping("/")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PageResponse<PaymentDTO>> getPayments(@PageableDefault(size = 20, sort = "amount", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<PaymentDTO> result = paymentService.findAll(pageable);
        if (result != null) {
            return ResponseEntity.ok(PageResponse.from(result));
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    @PreAuthorize("@paymentAccessService.canFind(#id, authentication)")
    @GetMapping("/{id}")
    public ResponseEntity<PaymentDTO> getTaskByID(@PathVariable Long id) {
        PaymentDTO result = paymentService.findById(id);
        if (result != null) {
            return ResponseEntity.ok(result);
        }
        else {
            return ResponseEntity.notFound().build();
        }
    }
    @PostMapping("/")
    @PreAuthorize("hasRole('CUSTOMER')or hasRole('ADMIN')")
    public ResponseEntity<PaymentDTO> create(@Valid @RequestBody PaymentDTO paymentDTO, @AuthenticationPrincipal JwtContextDetails user) {
        return ResponseEntity.ok(paymentService.create(paymentDTO, user));
    }
    @PutMapping("/{id}") ResponseEntity<PaymentDTO> update(@Valid @RequestBody PaymentDTO paymentDTO) {
       return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).build();

    }
    @DeleteMapping("/{id}") ResponseEntity<String> delete(@RequestParam @NotNull Long id) {
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).build();
    }

}

