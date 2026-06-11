package ru.itmo.wp.form.validator;

import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;
import ru.itmo.wp.form.NoticeForm;

@Component
public class NoticeFormValidator implements Validator {
    public boolean supports(Class<?> clazz) {
        return NoticeForm.class.equals(clazz);
    }

    public void validate(Object target, Errors errors) {
        if (!errors.hasErrors()) {
            NoticeForm noticeForm = (NoticeForm) target;
            String content = noticeForm.getContent();
            if (content != null && content.trim().isEmpty()) {
                errors.rejectValue("content", "content.is-empty", "Content can't be empty");
            }
        }
    }
}