package com.selvam.taskmanagement.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.selvam.taskmanagement.enums.TaskStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@EntityListeners(AuditingEntityListener.class)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "task")
public class Task {
    //Task (id, title, description, status, dueDate, userId).

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String description;

    //@Column(nullable = false)
    //private String status;
    @Enumerated(EnumType.STRING)
    private TaskStatus status;

    //OPEN, IN_PROGRESS, DONE
    
//    @Column(nullable = false)
//    private LocalDateTime dueDate = LocalDateTime.now();

    @JsonFormat(pattern = "yyyy-MM-dd") // For JSON serialization/deserialization
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) // For request parameters/form submission
    private LocalDate dueDate;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    // Auditing fields
    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;
}
