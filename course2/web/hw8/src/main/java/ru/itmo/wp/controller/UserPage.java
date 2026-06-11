package ru.itmo.wp.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import ru.itmo.wp.service.UserService;

@Controller
public class UserPage extends Page {
    private final UserService userService;

    public UserPage(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/user/{id}")
    public String user(@PathVariable("id") String id, Model model) {
        try {
            Long userId = Long.parseLong(id);
            ru.itmo.wp.domain.User user = userService.findById(userId);
            if (user != null) {
                model.addAttribute("userProfile", user);
            } else {
                model.addAttribute("userNotFound", true);
            }
        } catch (NumberFormatException e) {
            model.addAttribute("userNotFound", true);
        }
        return "UserPage";
    }
}
