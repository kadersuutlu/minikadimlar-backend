package com.juniorscenter.minikadimlar.service.concretes;

import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.types.AuthorizationException;
import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.types.AuthenticationException;
import com.juniorscenter.minikadimlar.core.file.FileStorageService;
import com.juniorscenter.minikadimlar.entity.Baby;
import com.juniorscenter.minikadimlar.entity.User;
import com.juniorscenter.minikadimlar.repository.BabyRepository;
import com.juniorscenter.minikadimlar.repository.FirstMomentTrackingRepository;
import com.juniorscenter.minikadimlar.repository.UserRepository;
import com.juniorscenter.minikadimlar.service.abstracts.BabyService;
import com.juniorscenter.minikadimlar.service.dtos.requests.baby.AddBabyRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.baby.AddBabyResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.baby.GetBabyResponse;
import com.juniorscenter.minikadimlar.service.dtos.requests.baby.UpdateBabyRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.baby.UpdateBabyResponse;
import com.juniorscenter.minikadimlar.service.mappers.BabyMapper;
import com.juniorscenter.minikadimlar.service.rules.BabyBusinessRules;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.List;
import java.util.ArrayList;

@Service
public class BabyServiceImpl implements BabyService {

    private final BabyRepository repository;
    private final UserRepository userRepository;
    private final BabyMapper mapper;
    private final BabyBusinessRules businessRules;
    private final MessageSource messageSource;
    private final FileStorageService fileStorageService;
    private final FirstMomentTrackingRepository firstMomentTrackingRepository;

    public BabyServiceImpl(BabyRepository repository,
                           UserRepository userRepository,
                           BabyMapper mapper,
                           BabyBusinessRules businessRules,
                           MessageSource messageSource,
                           FileStorageService fileStorageService,
                           FirstMomentTrackingRepository firstMomentTrackingRepository) {
        this.repository = repository;
        this.userRepository = userRepository;
        this.mapper = mapper;
        this.businessRules = businessRules;
        this.messageSource = messageSource;
        this.fileStorageService = fileStorageService;
        this.firstMomentTrackingRepository = firstMomentTrackingRepository;
    }

    @Override
    public AddBabyResponse addBaby(AddBabyRequest request, MultipartFile photoFile) {
        User caller = getCurrentUser();
        Long userId = caller.getId();
        businessRules.checkIfUserExists(userId);

        Baby baby = mapper.babyFromAddRequest(request);
        baby.setUser(businessRules.checkIfUserExists(userId));

        if (photoFile != null && !photoFile.isEmpty()) {
            String stored = fileStorageService.save(photoFile, "babies");
            baby.setPhoto(stored);
        }

        Baby savedBaby = repository.save(baby);
        return mapper.addBabyResponseFromBaby(savedBaby);
    }

    @Override
    public GetBabyResponse getById(Long id) {
        Baby baby = businessRules.checkIfBabyExists(id);
        User currentUser = getCurrentUser();
        if (baby.getUser() == null || !currentUser.getId().equals(baby.getUser().getId())) {
            throw new AuthorizationException(msg("auth.forbidden"));
        }

        return mapper.getBabyResponseFromBaby(baby);
    }

    @Override
    public List<GetBabyResponse> getByUserId(Long userId) {
        businessRules.checkIfUserExists(userId);
        User caller = getCurrentUser();
        if (!caller.getId().equals(userId)) {
            throw new AuthorizationException(msg("auth.forbidden"));
        }

        var babies = repository.findAllByUserId(userId);
        return babies.stream()
                .map(mapper::getBabyResponseFromBaby)
                .toList();
    }


    @Override
    public UpdateBabyResponse updateBaby(Long id, UpdateBabyRequest request, MultipartFile photoFile) {
        Baby existing = businessRules.checkIfBabyExists(id);
        User caller = getCurrentUser();
        if (existing.getUser() == null || !caller.getId().equals(existing.getUser().getId())) {
            throw new AuthorizationException(msg("auth.forbidden"));
        }

        businessRules.ensureUpdatePayloadNotEmpty(request, photoFile);

        if (request != null) {
            mapper.updateBabyFromRequest(request, existing);
        }
        
        if (photoFile != null && !photoFile.isEmpty()) {
            if (existing.getPhoto() != null && !existing.getPhoto().isEmpty()) {
                fileStorageService.delete(existing.getPhoto());
            }
            String stored = fileStorageService.save(photoFile, "babies");
            existing.setPhoto(stored);
        }
        existing.setUser(existing.getUser());
        
        Baby saved = repository.save(existing);
        return mapper.updateBabyResponseFromBaby(saved);
    }

    @Override
    @Transactional
    public void deleteBaby(Long id) {
        Baby baby = businessRules.checkIfBabyExists(id);
        User caller = getCurrentUser();
        if (baby.getUser() == null || !caller.getId().equals(baby.getUser().getId())) {
            throw new AuthorizationException(msg("auth.forbidden"));
        }

        Long babyId = baby.getId();

        List<String> filesToDeleteAfterCommit = new ArrayList<>();

        if (baby.getPhoto() != null && !baby.getPhoto().isEmpty()) {
            filesToDeleteAfterCommit.add(baby.getPhoto());
        }

        var firstMoments = firstMomentTrackingRepository.findByBabyIdOrderByDateDesc(babyId);
        for (var fm : firstMoments) {
            if (fm.getPhoto() != null && !fm.getPhoto().isEmpty()) {
                filesToDeleteAfterCommit.add(fm.getPhoto());
            }
        }

        repository.delete(baby);

        if (filesToDeleteAfterCommit.isEmpty()) {
            return;
        }

        if (TransactionSynchronizationManager.isActualTransactionActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    for (String path : filesToDeleteAfterCommit) {
                        try {
                            fileStorageService.delete(path);
                        } catch (Exception ignored) {
                        }
                    }
                }
            });
        } else {
            for (String path : filesToDeleteAfterCommit) {
                try {
                    fileStorageService.delete(path);
                } catch (Exception ignored) {
                }
            }
        }
    }


    private String msg(String key) {
        return messageSource.getMessage(key, null, LocaleContextHolder.getLocale());
    }

    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new AuthenticationException(msg("auth.unauthorized"));
        }
        String email = auth.getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new AuthenticationException(msg("user.email.notfound")));
    }
}
