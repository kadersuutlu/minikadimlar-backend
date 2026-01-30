package com.juniorscenter.minikadimlar.service.mappers;

import com.juniorscenter.minikadimlar.entity.User;
import com.juniorscenter.minikadimlar.service.dtos.requests.user.UpdateUserProfileRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.user.UserProfileResponse;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserProfileResponse toProfileResponse(User user);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateUserFromRequest(UpdateUserProfileRequest request, @MappingTarget User user);
}
