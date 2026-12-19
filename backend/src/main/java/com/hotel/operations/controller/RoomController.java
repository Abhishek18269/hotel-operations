package com.hotel.operations.controller;
import com.hotel.operations.dto.Requests.RoomRequest;
import com.hotel.operations.dto.Responses.RoomResponse;
import com.hotel.operations.service.HotelService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate; import java.util.*;
@RestController @RequestMapping("/api/rooms")
public class RoomController {
    private final HotelService service; public RoomController(HotelService service) { this.service = service; }
    @GetMapping public List<RoomResponse> all() { return service.rooms(); }
    @GetMapping("/{id}") public RoomResponse one(@PathVariable Long id) { return service.room(id); }
    @GetMapping("/availability") public List<RoomResponse> availability(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from, @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) { return service.availableRooms(from, to); }
    @PostMapping public ResponseEntity<RoomResponse> create(@Valid @RequestBody RoomRequest request) { return ResponseEntity.status(HttpStatus.CREATED).body(service.createRoom(request)); }
    @PutMapping("/{id}") public RoomResponse update(@PathVariable Long id, @Valid @RequestBody RoomRequest request) { return service.updateRoom(id, request); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id) { service.deleteRoom(id); }
}
