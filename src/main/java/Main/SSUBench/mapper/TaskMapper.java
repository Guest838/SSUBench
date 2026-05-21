package Main.SSUBench.mapper;

import Main.SSUBench.dto.TaskDTO;
import Main.SSUBench.entity.Task;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.springframework.data.domain.Page;

import java.util.UUID;

@Mapper(componentModel = "spring")
public interface TaskMapper {
        TaskDTO toDto(Task entity);
        Task toEntity(TaskDTO dto);
        void updateEntity(TaskDTO dto, @MappingTarget Task entity);
        default Page<TaskDTO> toDtoPage(Page<Task> page) {
                return page.map(this::toDto);
        }


}
