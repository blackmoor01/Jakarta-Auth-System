package com.mycompany.jakarta.auth.controller;

import com.mycompany.jakarta.auth.model.User;
import com.mycompany.jakarta.auth.service.AuthenticationService;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Named
@RequestScoped
public class AuthController implements Serializable {
    
    private String email;
    private String password;
    private String confirmPassword;
    private String firstName;
    private String lastName;
    private String resetEmail;
    private String resetToken;
    private String newPassword;
    
    
    @Inject
    private AuthenticationService authService;
    
    @Inject
    private SessionManager sessionManager;
    
    
    public String login(){
        try {
            var userOptional = authService.login(email, password);
            
            if (userOptional.isPresent()){
                User user = userOptional.get();
                
                if (!user.getIsActive()){
                    addMessage(FacesMessage.SEVERITY_ERROR, "Error", "Account is deactivated");
                    return null;
                }
                
                sessionManager.login(user);
                addMessage(FacesMessage.SEVERITY_INFO, "Success", "Login successful!");
                return "/home.xhtml?faces-redirect=true";
            } else {
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", "Invalid email or password");
            return null;
            }
        } catch (Exception e){
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", "Login failed: " + e.getMessage());
            return null;
        }
    }
    
    
    
    public String register(){
        try {
            if (!password.equals(confirmPassword)){
                addMessage(FacesMessage.SEVERITY_ERROR, "Error", "Passwords do not match");
                return null;
            }
            
            
            User newUser = new User(email, password, firstName, lastName);
            var userOptional = authService.register(newUser);
            
            if (userOptional.isPresent()){
                addMessage(FacesMessage.SEVERITY_INFO, "Success", "Registration successful! Please login.");
                return "/login.xhtml?faces-redirect=true";
            } else {
                addMessage(FacesMessage.SEVERITY_ERROR, "Error", "Email already exists!");
                return null;
            }
        } catch (Exception e) {
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", "Registration failed: " + e.getMessage());
            return null;
        }
    }
    
    
    public String logout(){
        sessionManager.logout();
        addMessage(FacesMessage.SEVERITY_INFO, "Success", "Logged out successfully");
        return "/login.xhtml?faces-redirect=true";
    }
    
    
    public void requestPasswordReset(){
        try {
            String token = authService.initiatePasswordReset(resetEmail);
            if (token != null){
                // In a real application, you would send an email here
                addMessage(FacesMessage.SEVERITY_INFO, "Success", "Password reset instructions have been sent to your email");
            } else {
                addMessage(FacesMessage.SEVERITY_ERROR, "Error", "No account found with that email address");
            }
        } catch (Exception e){
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", "Password reset request failed");
        }
    }
    
    
    
     public String completePasswordReset() {
        try {
            boolean success = authService.resetPassword(resetToken, newPassword);
            if (success) {
                addMessage(FacesMessage.SEVERITY_INFO, "Success", "Password reset successful! Please login.");
                return "/login.xhtml?faces-redirect=true";
            } else {
                addMessage(FacesMessage.SEVERITY_ERROR, "Error", "Invalid or expired reset token");
                return null;
            }
        } catch (Exception e) {
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", "Password reset failed");
            return null;
        }
    }
    
    private void addMessage(FacesMessage.Severity severity, String summary, String detail) {
        FacesContext.getCurrentInstance().addMessage(null, 
            new FacesMessage(severity, summary, detail));
    }
}
