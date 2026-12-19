package com.hotel.operations.controller;
import com.hotel.operations.dto.Requests.ReservationRequest;
import com.hotel.operations.dto.Responses.ReservationResponse;
import com.hotel.operations.service.HotelService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequestMapping("/api/reservations")
public class ReservationController {
    private final HotelService service; public ReservationController(HotelService service) { this.service = service; }
    @GetMapping public List<ReservationResponse> all() { return service.reservations(); }
    @GetMapping("/{id}") public ReservationResponse one(@PathVariable Long id) { return service.reservation(id); }
    @PostMapping public ResponseEntity<ReservationResponse> create(@Valid @RequestBody ReservationRequest request) { return ResponseEntity.status(HttpStatus.CREATED).body(service.createReservation(request)); }
    @PutMapping("/{id}") public ReservationResponse update(@PathVariable Long id, @Valid @RequestBody ReservationRequest request) { return service.updateReservation(id, request); }
    @PostMapping("/{id}/check-in") public ReservationResponse checkIn(@PathVariable Long id) { return service.checkIn(id); }
    @PostMapping("/{id}/check-out") public ReservationResponse checkOut(@PathVariable Long id) { return service.checkOut(id); }
    @PostMapping("/{id}/cancel") public ReservationResponse cancel(@PathVariable Long id) { return service.cancelReservation(id); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id) { service.deleteReservation(id); }
}
