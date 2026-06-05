package com.pangpons.springsecurityproject.validators;

import com.pangpons.springsecurityproject.annotations.UniqueOnCreated;
import jakarta.persistence.EntityManager;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;

@RequiredArgsConstructor
public class UniqueOnCreatedValidator implements ConstraintValidator<UniqueOnCreated, Object> {
    private final EntityManager entityManager;

    private Class<?> entity;
    private String column;

    @Override
    public void initialize(@NonNull UniqueOnCreated constraintAnnotation) {
        this.entity = constraintAnnotation.entity();
        this.column = constraintAnnotation.column();
    }

    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }

        String qlString = String.format("SELECT COUNT(e) FROM %s e WHERE e.%s = :value", entity.getName(), column);
        Long count = entityManager.createQuery(qlString, Long.class)
                .setParameter("value", value)
                .getSingleResult();

        return count == 0;
    }
}
