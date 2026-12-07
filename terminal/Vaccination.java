public class Vaccination extends CareRecord { public Vaccination(String[] v){super(v);} @Override public String summary(){return "Vaccine " + value(0) + " — pet " + value(1) + ", " + value(2);} }
