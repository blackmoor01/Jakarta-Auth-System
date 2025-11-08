package com.mycompany.jakarta.auth.service;


import com.mycompany.jakarta.auth.model.User;
import com.mycompany.jakarta.auth.util.PasswordUtil;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import java.time.LocalDateTime;
import java.util.Optional;



@ApplicationScoped
@Transactional
public class AuthenticationService {
    
    @PersistenceContext
    private EntityManager entityManager;
    
    @Inject
    private PasswordUtil passwordUtil;
    
    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final int LOCK_TIME_MINUTES = 30;
    
    public Optional<User> register(User user){
        try {
            // Check if user already exists
            if (findByEmail(user.getEmail()).isPresent()){
                return Optional.empty();
            }
            
            // Hash password before saving
            user.setPassword(passwordUtil.hashPassword(user.getPassword()));
            user.setIsActive(true);
            
            entityManager.persist(user);
            return Optional.of(user);
        } catch (Exception e){
            return Optional.empty();
        }
    }
    

    
    public Optional<User> login(String email, String password){
        Optional<User> userOptional = findByEmail(email);
        
        if (userOptional.isEmpty()){
            return Optional.empty();
        }
        
        User user = userOptional.get();
        
        // Check if account is locked
        if (isAccountLocked(user)){
            return Optional.empty();
        }
        
        
        // Verify password
        if (passwordUtil.verifyPassword(password, user.getPassword())){
            //Successful login
            user.setFailedLoginAttempts(0);
            user.setAccountLockedUntil(null);
            user.setLastLogin(LocalDateTime.now());
            entityManager.merge(user);
            return Optional.of(user);
        } else {
            // Failed Login
            handleFailedLogin(user);
            return Optional.empty();
        }
    }
    
    
    public Optional<User> findByEmail(String email) {
        try {
            User user = entityManager.createNamedQuery("User.findByEmail", User.class)
                    .setParameter("email", email)
                    .getSingleResult();
            return Optional.of(user);
        } catch (Exception e) {
            return Optional.empty();
        }
    }
    
    public String initiatePasswordReset(String email) {
        Optional<User> userOptional = findByEmail(email);
        if (userOptional.isEmpty()) {
            return null;
        }
        
        User user = userOptional.get();
        String resetToken = passwordUtil.generateResetToken();
        
        user.setPasswordResetToken(resetToken);
        user.setResetTokenExpiry(LocalDateTime.now().plusHours(24)); // Token valid for 24 hours
        
        entityManager.merge(user);
        return resetToken;
    }
    
    public boolean resetPassword(String token, String newPassword) {
        try {
            User user = entityManager.createNamedQuery("User.findByResetToken", User.class)
                    .setParameter("token", token)
                    .getSingleResult();
            
            // Check if token is expired
            if (user.getResetTokenExpiry().isBefore(LocalDateTime.now())) {
                return false;
            }
            
            // Update password and clear reset token
            user.setPassword(passwordUtil.hashPassword(newPassword));
            user.setPasswordResetToken(null);
            user.setResetTokenExpiry(null);
            user.setFailedLoginAttempts(0);
            user.setAccountLockedUntil(null);
            
            entityManager.merge(user);
            return true;
            
        } catch (Exception e) {
            return false;
        }
    }
    
    private boolean isAccountLocked(User user) {
        if (user.getAccountLockedUntil() == null) {
            return false;
        }
        
        if (user.getAccountLockedUntil().isAfter(LocalDateTime.now())) {
            return true;
        } else {
            // Lock period has expired
            user.setAccountLockedUntil(null);
            user.setFailedLoginAttempts(0);
            entityManager.merge(user);
            return false;
        }
    }
    
    private void handleFailedLogin(User user) {
        int failedAttempts = user.getFailedLoginAttempts() + 1;
        user.setFailedLoginAttempts(failedAttempts);
        
        if (failedAttempts >= MAX_FAILED_ATTEMPTS) {
            user.setAccountLockedUntil(LocalDateTime.now().plusMinutes(LOCK_TIME_MINUTES));
        }
        
        entityManager.merge(user);
    }
    
}
