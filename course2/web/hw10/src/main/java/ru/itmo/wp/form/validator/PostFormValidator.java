package ru.itmo.wp.form.validator;

import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;
import ru.itmo.wp.form.PostForm;

import java.util.regex.Pattern;

@Component
public class PostFormValidator implements Validator {
    private static final Pattern TAG_PATTERN = Pattern.compile("^[a-zA-Z]+$");

    @Override
    public boolean supports(Class<?> clazz) {
        return PostForm.class.equals(clazz);
    }

    @Override
    public void validate(Object target, Errors errors) {
        if (!errors.hasErrors()) {
            PostForm postForm = (PostForm) target;
            String tags = postForm.getTags();

            if (tags != null && !tags.trim().isEmpty()) {
                String[] tagArray = tags.trim().split("\\s+");
                for (String tag : tagArray) {
                    if (!TAG_PATTERN.matcher(tag).matches()) {
                        errors.rejectValue("tags", "tags.invalid", "Tags must contain only Latin letters");
                        break;
                    }
                }
            }
        }
    }
}