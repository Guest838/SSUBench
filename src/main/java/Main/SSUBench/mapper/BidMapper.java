package Main.SSUBench.mapper;

import Main.SSUBench.dto.BidDTO;
import Main.SSUBench.entity.Bid;
import Main.SSUBench.entity.Task;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.springframework.data.domain.Page;

@Mapper(componentModel = "spring", uses = {UserMapper.class, TaskMapper.class})
public interface BidMapper {
    BidDTO toDto(Bid entity);
     Bid toEntity(BidDTO dto);
    void updateEntity(BidDTO dto, @MappingTarget Bid entity);
    default Page<BidDTO> toDtoPage(Page<Bid> page) {
        return page.map(this::toDto);
    }


}