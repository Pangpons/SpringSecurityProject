package com.pangpons.springsecurityproject.validators;

import com.pangpons.springsecurityproject.annotations.UniqueOnUpdated;
import jakarta.persistence.EntityManager;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.web.servlet.HandlerMapping;

import java.util.Map;
import java.util.UUID;

@RequiredArgsConstructor
public class UniqueOnUpdateValidator implements ConstraintValidator<UniqueOnUpdated, Object> {
    private final EntityManager entityManager;
    private final HttpServletRequest request;

    private Class<?> entity;
    private String column;
    private String id;

    @Override
    public void initialize(@NonNull UniqueOnUpdated constraintAnnotation) {
        this.entity = constraintAnnotation.entity();
        this.column = constraintAnnotation.column();
        this.id = constraintAnnotation.id();
    }

    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        try {
            if (value != null) {
                BeanWrapper wrapper = new BeanWrapperImpl(value);
                Object felidValue = wrapper.getPropertyValue(column);

                @SuppressWarnings("unchecked")
                Map<String, String> pathVariable = (Map<String, String>) request.getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE);
                String idStringValue = (pathVariable != null) ? pathVariable.get(id) : null;

                if (felidValue != null && idStringValue != null) {
                    UUID idValue = UUID.fromString(idStringValue);

                    String sqlString = String.format("SELECT COUNT(e) FROM %s e WHERE e.%s = :value AND e.%s != :id",
                            entity.getName(),
                            column,
                            id);

                    Long count = entityManager.createQuery(sqlString, Long.class)
                            .setParameter("value", felidValue)
                            .setParameter("id", idValue)
                            .getSingleResult();

                    boolean inValid = count == 0;

                    if (!inValid) {
                        context.disableDefaultConstraintViolation();
                        context.buildConstraintViolationWithTemplate(context.getDefaultConstraintMessageTemplate())
                                .addPropertyNode(column)
                                .addConstraintViolation();
                    }

                    return inValid;
                }
            }
            return true;
        } catch (Exception e) {
            System.err.println("เกิด Error ใน UniqueOnUpdateValidator: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}
