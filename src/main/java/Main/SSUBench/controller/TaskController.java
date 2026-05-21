package Main.SSUBench.controller;

import Main.SSUBench.dto.PageResponse;
import Main.SSUBench.dto.TaskDTO;
import Main.SSUBench.security.jwt.JwtContextDetails;
import Main.SSUBench.service.TaskService;
import Main.SSUBench.service.UserService;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Validated
@RestController
@RequestMapping("/api/v1/tasks")
@SecurityRequirement(name = "bearer-jwt")
public class TaskController {
    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping("/")
    @PreAuthorize("hasRole('EXECUTOR') or hasRole('CUSTOMER') or hasRole('ADMIN') ")
    public ResponseEntity<PageResponse<TaskDTO>> getTasks(@PageableDefault(size = 20, sort = "price", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<TaskDTO> result = taskService.findAll(pageable);
        if (result != null) {
            return ResponseEntity.ok(PageResponse.from(result));
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('EXECUTOR')or hasRole('ADMIN')")
    public ResponseEntity<TaskDTO> getTaskByID(@PathVariable Long id) {
        TaskDTO result = taskService.findById(id);
        if (result != null) {
            return ResponseEntity.ok(result);
        }
        else {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('ADMIN')")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Задача успешно создана"),
            @ApiResponse(responseCode = "409", description = "Нельзя создать задачу со стоимостью, превышающей ваш баланс"),
    })
    public ResponseEntity<TaskDTO> create(@Valid @RequestBody TaskDTO taskDTO,  @AuthenticationPrincipal JwtContextDetails user) {
            return ResponseEntity.ok(taskService.create(taskDTO, user));
    }
    @PreAuthorize("@taskAccessService.canUpdate(#id, authentication)")
    @PatchMapping("/{id}") ResponseEntity<TaskDTO> update(@PathVariable Long id, @Valid @RequestBody TaskDTO taskDTO) {
            return  ResponseEntity.ok(taskService.update(id, taskDTO));

    }

    @PreAuthorize("@taskAccessService.canUpdateStatusToDone(#id, authentication)")
    @PostMapping("/{id}/done") ResponseEntity<TaskDTO> updateStatusToDone(@PathVariable Long id) {
        return  ResponseEntity.ok(taskService.updateStatusToDone(id));

    }
    @PreAuthorize("@taskAccessService.canUpdate(#id, authentication)")
    @PostMapping("/{id}/completed") ResponseEntity<TaskDTO> updateStatusToCompleted(@PathVariable Long id,@AuthenticationPrincipal JwtContextDetails user) {
        return  ResponseEntity.ok(taskService.updateStatusToCompleted(id, user));

    }


    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}") ResponseEntity<String> delete(@PathVariable Long id) {
            taskService.deleteById(id);
            return ResponseEntity.noContent().build();
    }

}
