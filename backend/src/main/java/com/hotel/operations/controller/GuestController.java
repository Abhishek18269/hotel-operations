package com.hotel.operations.controller;
import com.hotel.operations.dto.Requests.GuestRequest;
import com.hotel.operations.dto.Responses.GuestResponse;
import com.hotel.operations.service.HotelService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequestMapping("/api/guests")
public class GuestController {
    private final HotelService service; public GuestController(HotelService service) { this.service = service; }
    @GetMapping public List<GuestResponse> all() { return service.guests(); }
    @GetMapping("/{id}") public GuestResponse one(@PathVariable Long id) { return service.guest(id); }
    @PostMapping public ResponseEntity<GuestResponse> create(@Valid @RequestBody GuestRequest request) { return ResponseEntity.status(HttpStatus.CREATED).body(service.createGuest(request)); }
    @PutMapping("/{id}") public GuestResponse update(@PathVariable Long id, @Valid @RequestBody GuestRequest request) { return service.updateGuest(id, request); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id) { service.deleteGuest(id); }
}
