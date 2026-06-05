package com.pangpons.springsecurityproject.validators;

import com.pangpons.springsecurityproject.annotations.ChangePassword;
import com.pangpons.springsecurityproject.annotations.Confirm;
import com.pangpons.springsecurityproject.annotations.NewPassword;
import com.pangpons.springsecurityproject.annotations.Password;
import jakarta.persistence.EntityManager;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.servlet.HandlerMapping;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.UUID;

@Slf4j
@RequiredArgsConstructor
public class ChangePasswordValidator implements ConstraintValidator<ChangePassword, Object> {
    private final EntityManager entityManager;
    private final PasswordEncoder passwordEncoder;
    private final HttpServletRequest request;

    private Class<?> entity;
    private String column;
    private String id;

    @Override
    public void initialize(@NonNull ChangePassword constraintAnnotation) {
        this.entity = constraintAnnotation.entity();
        this.column = constraintAnnotation.column();
        this.id = constraintAnnotation.id();
    }

    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        try {
            if (value == null) {
                return true;
            }

            BeanWrapper wrapper = new BeanWrapperImpl(value);
            Object passwordValue = null;
            Object newPasswordValue = null;
            Object confirmPasswordValue = null;

            String passwordFieldName = "password";
            String confirmPasswordFieldName = "confirmPassword";

            @SuppressWarnings("unchecked")
            Map<String, String> pathVariable = (Map<String, String>) request.getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE);
            String idPathVariable = (pathVariable != null) ? pathVariable.get(id) : null;

            if (idPathVariable == null) {
                return false;
            }

            for (Field field : value.getClass().getDeclaredFields()) {
                if (field.isAnnotationPresent(Password.class)) {
                    passwordValue = wrapper.getPropertyValue(field.getName());
                    passwordFieldName = field.getName();
                }

                if (field.isAnnotationPresent(NewPassword.class)) {
                    newPasswordValue = wrapper.getPropertyValue(field.getName());
                }

                if (field.isAnnotationPresent(Confirm.class)) {
                    confirmPasswordValue = wrapper.getPropertyValue(field.getName());
                    confirmPasswordFieldName = field.getName();
                }
            }

            if (passwordValue == null && newPasswordValue == null && confirmPasswordValue == null) {
                return true;
            }

            if (passwordValue == null || newPasswordValue == null || confirmPasswordValue == null) {
                return false;
            }

            UUID entityId =UUID.fromString(idPathVariable);

            String sqlString = String.format("SELECT e.%s FROM %s e WHERE e.%s = :id",
                    column,
                    entity.getName(),
                    id);

            String hashedPassword = entityManager.createQuery(sqlString, String.class)
                    .setParameter("id", entityId)
                    .getResultStream()
                    .findFirst()
                    .orElse(null);

            boolean isPasswordMatch = hashedPassword != null && passwordEncoder.matches((CharSequence) passwordValue, hashedPassword);
            if (!isPasswordMatch) {
                context.disableDefaultConstraintViolation();
                context.buildConstraintViolationWithTemplate(context.getDefaultConstraintMessageTemplate())
                        .addPropertyNode(passwordFieldName)
                        .addConstraintViolation();
            }

            boolean isNewPasswordMatch = newPasswordValue.equals(confirmPasswordValue);
            if (!isNewPasswordMatch) {
                context.disableDefaultConstraintViolation();
                context.buildConstraintViolationWithTemplate("New password and confirmed password do not match")
                        .addPropertyNode(confirmPasswordFieldName)
                        .addConstraintViolation();
            }

            return isPasswordMatch && isNewPasswordMatch;

        } catch (NumberFormatException e) {
            log.error("ID from the URL is not a number: {}", e.getMessage());
            return false;
        } catch (Exception e) {
            log.error("An error occurred in ChangePasswordValidator: ", e);
            return false;
        }
    }
}
