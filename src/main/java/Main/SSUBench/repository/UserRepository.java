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
public interface UserRepository extends JpaRepository<User, Long> {
    @Query("select u from User u where u.username= ?1" )
    Optional<User> findByUsername(String username);
    @Query("select u from User u where u.id= ?1" )
    Page<User> findByUserId(Long id, Pageable pageable);
}
