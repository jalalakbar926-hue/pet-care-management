import java.security.SecureRandom;
public class OTPManager {
    private final String otp;private final long expiresAt;private int attempts;private boolean verified;
    public OTPManager(){otp=String.format("%06d",new SecureRandom().nextInt(1_000_000));expiresAt=System.currentTimeMillis()+120_000;}
    public String getDemoCode(){return otp;} public boolean verify(String entered){if(verified||attempts>=3||System.currentTimeMillis()>expiresAt)return false;attempts++;verified=otp.equals(entered==null?"":entered.trim());return verified;}public boolean isVerified(){return verified;}
}
