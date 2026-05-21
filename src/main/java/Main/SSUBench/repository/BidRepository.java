package Main.SSUBench.repository;

import Main.SSUBench.entity.Bid;
import Main.SSUBench.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BidRepository extends JpaRepository<Bid, Long> {
        @Query("select b from Bid b where b.task_id= ?1 and b.accepted=true" )
        Optional<Bid> findAcceptedBidByTaskId(Long id);
        @Query("select b from Bid b where b.task_id= ?1 and b.accepted=true" )
        Optional<Bid> findByTaskId(Long id);
        @Query("select b from Bid b where b.customer_id= ?1 or b.executor_id =?1" )
        Page<Bid> findByUserId(Long id, Pageable pageable);


}