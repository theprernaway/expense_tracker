package com.expensetracker.service;

import com.expensetracker.dto.ExpenseRequest;
import com.expensetracker.dto.ExpenseResponse;
import com.expensetracker.entity.Category;
import com.expensetracker.entity.Expense;
import com.expensetracker.entity.User;
import com.expensetracker.exception.ResourceNotFoundException;
import com.expensetracker.repository.CategoryRepository;
import com.expensetracker.repository.ExpenseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final CategoryRepository categoryRepository;

    public ExpenseResponse create(ExpenseRequest request, User user) {
        Category category = null;
        if (request.getCategoryId() != null) {
            category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        }

        Expense expense = Expense.builder()
                .amount(request.getAmount())
                .description(request.getDescription())
                .date(request.getDate())
                .category(category)
                .user(user)
                .build();

        return toResponse(expenseRepository.save(expense));
    }

    public List<ExpenseResponse> getAll(User user, LocalDate start, LocalDate end, Long categoryId) {
        List<Expense> expenses;

        if (start != null && end != null) {
            expenses = expenseRepository.findByUserAndDateBetween(user, start, end);
        } else if (categoryId != null) {
            expenses = expenseRepository.findByUserAndCategoryId(user, categoryId);
        } else {
            expenses = expenseRepository.findByUser(user);
        }

        return expenses.stream().map(this::toResponse).toList();
    }

    public ExpenseResponse update(Long id, ExpenseRequest request, User user) {
        Expense expense = getOwnedExpense(id, user);

        Category category = null;
        if (request.getCategoryId() != null) {
            category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        }

        expense.setAmount(request.getAmount());
        expense.setDescription(request.getDescription());
        expense.setDate(request.getDate());
        expense.setCategory(category);

        return toResponse(expenseRepository.save(expense));
    }

    public void delete(Long id, User user) {
        Expense expense = getOwnedExpense(id, user);
        expenseRepository.delete(expense);
    }

    public Map<String, BigDecimal> getSummaryByCategory(User user) {
        List<Object[]> rows = expenseRepository.sumAmountByCategoryForUser(user);
        Map<String, BigDecimal> summary = new HashMap<>();
        for (Object[] row : rows) {
            String categoryName = row[0] != null ? (String) row[0] : "Uncategorized";
            BigDecimal amount = (BigDecimal) row[1];
            summary.put(categoryName, amount);
        }
        return summary;
    }

    private Expense getOwnedExpense(Long id, User user) {
        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Expense not found"));

        if (!expense.getUser().getId().equals(user.getId())) {
            throw new ResourceNotFoundException("Expense not found");
        }
        return expense;
    }

    private ExpenseResponse toResponse(Expense expense) {
        return ExpenseResponse.builder()
                .id(expense.getId())
                .amount(expense.getAmount())
                .description(expense.getDescription())
                .date(expense.getDate())
                .categoryId(expense.getCategory() != null ? expense.getCategory().getId() : null)
                .categoryName(expense.getCategory() != null ? expense.getCategory().getName() : null)
                .build();
    }
}
