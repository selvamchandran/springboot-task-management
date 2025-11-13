package com.selvam.taskmanagement.repository;

import com.selvam.taskmanagement.entity.Task;
import com.selvam.taskmanagement.enums.TaskStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByUserEmail(String email);

    Page<Task> findByUserEmail(String email, Pageable pageable);

    Page<Task> findByUserId(Long userId, Pageable pageable);

    //Filter By Status
    List<Task> findByUserIdAndStatus(Long userId, TaskStatus status);

    //Filter By DueDate range
    List<Task> findByUserIdAndDueDateBetween(Long UserId, LocalDate startDate, LocalDate endDate);

    // Search by keyword in title or description
    @Query("SELECT t FROM Task t WHERE t.user.id = :userId AND " +
            "(LOWER(t.title) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(t.description) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<Task> searchTasks(@Param("userId") Long userId, @Param("keyword") String keyword);

    Optional<Task> findByIdAndUserId(Long taskId, Long userId);
    Page<Task> findByUserIdAndCreatedAtBetween(Long userId, LocalDateTime start, LocalDateTime end, Pageable pageable);

    long countByUserIdAndStatus(Long userId, TaskStatus status);

    long countByUserId(Long id);
}
