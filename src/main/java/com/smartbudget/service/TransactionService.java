package com.smartbudget.service;

import com.smartbudget.dto.MonthSummaryResponse;
import com.smartbudget.dto.TransactionRequest;
import com.smartbudget.dto.TransactionResponse;
import com.smartbudget.entity.TransactionEntity;
import com.smartbudget.entity.TransactionSource;
import com.smartbudget.entity.TransactionType;
import com.smartbudget.exception.BadRequestException;
import com.smartbudget.exception.ResourceNotFoundException;
import com.smartbudget.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;

    @Transactional
    public TransactionResponse create(TransactionRequest request) {
        return create(request, TransactionSource.MANUAL);
    }

    @Transactional
    public TransactionResponse create(TransactionRequest request, TransactionSource source) {
        var saved = transactionRepository.save(TransactionMapper.toEntity(request, source));
        return TransactionMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public Page<TransactionResponse> list(LocalDate start, LocalDate end, Pageable pageable) {
        if ((start == null) != (end == null)) {
            throw new BadRequestException("Informe start e end juntos para filtrar por periodo");
        }
        if (start != null && end.isBefore(start)) {
            throw new BadRequestException("Data final nao pode ser anterior a data inicial");
        }
        if (start != null && end != null) {
            return transactionRepository.findByOccurredOnBetween(start, end, pageable)
                    .map(TransactionMapper::toResponse);
        }
        return transactionRepository.findAll(pageable).map(TransactionMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public TransactionResponse get(UUID id) {
        return transactionRepository.findById(id)
                .map(TransactionMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Transacao nao encontrada"));
    }

    @Transactional
    public TransactionResponse update(UUID id, TransactionRequest request) {
        TransactionEntity entity = transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transacao nao encontrada"));
        entity.setType(request.type());
        entity.setCategory(TransactionMapper.normalizeCategory(request.category()));
        entity.setDescription(request.description().trim());
        entity.setAmount(request.amount());
        entity.setOccurredOn(request.occurredOn());
        return TransactionMapper.toResponse(transactionRepository.save(entity));
    }

    @Transactional
    public void delete(UUID id) {
        if (!transactionRepository.existsById(id)) {
            throw new ResourceNotFoundException("Transacao nao encontrada");
        }
        transactionRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public MonthSummaryResponse monthSummary(YearMonth month) {
        var start = month.atDay(1);
        var end = month.atEndOfMonth();
        BigDecimal income = transactionRepository.sumByTypeAndPeriod(TransactionType.INCOME, start, end);
        BigDecimal expense = transactionRepository.sumByTypeAndPeriod(TransactionType.EXPENSE, start, end);
        var categories = transactionRepository.sumExpensesByCategory(start, end).stream()
                .map(row -> new MonthSummaryResponse.CategorySummary((String) row[0], (BigDecimal) row[1]))
                .toList();
        return new MonthSummaryResponse(month, income, expense, income.subtract(expense), categories);
    }

    @Transactional(readOnly = true)
    public TransactionResponse biggestExpense(YearMonth month) {
        var start = month.atDay(1);
        var end = month.atEndOfMonth();
        return transactionRepository.findFirstByTypeAndOccurredOnBetweenOrderByAmountDesc(TransactionType.EXPENSE, start, end)
                .map(TransactionMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Nenhuma despesa encontrada no periodo"));
    }
}
