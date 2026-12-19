package com.hotel.operations.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "housekeeping_tasks")
public class HousekeepingTask {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "room_id", nullable = false) private Room room;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "reservation_id") private Reservation reservation;
    @Column(name = "task_date", nullable = false) private LocalDate taskDate;
    @Enumerated(EnumType.STRING) @Column(name = "task_type", nullable = false, length = 30) private TaskType taskType;
    @Column(name = "assigned_to", length = 100) private String assignedTo;
    @Enumerated(EnumType.STRING) @Column(name = "task_status", nullable = false, length = 30) private TaskStatus taskStatus = TaskStatus.PENDING;
    @Column(length = 500) private String remarks;
    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public Room getRoom() { return room; } public void setRoom(Room room) { this.room = room; }
    public Reservation getReservation() { return reservation; } public void setReservation(Reservation reservation) { this.reservation = reservation; }
    public LocalDate getTaskDate() { return taskDate; } public void setTaskDate(LocalDate taskDate) { this.taskDate = taskDate; }
    public TaskType getTaskType() { return taskType; } public void setTaskType(TaskType taskType) { this.taskType = taskType; }
    public String getAssignedTo() { return assignedTo; } public void setAssignedTo(String assignedTo) { this.assignedTo = assignedTo; }
    public TaskStatus getTaskStatus() { return taskStatus; } public void setTaskStatus(TaskStatus taskStatus) { this.taskStatus = taskStatus; }
    public String getRemarks() { return remarks; } public void setRemarks(String remarks) { this.remarks = remarks; }
}
