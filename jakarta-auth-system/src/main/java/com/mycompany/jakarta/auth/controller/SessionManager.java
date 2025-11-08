package com.mycompany.jakarta.auth.controller;



import com.mycompany.jakarta.auth.model.User;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Named;
import java.io.Serializable;

@Named
@SessionScoped
public class SessionManager implements Serializable {
    
    private User currentUser;
    private boolean loggedIn = false;
    
    public void login(User user) {
        this.currentUser = user;
        this.loggedIn = true;
    }
    
    public void logout() {
        this.currentUser = null;
        this.loggedIn = false;
    }
    
    public boolean isLoggedIn() {
        return loggedIn && currentUser != null;
    }
    
    public User getCurrentUser() {
        return currentUser;
    }
    
    public String getWelcomeMessage() {
        if (currentUser != null) {
            return "Welcome, " + currentUser.getFirstName() + "!";
        }
        return "Welcome!";
    }
}