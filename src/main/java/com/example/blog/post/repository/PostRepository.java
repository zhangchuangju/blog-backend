package com.example.blog.post.repository;

import com.example.blog.post.model.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface PostRepository extends JpaRepository<Post, Long> {

    Page<Post> findByStatusOrderByPublishedAtDesc(String status, Pageable pageable);

    Page<Post> findByAuthorIdOrderByCreatedAtDesc(Long authorId, Pageable pageable);

    Page<Post> findByAuthorIdAndStatusOrderByPublishedAtDesc(Long authorId, String status, Pageable pageable);

    Optional<Post> findByIdAndAuthorId(Long id, Long authorId);

    @Query("SELECT p FROM Post p WHERE p.status = 'PUBLISHED' AND " +
           "(p.title LIKE %:keyword% OR p.summary LIKE %:keyword% OR p.content LIKE %:keyword%)")
    Page<Post> searchPublishedPosts(@Param("keyword") String keyword, Pageable pageable);

    @Query("SELECT p FROM Post p WHERE p.status = 'PUBLISHED' ORDER BY p.publishedAt DESC")
    Page<Post> findLatestPublishedPosts(Pageable pageable);

    @Query("SELECT p FROM Post p WHERE p.status = 'PUBLISHED' ORDER BY p.publishedAt DESC")
    Page<Post> findPopularPublishedPosts(Pageable pageable);
}

