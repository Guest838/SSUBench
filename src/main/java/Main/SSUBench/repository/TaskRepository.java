package Main.SSUBench.repository;

import Main.SSUBench.entity.Task;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import Main.SSUBench.entity.User;
import java.util.UUID;

public interface TaskRepository extends JpaRepository<Task,Long > {
    @Query("select t from Task t where t.creator_id=?1" )
    Page<Task> findByUser(User user, Pageable pageable);
}
