package edu.yeditepe.comp301.vehicle.service;

import edu.yeditepe.comp301.vehicle.client.PartsInventoryClient;
import edu.yeditepe.comp301.vehicle.entity.AppointmentItem;
import edu.yeditepe.comp301.vehicle.entity.Customer;
import edu.yeditepe.comp301.vehicle.entity.ServiceAppointment;
import edu.yeditepe.comp301.vehicle.entity.Vehicle;
import edu.yeditepe.comp301.vehicle.repository.CustomerRepository;
import edu.yeditepe.comp301.vehicle.repository.ServiceAppointmentRepository;
import edu.yeditepe.comp301.vehicle.repository.VehicleRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AppointmentService {
    private final CustomerRepository customers;
    private final VehicleRepository vehicles;
    private final ServiceAppointmentRepository appointments;
    private final PartsInventoryClient inventory;

    public AppointmentService(CustomerRepository c, VehicleRepository v, ServiceAppointmentRepository a, PartsInventoryClient i) {
        customers = c;
        vehicles = v;
        appointments = a;
        inventory = i;
    }

    @org.springframework.transaction.annotation.Transactional
    public ServiceAppointment create(edu.yeditepe.comp301.vehicle.dto.AppointmentRequest r) {
        Customer c = customers.findById(r.customerId()).orElseThrow(() -> error(404, "Customer not found"));
        Vehicle v = vehicles.findById(r.vehicleId()).orElseThrow(() -> error(404, "Vehicle not found"));
        if (!v.getCustomer().getId().equals(c.getId())) throw error(400, "Vehicle does not belong to customer");
        ServiceAppointment a = new ServiceAppointment(r.appointmentDate(), "PENDING", c, v);
        Map<Long, Integer> quantities = new HashMap<>();
        BigDecimal total = BigDecimal.ZERO;
        for (var item : r.items()) {
            if (item == null || item.partId() == null || item.partId() <= 0 || item.quantity() == null || item.quantity() <= 0)
                throw error(400, "Invalid item");
            try {
                quantities.merge(item.partId(), item.quantity(), Math::addExact);
            } catch (ArithmeticException e) {
                throw error(400, "Quantity too large");
            }
        }
        for (var item : r.items()) {
            var part = inventory.getPart(item.partId());
            if (!inventory.checkAvailability(item.partId(), quantities.get(item.partId())).available())
                throw error(409, "Insufficient stock");
            a.addItem(new AppointmentItem(item.description(), item.partId(), item.quantity(), part.unitPrice()));
            total = total.add(part.unitPrice().multiply(BigDecimal.valueOf(item.quantity())));
        }
        a.setEstimatedTotal(total);
        return appointments.save(a);
    }

    public ServiceAppointment get(Long id) {
        return appointments.findById(id).orElseThrow(() -> error(404, "Appointment not found"));
    }

    public List<ServiceAppointment> byStatus(String status, java.time.LocalDate after) {
        return appointments.findByStatusAndDateAfter(status, after);
    }

    private org.springframework.web.server.ResponseStatusException error(int status, String message) {
        return new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.valueOf(status), message);
    }

    public List<ServiceAppointment> byCustomer(Long id) {
        return appointments.findByCustomerIdJpql(id);
    }

    public List<ServiceAppointment> byVehicle(Long id) {
        return appointments.findByVehicleOrdered(id);
    }

    public BigDecimal totalForCustomer(Long id) {
        return appointments.totalByCustomer(id);
    }
}