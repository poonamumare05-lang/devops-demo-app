package com.devops.demo;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final Map<Integer, Employee> employees = new ConcurrentHashMap<>();
    private final AtomicInteger nextId = new AtomicInteger(3);

    public EmployeeController() {
        employees.put(1, new Employee(1, "Rahul", "DevOps"));
        employees.put(2, new Employee(2, "Priya", "Testing"));
    }

    @GetMapping
    public List<Employee> getEmployees() {
        return employees.values().stream()
                .sorted((a, b) -> Integer.compare(a.id(), b.id()))
                .toList();
    }

    @GetMapping("/{id}")
    public Employee getEmployee(@PathVariable int id) {
        Employee employee = employees.get(id);
        if (employee == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found");
        }
        return employee;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Employee addEmployee(@RequestBody EmployeeRequest request) {
        int id = nextId.getAndIncrement();
        Employee employee = new Employee(id, request.name(), request.department());
        employees.put(id, employee);
        return employee;
    }

    @GetMapping("/health")
    public Map<String, String> healthCheck() {
        return Map.of("status", "UP", "message", "Application is running successfully!");
    }

    public record Employee(int id, String name, String department) {}
    public record EmployeeRequest(String name, String department) {}
}
