package com.juniorscenter.minikadimlar.service.abstracts;

import com.juniorscenter.minikadimlar.service.dtos.requests.baby.AddBabyRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.baby.AddBabyResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.baby.GetBabyResponse;
import com.juniorscenter.minikadimlar.service.dtos.requests.baby.UpdateBabyRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.baby.UpdateBabyResponse;

import java.util.List;

public interface BabyService {
    AddBabyResponse addBaby(AddBabyRequest request);

    GetBabyResponse getById(Long id);
    List<GetBabyResponse> getByUserId(Long userId);

    UpdateBabyResponse updateBaby(Long id, UpdateBabyRequest request);

}
