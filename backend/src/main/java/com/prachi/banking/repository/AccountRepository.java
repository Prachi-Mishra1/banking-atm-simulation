package com.prachi.banking.repository;

import com.prachi.banking.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {

    Optional<Account> findByAccountNumber(String accountNumber);

    boolean existsByAccountNumber(String accountNumber);

    List<Account> findAllByOwner_Id(Long ownerId);

    Optional<Account> findByAccountNumberAndOwner_Id(
            String accountNumber, Long ownerId);

    boolean existsByAccountNumberAndOwner_Id(
            String accountNumber, Long ownerId);
}