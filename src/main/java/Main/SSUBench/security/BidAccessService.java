package Main.SSUBench.security;

import Main.SSUBench.entity.Bid;
import Main.SSUBench.exception_handler.BusinessException;
import Main.SSUBench.repository.BidRepository;
import Main.SSUBench.security.jwt.JwtContextDetails;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component("bidAccessService")
public class BidAccessService {
    private final BidRepository bidRepository;

    BidAccessService(BidRepository bidRepository) {
        this.bidRepository = bidRepository;
    }

    public boolean canFind(Long bidId, Authentication auth) {
        Bid bid = bidRepository.findById(bidId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Задача не найдена"));

        JwtContextDetails res = (JwtContextDetails) auth.getPrincipal();
        try {
            boolean isOwner = bid.getCustomer_id().equals(res.claims().get("id", Long.class));
            boolean isExecutor = bid.getExecutor_id().equals(res.claims().get("id", Long.class));
            boolean isAdmin = auth.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

            return isOwner || isAdmin || isExecutor;
        } catch (Exception e) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "У вас нет прав на это действие");
        }
    }


    public boolean canUpdateAccepted(Long bidId, Authentication auth) {
        Bid bid = bidRepository.findById(bidId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Задача не найдена"));
        JwtContextDetails res = (JwtContextDetails) auth.getPrincipal();
        try {
            boolean isOwner = bid.getCustomer_id().equals(res.claims().get("id", Long.class));
            boolean isAdmin = auth.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

            return isOwner || isAdmin;
        } catch (Exception e) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "У вас нет прав на это действие");
        }
    }

}