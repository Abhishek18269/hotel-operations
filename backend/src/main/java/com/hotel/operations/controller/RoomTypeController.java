package com.hotel.operations.controller;
import com.hotel.operations.dto.Requests.RoomTypeRequest;
import com.hotel.operations.dto.Responses.RoomTypeResponse;
import com.hotel.operations.service.HotelService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequestMapping("/api/room-types")
public class RoomTypeController {
    private final HotelService service; public RoomTypeController(HotelService service) { this.service = service; }
    @GetMapping public List<RoomTypeResponse> all() { return service.roomTypes(); }
    @GetMapping("/{id}") public RoomTypeResponse one(@PathVariable Long id) { return service.roomType(id); }
    @PostMapping public ResponseEntity<RoomTypeResponse> create(@Valid @RequestBody RoomTypeRequest request) { return ResponseEntity.status(HttpStatus.CREATED).body(service.createRoomType(request)); }
    @PutMapping("/{id}") public RoomTypeResponse update(@PathVariable Long id, @Valid @RequestBody RoomTypeRequest request) { return service.updateRoomType(id, request); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id) { service.deleteRoomType(id); }
}
