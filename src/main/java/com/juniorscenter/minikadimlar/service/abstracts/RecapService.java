package com.juniorscenter.minikadimlar.service.abstracts;

import org.springframework.stereotype.Service;
import com.juniorscenter.minikadimlar.service.dtos.responses.quarterlyRecap.QuarterlyRecapResponse;
import com.juniorscenter.minikadimlar.service.dtos.requests.quarterlyRecap.QuarterlyRecapRequest;

@Service
public interface RecapService {
    QuarterlyRecapResponse getQuarterlyRecap(QuarterlyRecapRequest request);
}
