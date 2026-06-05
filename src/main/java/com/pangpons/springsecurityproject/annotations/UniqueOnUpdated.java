package com.pangpons.springsecurityproject.annotations;

import com.pangpons.springsecurityproject.validators.UniqueOnUpdateValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = UniqueOnUpdateValidator.class)
public @interface UniqueOnUpdated {
    String message() default "";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    Class<?> entity();

    String column();

    String id() default "id";
}
