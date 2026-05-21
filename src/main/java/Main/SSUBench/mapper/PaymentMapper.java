package Main.SSUBench.mapper;


import Main.SSUBench.dto.PaymentDTO;
import Main.SSUBench.dto.TaskDTO;
import Main.SSUBench.entity.Payment;
import Main.SSUBench.entity.Task;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.springframework.data.domain.Page;

@Mapper(componentModel = "spring")
public interface PaymentMapper {
    PaymentDTO toDto(Payment entity);
    Payment toEntity(PaymentDTO dto);
    void updateEntity(PaymentDTO dto, @MappingTarget Payment entity);
    default Page<PaymentDTO> toDtoPage(Page<Payment> page) {
        return page.map(this::toDto);
    }

}
