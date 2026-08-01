package com.example.expensetracker.controller;

import com.example.expensetracker.entity.Expense;
import com.example.expensetracker.service.ExpenseService;
import com.example.expensetracker.service.UserService;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/expenses")
@CrossOrigin(origins = "*")
public class ExpenseController {
    private final ExpenseService expenseService;
    private final UserService userService;

    public ExpenseController(ExpenseService expenseService, UserService userService) {
        this.expenseService = expenseService;
        this.userService = userService;
    }

    @GetMapping
    public List<ExpenseResponse> all(Principal principal) {
        return expenseService.findAll(userService.findByUsername(principal.getName()))
                .stream().map(ExpenseResponse::new).toList();
    }

    @PostMapping
    public ExpenseResponse add(Principal principal, @RequestBody ExpenseRequest request) {
        validate(request);
        return new ExpenseResponse(expenseService.add(
                userService.findByUsername(principal.getName()),
                request.category(), request.amount(), request.comments()));
    }

    @PutMapping("/{id}")
    public ExpenseResponse update(Principal principal, @PathVariable Long id,
                                  @RequestBody ExpenseRequest request) {
        validate(request);
        return new ExpenseResponse(expenseService.update(
                userService.findByUsername(principal.getName()), id,
                request.category(), request.amount(), request.comments()));
    }

    @DeleteMapping("/{id}")
    public Map<String, String> delete(Principal principal, @PathVariable Long id) {
        expenseService.delete(userService.findByUsername(principal.getName()), id);
        return Map.of("message", "Expense deleted");
    }

    @GetMapping("/distribution")
    public Map<String, BigDecimal> distribution(Principal principal) {
        return expenseService.distribution(userService.findByUsername(principal.getName()));
    }

    private void validate(ExpenseRequest r) {
        if (r.category() == null || r.category().isBlank() ||
            r.amount() == null || r.amount().signum() <= 0) {
            throw new IllegalArgumentException("Category and positive amount are required");
        }
    }

    public record ExpenseRequest(String category, BigDecimal amount, String comments) {}
    public record ExpenseResponse(Long id, String category, BigDecimal amount,
                                  String comments, java.time.LocalDateTime createdAt,
                                  java.time.LocalDateTime updatedAt) {
        public ExpenseResponse(Expense e) {
            this(e.getId(), e.getCategory(), e.getAmount(), e.getComments(),
                 e.getCreatedAt(), e.getUpdatedAt());
        }
    }
}
