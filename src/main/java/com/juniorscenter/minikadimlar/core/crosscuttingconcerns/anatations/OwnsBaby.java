package com.juniorscenter.minikadimlar.core.crosscuttingconcerns.anatations;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface OwnsBaby {
    String babyIdParam() default "babyId";
}
