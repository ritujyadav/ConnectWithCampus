package com.campusconnect.web.repository;

import com.campusconnect.web.entity.Issue;
import com.campusconnect.web.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface IssueRepository extends JpaRepository<Issue, Long> {
    List<Issue> findByUserOrderByCreatedAtDesc(User user);
    List<Issue> findAllByOrderByCreatedAtDesc();
    List<Issue> findByStatusOrderByCreatedAtDesc(String status);
    List<Issue> findByCategoryOrderByCreatedAtDesc(String category);
    long countByStatus(String status);
}
