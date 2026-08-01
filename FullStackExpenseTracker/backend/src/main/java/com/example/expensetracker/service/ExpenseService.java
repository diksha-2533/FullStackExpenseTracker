package com.example.expensetracker.service;

import com.example.expensetracker.entity.Expense;
import com.example.expensetracker.entity.User;
import com.example.expensetracker.repository.ExpenseRepository;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.*;

@Service
public class ExpenseService {
    private final ExpenseRepository repository;

    public ExpenseService(ExpenseRepository repository) {
        this.repository = repository;
    }

    public List<Expense> findAll(User user) {
        return repository.findByUserOrderByCreatedAtDesc(user);
    }

    public Expense add(User user, String category, BigDecimal amount, String comments) {
        Expense e = new Expense();
        e.setUser(user);
        e.setCategory(category);
        e.setAmount(amount);
        e.setComments(comments);
        return repository.save(e);
    }

    public Expense update(User user, Long id, String category, BigDecimal amount, String comments) {
        Expense e = getOwned(user, id);
        e.setCategory(category);
        e.setAmount(amount);
        e.setComments(comments);
        return repository.save(e);
    }

    public void delete(User user, Long id) {
        repository.delete(getOwned(user, id));
    }

    public Map<String, BigDecimal> distribution(User user) {
        Map<String, BigDecimal> result = new LinkedHashMap<>();
        for (Expense e : repository.findByUser(user)) {
            result.merge(e.getCategory(), e.getAmount(), BigDecimal::add);
        }
        return result;
    }

    private Expense getOwned(User user, Long id) {
        Expense e = repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Expense not found"));
        if (!e.getUser().getId().equals(user.getId())) {
            throw new SecurityException("Access denied");
        }
        return e;
    }
}
