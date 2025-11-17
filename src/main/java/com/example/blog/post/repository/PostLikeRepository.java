package com.example.blog.post.repository;

import com.example.blog.post.model.Post;
import com.example.blog.post.model.PostLike;
import com.example.blog.user.model.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PostLikeRepository extends JpaRepository<PostLike, Long> {

    Optional<PostLike> findByPostAndUser(Post post, User user);

    long countByPost(Post post);

    @Query("select count(pl) from PostLike pl where pl.post.author = :author")
    long countByAuthor(@Param("author") User author);
}



