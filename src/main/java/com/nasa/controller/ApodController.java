package com.nasa.controller;

import com.nasa.model.ApodDto;
import com.nasa.service.ApodService;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/apod")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000"}) // adjust if using React dev server
public class ApodController {

    private final ApodService apodService;

    public ApodController(ApodService apodService) {
        this.apodService = apodService;
    }

    @GetMapping("/today")
    public ResponseEntity<?> today() {
        ApodDto dto = apodService.getToday();
        if (dto == null) return ResponseEntity.status(502).body("Failed to fetch APOD");
        return ResponseEntity.ok(dto);
    }

    @GetMapping
    public ResponseEntity<?> getByDate(
            @RequestParam("date") @Pattern(regexp = "\\d{4}-\\d{2}-\\d{2}") String date) {
        ApodDto dto = apodService.getByDate(date);
        if (dto == null) return ResponseEntity.status(502).body("Failed to fetch APOD");
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/range")
    public ResponseEntity<?> range(@RequestParam String start, @RequestParam String end) {
        List<ApodDto> list = apodService.getRange(start, end, 30);
        return ResponseEntity.ok(list);
    }

    @GetMapping("/recent")
    public ResponseEntity<?> recent(@RequestParam(defaultValue = "10") int count) {
        List<ApodDto> list = apodService.recent(count);
        return ResponseEntity.ok(list);
    }

    @GetMapping("/health")
    public ResponseEntity<?> health() {
        return ResponseEntity.ok("ok");
    }
}
