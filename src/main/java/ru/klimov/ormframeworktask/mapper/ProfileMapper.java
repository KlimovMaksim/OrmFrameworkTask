package ru.klimov.ormframeworktask.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import ru.klimov.ormframeworktask.dto.ProfileDto;
import ru.klimov.ormframeworktask.enitty.Profile;
import ru.klimov.ormframeworktask.enitty.User;
import ru.klimov.ormframeworktask.payload.ProfilePayload;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ProfileMapper {

    @Mapping(target = "userId", source = "user.id")
    ProfileDto toDto(Profile profile);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", source = "user")
    @Mapping(target = "bio", source = "payload.bio")
    @Mapping(target = "avatarUrl", source = "payload.avatarUrl")
    Profile toEntity(ProfilePayload payload, User user);
}
