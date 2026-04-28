package org.management.personnelmanagement.service;

import org.management.personnelmanagement.model.Employee;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class EmployeeService {

    private List<Employee> list = new ArrayList<>();
    private Long currentId = 1L;

    public List<Employee> findAll() {
        return list;
    }

    public void save(Employee e) {
        e.setId(currentId++);
        list.add(e);
    }

    public Employee findById(Long id) {
        return list.stream()
                .filter(e -> e.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    public void update(Employee e) {
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId().equals(e.getId())) {
                list.set(i, e);
                return;
            }
        }
    }

    public void delete(Long id) {
        list.removeIf(e -> e.getId().equals(id));
    }

    public boolean isEmailExist(String email) {
        return list.stream()
                .anyMatch(e -> e.getEmail().equalsIgnoreCase(email));
    }
}
