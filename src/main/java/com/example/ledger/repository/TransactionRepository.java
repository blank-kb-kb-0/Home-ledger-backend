package com.example.ledger.repository;

import com.example.ledger.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;
import java.math.BigDecimal;

public interface TransactionRepository extends JpaRepository<Transaction, String> {

    // 按时间范围查询，并按时间倒序排列
    List<Transaction> findByTransactionDateBetweenOrderByTransactionDateDesc(LocalDateTime start, LocalDateTime end);

    // 自定义 SQL：计算某段时间总收入
    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t WHERE t.type = '收入' AND t.transactionDate BETWEEN :start AND :end")
    BigDecimal sumIncomeByDateRange(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    // 自定义 SQL：计算某段时间总支出
    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t WHERE t.type = '支出' AND t.transactionDate BETWEEN :start AND :end")
    BigDecimal sumExpenseByDateRange(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}