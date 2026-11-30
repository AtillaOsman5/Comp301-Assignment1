package edu.yeditepe.comp301.vehicle.controller;

import edu.yeditepe.comp301.vehicle.entity.ServiceAppointment;
import edu.yeditepe.comp301.vehicle.service.AppointmentService;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api")
public class AppointmentController {
    private final AppointmentService s;

    public AppointmentController(AppointmentService s) {
        this.s = s;
    }

    @PostMapping("/appointments")
    @ResponseStatus(org.springframework.http.HttpStatus.CREATED)
    public ServiceAppointment create(@jakarta.validation.Valid @RequestBody edu.yeditepe.comp301.vehicle.dto.AppointmentRequest r) {
        return s.create(r);
    }

    @GetMapping("/appointments/{id}")
    public ServiceAppointment get(@PathVariable Long id) {
        return s.get(id);
    }

    @GetMapping("/appointments/search")
    public List<ServiceAppointment> search(@RequestParam String status, @RequestParam java.time.LocalDate after) {
        return s.byStatus(status, after);
    }

    @GetMapping("/customers/{id}/appointments")
    public List<ServiceAppointment> customer(@PathVariable Long id) {
        return s.byCustomer(id);
    }

    @GetMapping("/vehicles/{id}/appointments")
    public List<ServiceAppointment> vehicle(@PathVariable Long id) {
        return s.byVehicle(id);
    }

    @GetMapping("/customers/{id}/appointments/total")
    public BigDecimal total(@PathVariable Long id) {
        return s.totalForCustomer(id);
    }
}