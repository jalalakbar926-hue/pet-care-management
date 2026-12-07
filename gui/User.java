public class User {
    private final String username,email,phone,salt,passwordHash;
    public User(String username,String email,String phone,String salt,String passwordHash){this.username=username;this.email=email;this.phone=phone;this.salt=salt;this.passwordHash=passwordHash;}
    public String getUsername(){return username;} public String getEmail(){return email;} public String getPhone(){return phone;} public String getSalt(){return salt;} public String getPasswordHash(){return passwordHash;}
}
