package ru.itmo.wp.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ru.itmo.wp.domain.Post;

import java.util.List;
import java.util.Optional;

public interface PostRepository extends JpaRepository<Post, Long> {
    @EntityGraph(attributePaths = {"user"})
    List<Post> findAllByOrderByCreationTimeDesc();

    @Query("SELECT p FROM Post p JOIN FETCH p.user WHERE p.id = ?1")
    Optional<Post> findByIdWithUser(Long id);
}