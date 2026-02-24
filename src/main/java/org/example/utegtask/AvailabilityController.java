package org.example.utegtask;

import org.example.utegtask.dto.AvailabilityResponse;
import org.example.utegtask.service.AvailabilityService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/availability")
public class AvailabilityController {

    private final AvailabilityService availabilityService;

    public AvailabilityController(AvailabilityService availabilityService) {
        this.availabilityService = availabilityService;
    }

    @GetMapping
    public ResponseEntity<?> getAvailability(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {


        if(from == null || to == null) {
            return ResponseEntity.badRequest().body("parameters 'from' and 'to' are required in YYYY-MM-DD format ");
        }
        if(!to.isAfter(from)) {
            return ResponseEntity.badRequest().body("the 'to' date must be strictly after the 'from' date");
        }

        List<AvailabilityResponse> result = availabilityService.getAvailability(from, to);
        return ResponseEntity.ok(result);
    }
}
