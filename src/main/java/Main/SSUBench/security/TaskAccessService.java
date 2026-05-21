package Main.SSUBench.security;

import Main.SSUBench.entity.Bid;
import Main.SSUBench.entity.Task;
import Main.SSUBench.exception_handler.BusinessException;
import Main.SSUBench.repository.BidRepository;
import Main.SSUBench.repository.TaskRepository;
import Main.SSUBench.security.jwt.JwtContextDetails;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;


@Component("taskAccessService")

public class TaskAccessService {
    private final TaskRepository taskRepository;
    private final BidRepository bidRepository;

    TaskAccessService(TaskRepository taskRepository, BidRepository bidRepository) {
        this.taskRepository = taskRepository;
        this.bidRepository = bidRepository;
    }

    public boolean canDelete(Long taskId, Authentication auth) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Задача не найдена"));
        JwtContextDetails res = (JwtContextDetails) auth.getPrincipal();
        try {
            boolean isOwner = task.getCreator_id().equals(res.claims().get("id", Long.class));
            boolean isAdmin = auth.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

            return isOwner || isAdmin;
        } catch (Exception e) {
            System.out.println(e);
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "У вас нет прав на это действие");
        }
    }

    public boolean canUpdateStatusToDone(Long taskId, Authentication auth) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Задача не найдена"));
        JwtContextDetails res = (JwtContextDetails) auth.getPrincipal();
        Bid bid = bidRepository.findAcceptedBidByTaskId(taskId).orElse(null);
        if (bid == null) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "Нельзя изменять задачу, по который вы не являетесь исполнителем");
        }
        try {

            boolean isExecutor = bid.getExecutor_id().equals(res.claims().get("id", Long.class));
            boolean isAdmin = auth.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

            return (isExecutor || isAdmin) && bid.getAccepted();
        } catch (Exception e) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "У вас нет прав на это действие");
        }
    }

    public boolean canUpdate(Long taskId, Authentication auth) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Задача не найдена"));
        JwtContextDetails res = (JwtContextDetails) auth.getPrincipal();
        try {
            boolean isOwner = task.getCreator_id().equals(res.claims().get("id", Long.class));
            boolean isAdmin = auth.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

            return isOwner || isAdmin;
        } catch (Exception e) {
            System.out.println(e);
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "У вас нет прав на это действие");
        }
    }

}