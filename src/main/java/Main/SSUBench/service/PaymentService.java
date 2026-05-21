package Main.SSUBench.service;

import Main.SSUBench.dto.BidDTO;
import Main.SSUBench.dto.PaymentDTO;
import Main.SSUBench.dto.TaskDTO;
import Main.SSUBench.dto.UserDTO;
import Main.SSUBench.entity.Payment;
import Main.SSUBench.exception_handler.BusinessException;
import Main.SSUBench.mapper.PaymentMapper;
import Main.SSUBench.repository.PaymentRepository;
import Main.SSUBench.security.jwt.JwtContextDetails;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.Objects;

@Service
public class PaymentService {
    private final PaymentRepository paymentRepository;
    private final PaymentMapper paymentMapper;
    private final BidService bidService;
    private final UserService userService;
    public PaymentService(PaymentRepository paymentRepository, PaymentMapper paymentMapper, BidService bidService, UserService userService) {
        this.paymentMapper= paymentMapper;
        this.paymentRepository = paymentRepository;
        this.bidService = bidService;
        this.userService = userService;
    }

    public Page<PaymentDTO> findAll( @PageableDefault(size = 20, sort = "price", direction = Sort.Direction.DESC)Pageable pageable) {
        return paymentMapper.toDtoPage(paymentRepository.findAll(pageable));
    }
    @Transactional
    public PaymentDTO create(PaymentDTO paymentDTO,  @AuthenticationPrincipal JwtContextDetails user){
        Long id = user.claims().get("id", Long.class);
        if (!Objects.equals(id, paymentDTO.getFromUserId()))
        {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "Нельзя произвести оплату за другого пользователя");
        }
        Long taskId = paymentDTO.getTaskId();
        BidDTO bidDTO =bidService.findByTaskId(taskId);
        if (!Objects.equals(bidDTO.getCustomer_id(), id))
        {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "Нельзя произвести оплату за чужую задачу");

        }
        if (!Objects.equals(bidDTO.getExecutor_id(), paymentDTO.getToUserId()))
        {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "Нельзя произвести оплату не выполнявшему задачу пользователю");

        }
        UserDTO creator = userService.findById(id);
        creator.setReservedBalance(creator.getReservedBalance()-paymentDTO.getAmount());
        if (creator.getBalance()<0)
        {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Нельзя оплатить большую сумму, чем есть на балансе");
        }
        userService.update(creator.getId(), creator);
        UserDTO executor = userService.findById(bidDTO.getExecutor_id());
        executor.setBalance(executor.getBalance()+paymentDTO.getAmount());
        userService.update(executor.getId(), executor);
        Payment entity = paymentMapper.toEntity(paymentDTO);
        entity.setCreatedAt(OffsetDateTime.now());
        return paymentMapper.toDto(paymentRepository.save(entity));

    }
    public PaymentDTO findById(Long id)
    {
        var result = paymentRepository.findById(id);

        return result.map(paymentMapper::toDto).orElse(null);
    }

    public void deleteById(Long id){
        paymentRepository.deleteById(id);
    }
    public PaymentDTO update(PaymentDTO paymentDTO){

        Payment entity = paymentRepository.findById(paymentDTO.getId())
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Task not found"));
        paymentMapper.updateEntity(paymentDTO, entity);

        paymentRepository.save(entity);

        return paymentMapper.toDto(entity);
    }


}
