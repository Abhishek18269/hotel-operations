package com.hotel.operations.controller;
import com.hotel.operations.dto.Requests.HousekeepingTaskRequest;
import com.hotel.operations.dto.Responses.HousekeepingTaskResponse;
import com.hotel.operations.service.HotelService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequestMapping("/api/housekeeping-tasks")
public class HousekeepingTaskController {
    private final HotelService service; public HousekeepingTaskController(HotelService service) { this.service = service; }
    @GetMapping public List<HousekeepingTaskResponse> all() { return service.tasks(); }
    @GetMapping("/{id}") public HousekeepingTaskResponse one(@PathVariable Long id) { return service.task(id); }
    @PostMapping public ResponseEntity<HousekeepingTaskResponse> create(@Valid @RequestBody HousekeepingTaskRequest request) { return ResponseEntity.status(HttpStatus.CREATED).body(service.createTask(request)); }
    @PutMapping("/{id}") public HousekeepingTaskResponse update(@PathVariable Long id, @Valid @RequestBody HousekeepingTaskRequest request) { return service.updateTask(id, request); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id) { service.deleteTask(id); }
}
