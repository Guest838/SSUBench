package Main.SSUBench.service;

import Main.SSUBench.dto.BidDTO;
import Main.SSUBench.entity.Bid;
import Main.SSUBench.mapper.BidMapper;
import Main.SSUBench.repository.BidRepository;
import Main.SSUBench.repository.TaskRepository;
import Main.SSUBench.security.jwt.JwtContextDetails;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import Main.SSUBench.exception_handler.BusinessException;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;

@Service
public class BidService {
    private final BidRepository bidRepository;
    private final BidMapper bidMapper;



    public BidService(BidRepository bidRepository, BidMapper bidMapper) {
        this.bidRepository = bidRepository;
        this.bidMapper = bidMapper;
    }

    public Page<BidDTO> findAll(@PageableDefault(size = 20, sort = "id", direction = Sort.Direction.DESC)Pageable pageable) {
        return bidMapper.toDtoPage(bidRepository.findAll(pageable));
    }
    public Page<BidDTO> findByUserId(@PageableDefault(size = 20, sort = "id", direction = Sort.Direction.DESC)Pageable pageable, JwtContextDetails user) {
        Long id = user.claims().get("id", Long.class);
        return bidMapper.toDtoPage(bidRepository.findByUserId(id,pageable));
    }

    public BidDTO create(BidDTO bidDTO){
        if (bidRepository.findAcceptedBidByTaskId(bidDTO.getTask_id()).isPresent())
        {
            throw new BusinessException(HttpStatus.CONFLICT, "Нельзя назначить исполнителя заявке, у которой уже есть исполнитель");
        }
        bidDTO.setCreatedAt(OffsetDateTime.now());
        Bid entity = bidMapper.toEntity(bidDTO);
        entity.setAccepted(false);
        return bidMapper.toDto(bidRepository.save(entity));

    }
    public BidDTO findById(Long id)
    {
        var result = bidRepository.findById(id);

        return result.map(bidMapper::toDto).orElseThrow(() ->  new BusinessException(HttpStatus.NOT_FOUND, "Bid не найден"));
    }
    public BidDTO findByTaskId(Long id)
    {
        var result = bidRepository.findByTaskId(id);

        return result.map(bidMapper::toDto).orElseThrow(() ->  new BusinessException(HttpStatus.NOT_FOUND, "Bid не найден"));
    }
    public BidDTO findAcceptedByTaskId(Long id)
    {
        var result = bidRepository.findAcceptedBidByTaskId(id);

        return result.map(bidMapper::toDto).orElseThrow(() ->  new BusinessException(HttpStatus.NOT_FOUND, "Accepted Bid не найден"));
    }

    public void deleteById(Long id){
        bidRepository.deleteById(id);
    }


    @Transactional
    public BidDTO updateAccept(Long id, Boolean accepted)
    {Bid entity = bidRepository.findById(id)
            .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Bid not found"));
        entity.setAccepted(accepted);
        bidRepository.save(entity);
        return bidMapper.toDto(entity);

    }


}

