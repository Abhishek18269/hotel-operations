package com.hotel.operations.repository;
import com.hotel.operations.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface HousekeepingTaskRepository extends JpaRepository<HousekeepingTask, Long> {
    long countByRoomId(Long roomId);
    long countByTaskStatusIn(Collection<TaskStatus> statuses);
    boolean existsByRoomIdAndTaskStatusIn(Long roomId, Collection<TaskStatus> statuses);
    Optional<HousekeepingTask> findFirstByReservationIdAndTaskType(Long reservationId, TaskType taskType);
}
