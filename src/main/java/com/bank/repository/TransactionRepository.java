package com.bank.repository;

import com.bank.entity.Transaction;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByFromAccountOrToAccount(String fromAccount, String toAccount);

    Page<Transaction> findByFromAccountOrToAccount(String fromAccount, String toAccount, Pageable pageable);

    @Query("SELECT t FROM Transaction t WHERE (t.fromAccount = :acc OR t.toAccount = :acc) AND t.id < :cursor ORDER BY t.id DESC")
    List<Transaction> findTransactionHistory(@Param("acc") String accountNumber, @Param("cursor") Long cursor, Pageable pageable);

    Optional<Transaction> findByRequestId(String requestId);
}
