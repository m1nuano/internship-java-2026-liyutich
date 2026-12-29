package com.demo.senla.security;

import com.demo.senla.entity.UserAccount;
import com.demo.senla.repository.EmployeeRepository;
import com.demo.senla.repository.UserAccountRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Component
public class UserAccounts implements UserDetailsService {

    private static final String ADMIN_USERNAME = "admin";

    private final EmployeeRepository employeeRepository;
    private final UserAccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminPasswordHash;

    public UserAccounts(EmployeeRepository employeeRepository, UserAccountRepository accountRepository,
                        PasswordEncoder passwordEncoder, SecurityProperties properties) {
        this.employeeRepository = employeeRepository;
        this.accountRepository = accountRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminPasswordHash = passwordEncoder.encode(properties.adminPassword());
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        if (ADMIN_USERNAME.equals(username)) {
            return User.withUsername(username).password(adminPasswordHash).roles(UserAccount.Role.ADMIN.name()).build();
        }

        UserAccount account = accountRepository.findByEmployeeEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("User account not found"));
        return User.withUsername(username).password(account.getPasswordHash()).roles(account.getRole().name()).build();
    }

    @Transactional
    public void create(Long employeeId, String password) {
        var employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new EntityNotFoundException("Employee not found: " + employeeId));
        if (accountRepository.existsById(employeeId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Employee already has a user account");
        }
        accountRepository.save(new UserAccount(employee, passwordEncoder.encode(password)));
    }

    @Transactional
    public void grantAdmin(Long employeeId) {
        UserAccount account = accountRepository.findById(employeeId)
                .orElseThrow(() -> new EntityNotFoundException("User account not found for employee: " + employeeId));
        account.grantAdmin();
    }
}
