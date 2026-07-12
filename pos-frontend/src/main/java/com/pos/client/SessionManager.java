package com.pos.client;

public class SessionManager{
    private static SessionManager instance;

    private String token;
    private String username;
    private String fullName;
    private String role;

    private SessionManager(){

    }

    public static SessionManager getInstance(){
        if(instance == null){
            instance = new SessionManager();
        }
        return instance;
    }

    public void login(String token, String username, String fullName, String role){
        this.token = token;
        this.username = username;
        this.fullName = fullName;
        this.role = role;
    }

    public void logout(){
        this.token = null;
        this.username = null;
        this.fullName = null;
        this.role = null;
    }

    public boolean isLoggedIn(){
        return token != null && !token.isBlank();
    }

    public String getToken(){
        return token;
    }

    public String getUsername(){
        return username;
    }

    public String getFullName(){
        return fullName;
    }

    public String getRole(){
        return role;
    }
}
