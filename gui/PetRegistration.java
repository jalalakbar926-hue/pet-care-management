/** Small facade retained for beginner-friendly registration terminology. */
public class PetRegistration { private final PetProfileManager manager; public PetRegistration(PetProfileManager manager){this.manager=manager;} public CareRecord register(String[] fields){fields[0]="";return manager.save(fields);} }
