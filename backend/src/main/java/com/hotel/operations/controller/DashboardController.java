package com.hotel.operations.controller;
import com.hotel.operations.dto.Responses.DashboardResponse;
import com.hotel.operations.service.HotelService;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/dashboard")
public class DashboardController {
    private final HotelService service; public DashboardController(HotelService service) { this.service = service; }
    @GetMapping public DashboardResponse dashboard() { return service.dashboard(); }
}
