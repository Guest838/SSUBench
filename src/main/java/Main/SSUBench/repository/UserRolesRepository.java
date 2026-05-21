package Main.SSUBench.repository;

import Main.SSUBench.entity.Payment;
import Main.SSUBench.entity.User;
import Main.SSUBench.entity.UserRoles;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRolesRepository extends JpaRepository<UserRoles, Long> {
    @Query("select u from UserRoles u where u.user_id= ?1" )
    Optional<List<UserRoles>> findByUserId(Long user_id);
}