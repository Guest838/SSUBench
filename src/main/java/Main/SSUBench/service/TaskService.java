package Main.SSUBench.service;

import Main.SSUBench.dto.BidDTO;
import Main.SSUBench.dto.PaymentDTO;
import Main.SSUBench.dto.TaskDTO;
import Main.SSUBench.dto.UserDTO;
import Main.SSUBench.entity.Bid;
import Main.SSUBench.entity.Task;
import Main.SSUBench.entity.User;
import Main.SSUBench.exception_handler.BusinessException;
import Main.SSUBench.mapper.TaskMapper;
import Main.SSUBench.repository.TaskRepository;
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

import java.util.Objects;

@Service
public class TaskService {
    private final TaskRepository taskRepository;
    private final TaskMapper taskMapper;
    private final UserService userService;
    private final PaymentService paymentService;
    private final BidService bidService;
    public TaskService(TaskRepository taskRepository, TaskMapper taskMapper, UserService userService, PaymentService paymentService, BidService bidService) {
        this.taskRepository = taskRepository;
        this.taskMapper = taskMapper;
        this.userService = userService;
        this.paymentService = paymentService;
        this.bidService = bidService;
    }
    public Page<TaskDTO> findAll( @PageableDefault(size = 20, sort = "price", direction = Sort.Direction.DESC)Pageable pageable) {
        return taskMapper.toDtoPage(taskRepository.findAll(pageable));
    }

    public Page<TaskDTO> findAllByUser(User user, Pageable pageable){
        return taskMapper.toDtoPage(taskRepository.findByUser(user, pageable));
    }
    @Transactional
    public TaskDTO create(TaskDTO taskDTO,  @AuthenticationPrincipal JwtContextDetails user){
        Long id = user.claims().get("id", Long.class);
        if (id == null)
        {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "Не удалось извлечь id пользователя из jwt");
        }
        UserDTO userDTO = userService.findById(id);
        if (userDTO.getBalance()<taskDTO.getPrice())
        {
            throw new BusinessException(HttpStatus.CONFLICT, "Нельзя создать задачу со стоимостью больше значения вашего баланса");

        }
        if (taskDTO.getPrice()<0)
        {
            throw new BusinessException(HttpStatus.CONFLICT, "Нельзя создать задачу с отрицательной стоимостью");
        }
        taskDTO.setCreator_id(id);
        userDTO.setBalance(userDTO.getBalance()-taskDTO.getPrice());
        userDTO.setReservedBalance(userDTO.getReservedBalance()+taskDTO.getPrice());
        userService.update(id,userDTO);
        Task task = taskMapper.toEntity(taskDTO);
        task.setStatus("open");

        return taskMapper.toDto(taskRepository.save(task));

    }
    public TaskDTO findById(Long id)
    {
        var result = taskRepository.findById(id);

        return result.map(taskMapper::toDto).orElse(null);
    }
    public void deleteById(Long id){
        Task entity = taskRepository.findById(id)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Задача не найдена"));

        if (Objects.equals(entity.getStatus(), "completed") || Objects.equals(entity.getStatus(), "done"))
        {
            throw new BusinessException(HttpStatus.CONFLICT, "Нельзя удалить выполненную задачу");
        }
        taskRepository.deleteById(id);
    }
    public TaskDTO updateStatusToProgress(Long id){
        Task entity = taskRepository.findById(id)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Bid not found"));
        entity.setStatus("in progress");
        taskRepository.save(entity);

        return taskMapper.toDto(entity);
    }
    public TaskDTO updateStatusToDone(Long id){
        Task entity = taskRepository.findById(id)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Bid not found"));
        entity.setStatus("done");
        taskRepository.save(entity);

        return taskMapper.toDto(entity);
    }
    @Transactional
    public TaskDTO updateStatusToCompleted(Long id,  @AuthenticationPrincipal JwtContextDetails user){
        Task entity = taskRepository.findById(id)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Задача не найдена"));
        if (entity.getStatus().equals("completed"))
        {
            throw new BusinessException(HttpStatus.CONFLICT, "Нельзя завершить уже завершенную задачу");
        }
        entity.setStatus("completed");
        taskRepository.save(entity);
        BidDTO bid = bidService.findAcceptedByTaskId(entity.getId());
        PaymentDTO payment = new PaymentDTO(null, entity.getCreator_id(),bid.getExecutor_id(),entity.getPrice(),entity.getId());
        paymentService.create(payment, user);

        return taskMapper.toDto(entity);
    }


    public TaskDTO update(Long id, TaskDTO task){
        task.setId(id);

        Task entity = taskRepository.findById(task.getId())
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Задача не найдена"));
        Long creator_id = entity.getCreator_id();
        if (!Objects.equals(task.getPrice(), entity.getPrice()) && task.getPrice()>0)
        {
            UserDTO userDTO = userService.findById(creator_id);
            userDTO.setReservedBalance(userDTO.getReservedBalance()+task.getPrice()-entity.getPrice());
            userDTO.setBalance(userDTO.getBalance()-task.getPrice()+entity.getPrice());
            userService.update(creator_id,userDTO);
        }
        task.setCreator_id(creator_id);
        String status = entity.getStatus();
        taskMapper.updateEntity(task, entity);
        entity.setStatus(status);
        taskRepository.save(entity);

        return taskMapper.toDto(entity);
    }


}
