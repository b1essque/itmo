package ru.itmo.wp.service;

import org.springframework.stereotype.Service;
import ru.itmo.wp.domain.Post;
import ru.itmo.wp.domain.User;
import ru.itmo.wp.repository.PostRepository;

import java.util.List;

@Service
public class PostService {
    private final PostRepository postRepository;

    public PostService(PostRepository postRepository) {
        this.postRepository = postRepository;
    }

    public List<Post> findAll() {
        return postRepository.findAllByOrderByCreationTimeDesc();
    }

    public Post findById(Long id) {
        return postRepository.findByIdWithUser(id).orElse(null);
    }

    public Post create(User user, String title, String text) {
        Post post = new Post();
        post.setUser(user);
        post.setTitle(title);
        post.setText(text);
        return postRepository.save(post);
    }
}