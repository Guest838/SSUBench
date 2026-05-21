package Main.SSUBench.security;


import Main.SSUBench.entity.Payment;
import Main.SSUBench.exception_handler.BusinessException;
import Main.SSUBench.repository.PaymentRepository;
import Main.SSUBench.security.jwt.JwtContextDetails;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component("paymentAccessService")
public class PaymentAccessService {
    private final PaymentRepository paymentRepository;

    PaymentAccessService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    public boolean canFind(Long paymentId, Authentication auth) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Оплата не найдена"));
        if (auth == null )
        {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "Нельзя выполнить это действие не авторизовавшись");
        }
        JwtContextDetails res = (JwtContextDetails) auth.getPrincipal();
        try {
            boolean isOwner = payment.getFromUserId().equals(res.claims().get("id", Long.class));
            boolean isExecutor = payment.getToUserId().equals(res.claims().get("id", Long.class));
            boolean isAdmin = auth.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

            return isOwner || isAdmin || isExecutor;
        } catch (Exception e) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "У вас нет прав на это действие");
        }
    }

}