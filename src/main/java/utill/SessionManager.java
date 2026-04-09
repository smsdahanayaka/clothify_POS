package utill;

// keeps track of the logged in user
public class SessionManager {
    private static SessionManager instance;
    private String userName;
    private String email;
    private String userType;

    private SessionManager() {
    }

    public static SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    public void setCurrentUser(String userName, String email, String userType) {
        this.userName = userName;
        this.email = email;
        this.userType = userType;
    }

    public String getUserName() {
        return userName;
    }

    public String getEmail() {
        return email;
    }

    public String getUserType() {
        return userType;
    }

    public boolean isAdmin() {
        return "Admin".equals(userType);
    }

    public void logout() {
        userName = null;
        email = null;
        userType = null;
    }
}
