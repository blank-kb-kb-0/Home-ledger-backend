package com.example.ledger.controller;

import com.example.ledger.entity.Transaction;
import com.example.ledger.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController // 标记为 REST 控制器
@RequestMapping("/api/ledger") // 基础路径
@CrossOrigin(origins = "*") // 【关键】允许所有来源跨域访问 (鸿蒙 App 需要)
public class LedgerController {

    @Autowired
    private TransactionRepository repository;

    // 1. 获取列表 (支持按日期筛选)
    @GetMapping("/list")
    public List<Transaction> getTransactions(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        if (startDate != null && endDate != null) {
            return repository.findByTransactionDateBetweenOrderByTransactionDateDesc(
                    startDate.atStartOfDay(),
                    endDate.plusDays(1).atStartOfDay()
            );
        }
        return repository.findAll();
    }

    // 2. 新增记录
    @PostMapping("/add")
    public Transaction addTransaction(@RequestBody Transaction transaction) {
        if (transaction.getId() == null || transaction.getId().isEmpty()) {
            transaction.setId(UUID.randomUUID().toString()); // 生成唯一 ID
        }
        return repository.save(transaction);
    }

    // 3. 删除记录
    @DeleteMapping("/delete/{id}")
    public Map<String, Object> deleteTransaction(@PathVariable String id) {
        Map<String, Object> res = new HashMap<>();
        repository.deleteById(id);
        res.put("success", true);
        res.put("message", "删除成功");
        return res;
    }

    // 4. 获取统计数据 (用于报表)
    @GetMapping("/stats")
    public Map<String, Object> getStats(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        BigDecimal income = repository.sumIncomeByDateRange(startDate.atStartOfDay(), endDate.plusDays(1).atStartOfDay());
        BigDecimal expense = repository.sumExpenseByDateRange(startDate.atStartOfDay(), endDate.plusDays(1).atStartOfDay());

        Map<String, Object> res = new HashMap<>();
        res.put("income", income);
        res.put("expense", expense);
        res.put("balance", income.subtract(expense));
        return res;
    }
}