package com.smartlearninganalytics.repository;

import com.smartlearninganalytics.entity.Goal;
import com.smartlearninganalytics.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GoalRepository extends JpaRepository<Goal, Long> {

    /**
     * Tìm tất cả Goal thuộc về một User.
     */
    List<Goal> findByUser(User user);

    /**
     * Tìm tất cả Goal theo userId (tiện dụng khi chỉ có id).
     */
    List<Goal> findByUserId(Long userId);
}
