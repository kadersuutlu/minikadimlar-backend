package com.juniorscenter.minikadimlar.core.crosscuttingconcerns.aspects;

import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.anatations.OwnsBaby;
import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.types.AuthorizationException;
import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.types.NotFoundException;
import com.juniorscenter.minikadimlar.entity.Baby;
import com.juniorscenter.minikadimlar.entity.User;
import com.juniorscenter.minikadimlar.repository.BabyRepository;
import com.juniorscenter.minikadimlar.repository.UserRepository;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

@Aspect
@Component
public class OwnsBabyAspect {

    private final BabyRepository babyRepository;
    private final UserRepository userRepository;
    private final MessageSource messageSource;

    public OwnsBabyAspect(BabyRepository babyRepository,
                          UserRepository userRepository,
                          MessageSource messageSource) {
        this.babyRepository = babyRepository;
        this.userRepository = userRepository;
        this.messageSource = messageSource;
    }

    @Around("@annotation(com.juniorscenter.minikadimlar.core.crosscuttingconcerns.anatations.OwnsBaby)")
    public Object checkOwnership(ProceedingJoinPoint joinPoint) throws Throwable {

        Long babyId = resolveBabyId(joinPoint);

        Baby baby = babyRepository.findById(babyId)
                .orElseThrow(() -> new NotFoundException(msg("baby.notfound")));

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new AuthorizationException(msg("auth.unauthorized"));
        }

        String email = auth.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new AuthorizationException(msg("user.notfound")));

        if (!baby.getUser().getId().equals(user.getId())) {
            throw new AuthorizationException(msg("baby.notaccess"));
        }

        return joinPoint.proceed();
    }

    private Long resolveBabyId(ProceedingJoinPoint joinPoint) {

        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        OwnsBaby annotation = method.getAnnotation(OwnsBaby.class);

        String paramName = annotation.babyIdParam();
        Object[] args = joinPoint.getArgs();
        String[] paramNames = signature.getParameterNames();

        for (int i = 0; i < paramNames.length; i++) {

            if (!paramNames[i].equals(paramName)) continue;

            Object arg = args[i];
            if (arg == null) break;

            // Long babyId
            if (arg instanceof Long) {
                return (Long) arg;
            }

            // record → babyId()
            try {
                Method m = arg.getClass().getMethod("babyId");
                Object value = m.invoke(arg);
                if (value instanceof Long) {
                    return (Long) value;
                }
            } catch (NoSuchMethodException ignored) {
            } catch (IllegalAccessException | InvocationTargetException e) {
                throw new RuntimeException(e);
            }

            // classic dto → getBabyId()
            try {
                Method m = arg.getClass().getMethod("getBabyId");
                Object value = m.invoke(arg);
                if (value instanceof Long) {
                    return (Long) value;
                }
            } catch (NoSuchMethodException ignored) {
            } catch (IllegalAccessException | InvocationTargetException e) {
                throw new RuntimeException(e);
            }
        }

        throw new IllegalArgumentException("babyId could not be resolved using @OwnsBaby");
    }



    private String msg(String key) {
        return messageSource.getMessage(key, null, LocaleContextHolder.getLocale());
    }
}
