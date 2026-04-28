package org.management.personnelmanagement.controller;

import org.management.personnelmanagement.model.Employee;
import org.management.personnelmanagement.service.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/employees")
public class EmployeeController {

    @Autowired
    private EmployeeService service;

    @GetMapping
    public String list(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "fullName") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            Model model
    ) {

        List<Employee> list = service.findAll();

        list = list.stream()
                .filter(e -> e.getFullName().toLowerCase().contains(keyword.toLowerCase())
                        || e.getPosition().toLowerCase().contains(keyword.toLowerCase()))
                .collect(Collectors.toList());

        Comparator<Employee> comparator;
        switch (sortBy) {
            case "salary":
                comparator = Comparator.comparing(Employee::getSalary);
                break;
            case "hireDate":
                comparator = Comparator.comparing(Employee::getHireDate);
                break;
            default:
                comparator = Comparator.comparing(Employee::getFullName);
        }

        if (direction.equals("desc")) comparator = comparator.reversed();
        list.sort(comparator);

        int pageSize = 5;
        int start = page * pageSize;
        int end = Math.min(start + pageSize, list.size());

        List<Employee> pageList = list.subList(start, end);
        int totalPages = (int) Math.ceil((double) list.size() / pageSize);

        model.addAttribute("employees", pageList);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("keyword", keyword);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("direction", direction);

        return "employee-list";
    }

    @GetMapping("/add")
    public String addForm(Model model) {
        model.addAttribute("employee", new Employee());
        return "employee-form";
    }

    @PostMapping("/add")
    public String add(@ModelAttribute Employee e) {
        service.save(e);
        return "redirect:/employees";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("employee", service.findById(id));
        return "employee-form";
    }

    @PostMapping("/edit")
    public String edit(@ModelAttribute Employee e) {
        service.update(e);
        return "redirect:/employees";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        service.delete(id);
        return "redirect:/employees";
    }
}