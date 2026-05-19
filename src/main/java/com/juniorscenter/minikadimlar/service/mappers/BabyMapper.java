package com.juniorscenter.minikadimlar.service.mappers;

import com.juniorscenter.minikadimlar.entity.Baby;
import com.juniorscenter.minikadimlar.service.dtos.requests.baby.AddBabyRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.baby.AddBabyResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.baby.GetBabyResponse;
import com.juniorscenter.minikadimlar.service.dtos.requests.baby.UpdateBabyRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.baby.UpdateBabyResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring", uses = FileUrlMapper.class)
public interface BabyMapper {

    //BabyMapper INSTANCE = Mappers.getMapper(BabyMapper.class);

    Baby babyFromAddRequest(AddBabyRequest request);

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "photo", source = "photo", qualifiedByName = "toPublicFileUrl")
    AddBabyResponse addBabyResponseFromBaby(Baby baby);

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "photo", source = "photo", qualifiedByName = "toPublicFileUrl")
    GetBabyResponse getBabyResponseFromBaby(Baby baby);

    void updateBabyFromRequest(UpdateBabyRequest request, @MappingTarget Baby baby);

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "photo", source = "photo", qualifiedByName = "toPublicFileUrl")
    UpdateBabyResponse updateBabyResponseFromBaby(Baby baby);
}
