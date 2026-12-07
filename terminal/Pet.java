public class Pet extends CareRecord { public Pet(String[] v){super(v);} @Override public String summary(){return "Pet " + value(0) + " — " + value(1) + " (" + value(2) + ")";} }
