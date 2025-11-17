package com.example.blog.follow.repository;

import com.example.blog.follow.model.Follow;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FollowRepository extends JpaRepository<Follow, Long> {

    // 查找是否已关注
    Optional<Follow> findByFollowerIdAndFollowingTypeAndFollowingId(
            Long followerId, String followingType, Long followingId);

    // 获取用户关注的所有作者
    @Query("SELECT f.followingId FROM Follow f WHERE f.follower.id = :followerId AND f.followingType = 'USER'")
    Page<Long> findFollowedUserIds(@Param("followerId") Long followerId, Pageable pageable);

    // 获取用户关注的所有文章
    @Query("SELECT f.followingId FROM Follow f WHERE f.follower.id = :followerId AND f.followingType = 'POST'")
    Page<Long> findFollowedPostIds(@Param("followerId") Long followerId, Pageable pageable);

    // 统计关注数量
    long countByFollowerIdAndFollowingType(Long followerId, String followingType);
}



