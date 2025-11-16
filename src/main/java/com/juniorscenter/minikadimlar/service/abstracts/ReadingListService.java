package com.juniorscenter.minikadimlar.service.abstracts;

import com.juniorscenter.minikadimlar.entity.enums.ContentAudience;
import com.juniorscenter.minikadimlar.service.dtos.requests.content.CreateReadingListRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.content.DeleteReadingListRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.content.ReadingListListResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.content.ReadingListResponse;
import org.springframework.stereotype.Service;

@Service
public interface ReadingListService {

    ReadingListResponse addContentToReadingList(CreateReadingListRequest request);

    void removeFromReadingList(DeleteReadingListRequest request);

    ReadingListListResponse getReadingListByAudience(Long userId, ContentAudience audience);
}
