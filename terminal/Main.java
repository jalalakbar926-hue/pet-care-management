
public class Main {

    private static final int REQUIRED_JAVA_VERSION = 17;

    
    private Main() {
       
    }

   
    public static void main(String[] args) {
        if (!isSupportedJavaVersion()) {
            showJavaVersionMessage();
            return;
        }

        new ConsoleMenu().run();
    }
    private static boolean isSupportedJavaVersion() {
        int installedVersion = Runtime.version().feature();
        return installedVersion >= REQUIRED_JAVA_VERSION;
    }

   
    private static void showJavaVersionMessage() {
        System.out.println("Pet Care Management System requires Java "
                + REQUIRED_JAVA_VERSION + " or newer.");
        System.out.println("Please update Java, then run the application again.");
    }
}
