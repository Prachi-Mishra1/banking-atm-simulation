package com.prachi.banking;

import com.prachi.banking.entity.Account;
import com.prachi.banking.entity.User;
import com.prachi.banking.repository.AccountRepository;
import com.prachi.banking.repository.UserRepository;
import com.prachi.banking.service.JwtService;
import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class BankingSystemApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private JwtService jwtService;

    @Test
    void contextLoads() {
    }

    @Test
    void unauthenticatedUserCannotAccessAccounts() throws Exception {
        mockMvc.perform(get("/api/accounts")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @Transactional
    void userCannotAccessAnotherUsersAccount() throws Exception {
        String suffix = UUID.randomUUID().toString().replace("-", "");

        User firstUser = new User();
        firstUser.setFullName("Test User One");
        firstUser.setEmail("first-" + suffix + "@example.com");
        firstUser.setPasswordHash("test-hash");
        firstUser.setRole("USER");
        userRepository.saveAndFlush(firstUser);

        User secondUser = new User();
        secondUser.setFullName("Test User Two");
        secondUser.setEmail("second-" + suffix + "@example.com");
        secondUser.setPasswordHash("test-hash");
        secondUser.setRole("USER");
        userRepository.saveAndFlush(secondUser);

        Account account = new Account();
        account.setAccountHolderName("Test User Two");
        account.setAccountNumber(suffix.substring(0, 18));
        account.setAccountType("SAVINGS");
        account.setBalance(BigDecimal.ZERO);
        account.setOwner(secondUser);
        accountRepository.saveAndFlush(account);

        String token = jwtService.generateToken(firstUser.getEmail());

        mockMvc.perform(get("/api/accounts/" + account.getAccountNumber())
                .header("Authorization", "Bearer " + token)
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }
}