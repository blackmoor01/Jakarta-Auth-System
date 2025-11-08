package com.mycompany.jakarta.auth.util;


import jakarta.enterprise.context.ApplicationScoped;
import org.mindrot.jbcrypt.BCrypt;


@ApplicationScoped
public class PasswordUtil {
    
    // Hash a password using BCrypt
    
    public String hashPassword(String plainPassword){
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(12));
    }
    
    // Verify a password against a hash
    public boolean verifyPassword(String plainPassword, String hashedPassword){
        try {
            return BCrypt.checkpw(plainPassword, hashedPassword);
        } catch (Exception e) {
            return false;
        }
    }
    
    
    // Generate a secure random token for password reset
    public String generateResetToken(){
        return java.util.UUID.randomUUID().toString();
    }
    
    
}
