import java.util.Arrays;
/** Shared base model for the four kinds of pet-care records. */
public class CareRecord extends Entity {
    private String[] values;
    public CareRecord(String[] values){super(values.length==0?"":values[0]);this.values=values.clone();}
    public String[] values(){return values.clone();} public String value(int i){return values[i];}
    public void setValues(String[] values){this.values=values.clone();setId(values[0]);}
    @Override public String summary(){return String.join(" | ",values);}
}
