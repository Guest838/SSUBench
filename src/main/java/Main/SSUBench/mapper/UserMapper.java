package Main.SSUBench.mapper;

import Main.SSUBench.dto.UserDTO;
import Main.SSUBench.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.springframework.data.domain.Page;

import java.util.UUID;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserDTO toDto(User entity);
    @Mapping(target = "isBlocked", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "password", ignore = false)
    User toEntity(UserDTO dto);

    void updateEntity(UserDTO dto, @MappingTarget User entity);
    default Page<UserDTO> toDtoPage(Page<User> page) {
        return page.map(this::toDto);
    }


}