package com.smartlearninganalytics.repository;

import com.smartlearninganalytics.entity.AvailableTimeSlot;
import com.smartlearninganalytics.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AvailableTimeSlotRepository extends JpaRepository<AvailableTimeSlot, Long> {

    /**
     * Tìm tất cả AvailableTimeSlot thuộc về một User.
     */
    List<AvailableTimeSlot> findByUser(User user);

    /**
     * Tìm tất cả AvailableTimeSlot theo userId.
     */
    List<AvailableTimeSlot> findByUserId(Long userId);

    /**
     * Tìm AvailableTimeSlot của user theo ngày trong tuần (1=Monday … 7=Sunday).
     */
    List<AvailableTimeSlot> findByUserIdAndDayOfWeek(Long userId, Byte dayOfWeek);

    /**
     * Xóa tất cả slot của user (dùng khi cập nhật lại lịch trống).
     */
    void deleteByUserId(Long userId);
}
