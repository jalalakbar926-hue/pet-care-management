import java.util.*;
public class ForgotPassword {
    private final FileManager files;private OTPManager otp;private String email;
    public ForgotPassword(FileManager files){this.files=files;}
    public String start(String email){this.email=email.trim();boolean found=files.read("users.txt").stream().anyMatch(r->r.length==5&&r[1].equalsIgnoreCase(this.email));if(!found)throw new IllegalArgumentException("No account uses that email address.");otp=new OTPManager();return otp.getDemoCode();}
    public boolean verify(String code){if(otp==null)throw new IllegalStateException("Request an OTP first.");return otp.verify(code);}
    public void reset(String password,String confirm){if(otp==null||!otp.isVerified())throw new IllegalStateException("Verify the OTP before resetting your password.");if(!password.equals(confirm))throw new IllegalArgumentException("Passwords do not match.");PasswordValidator.validate(password);List<String[]> rows=files.read("users.txt");for(String[] r:rows)if(r.length==5&&r[1].equalsIgnoreCase(email)){r[3]=Base64.getEncoder().encodeToString(UserRegistration.random(16));r[4]=UserRegistration.hash(password,r[3]);files.write("users.txt",rows);otp=null;return;}throw new IllegalArgumentException("Account no longer exists.");}
}
