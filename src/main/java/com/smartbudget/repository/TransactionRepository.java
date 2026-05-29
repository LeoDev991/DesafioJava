package com.smartbudget.repository;

import com.smartbudget.entity.TransactionEntity;
import com.smartbudget.entity.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TransactionRepository extends JpaRepository<TransactionEntity, UUID> {

    Page<TransactionEntity> findByOccurredOnBetween(LocalDate start, LocalDate end, Pageable pageable);

    List<TransactionEntity> findByOccurredOnBetweenOrderByOccurredOnDesc(LocalDate start, LocalDate end);

    @Query("""
            select coalesce(sum(t.amount), 0)
            from TransactionEntity t
            where t.type = :type and t.occurredOn between :start and :end
            """)
    BigDecimal sumByTypeAndPeriod(@Param("type") TransactionType type,
                                  @Param("start") LocalDate start,
                                  @Param("end") LocalDate end);

    @Query("""
            select t.category, coalesce(sum(t.amount), 0)
            from TransactionEntity t
            where t.type = com.smartbudget.entity.TransactionType.EXPENSE
              and t.occurredOn between :start and :end
            group by t.category
            order by coalesce(sum(t.amount), 0) desc
            """)
    List<Object[]> sumExpensesByCategory(@Param("start") LocalDate start, @Param("end") LocalDate end);

    Optional<TransactionEntity> findFirstByTypeAndOccurredOnBetweenOrderByAmountDesc(TransactionType type,
                                                                                     LocalDate start,
                                                                                     LocalDate end);
}
