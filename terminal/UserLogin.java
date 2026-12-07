import java.security.MessageDigest;
public class UserLogin {
    private final FileManager files; public UserLogin(FileManager files){this.files=files;}
    public User login(String identity,String password){for(String[] r:files.read("users.txt"))if(r.length==5&&(r[0].equalsIgnoreCase(identity.trim())||r[1].equalsIgnoreCase(identity.trim())||r[2].equals(identity.trim()))){byte[] expected=java.util.Base64.getDecoder().decode(r[4]),actual=java.util.Base64.getDecoder().decode(UserRegistration.hash(password,r[3]));if(MessageDigest.isEqual(expected,actual))return new User(r[0],r[1],r[2],r[3],r[4]);return null;}return null;}
}
