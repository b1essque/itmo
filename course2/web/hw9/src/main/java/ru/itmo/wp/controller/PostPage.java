package ru.itmo.wp.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import ru.itmo.wp.domain.Comment;
import ru.itmo.wp.domain.Post;
import ru.itmo.wp.domain.User;
import ru.itmo.wp.security.Guest;
import ru.itmo.wp.service.CommentService;
import ru.itmo.wp.service.PostService;

import javax.servlet.http.HttpSession;
import javax.validation.Valid;

@Controller
public class PostPage extends Page {
    private final PostService postService;
    private final CommentService commentService;

    public PostPage(PostService postService, CommentService commentService) {
        this.postService = postService;
        this.commentService = commentService;
    }

    @Guest
    @GetMapping("/post/{id}")
    public String postGet(@PathVariable("id") String id, Model model) {
        try {
            long postId = Long.parseLong(id);
            Post post = postService.findById(postId);
            if (post == null) {
                return "redirect:/";
            }
            model.addAttribute("post", post);
            model.addAttribute("comment", new Comment());
            return "PostPage";
        } catch (NumberFormatException e) {
            return "redirect:/";
        }
    }

    @PostMapping("/post/{id}")
    public String postPost(@PathVariable("id") Long id,
                           @Valid @ModelAttribute("comment") Comment comment,
                           BindingResult bindingResult,
                           HttpSession httpSession,
                           Model model) {
        User user = getUser(httpSession);
        if (user == null) {
            putMessage(httpSession, "You must be logged in to add comments");
            return "redirect:/enter";
        }

        Post post = postService.findById(id);
        if (post == null) {
            return "redirect:/";
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("post", post);
            return "PostPage";
        }

        commentService.save(comment, user, id);
        putMessage(httpSession, "You added new comment");
        return "redirect:/post/" + id;
    }
}