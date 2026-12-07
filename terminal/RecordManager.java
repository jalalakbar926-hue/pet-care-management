import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;

/** Shared CRUD, validation, ID generation, and pet relationship checks. */
public class RecordManager implements ManagementOperations {
    private final FileManager files; private final String file,prefix; private final String[] labels; private final java.util.function.Function<String[],CareRecord> factory; private final boolean petRecords;
    public RecordManager(FileManager files,String file,String prefix,String[] labels,java.util.function.Function<String[],CareRecord> factory,boolean petRecords){this.files=files;this.file=file;this.prefix=prefix;this.labels=labels;this.factory=factory;this.petRecords=petRecords;}
    public String[] labels(){return labels.clone();}
    @Override public List<CareRecord> all(){List<CareRecord> out=new ArrayList<>();for(String[] v:files.read(file))if(v.length==labels.length)out.add(factory.apply(v));return out;}
    @Override public CareRecord find(String id){return all().stream().filter(x->x.getId().equalsIgnoreCase(id.trim())).findFirst().orElse(null);}
    private String nextId(){int max=0;for(CareRecord x:all()){String n=x.getId().replaceAll("\\D","");try{max=Math.max(max,Integer.parseInt(n));}catch(Exception ignored){}}return prefix+String.format("%04d",max+1);}
    public CareRecord save(String[] input){if(input.length!=labels.length)throw new IllegalArgumentException("Incorrect number of fields.");String[] v=input.clone();
        for(int i=1;i<v.length;i++)if(v[i]==null||v[i].trim().isEmpty())throw new IllegalArgumentException(labels[i]+" is required.");
        if(v[0]==null||v[0].isBlank())v[0]=nextId(); else if(find(v[0])==null && !v[0].matches(prefix+"\\d+"))throw new IllegalArgumentException("Invalid ID.");
        if(!petRecords && !"pets.txt".equals(file) && files.read("pets.txt").stream().noneMatch(p->p.length>0&&p[0].equalsIgnoreCase(v[1].trim())))throw new IllegalArgumentException("Pet ID does not exist.");
        validateDates(v);
        if(file.equals("pets.txt")){try{if(Integer.parseInt(v[4])<0||Double.parseDouble(v[7])<=0)throw new IllegalArgumentException("Age must be zero or more and weight must be greater than zero.");}catch(NumberFormatException e){throw new IllegalArgumentException("Age must be a whole number and weight must be numeric.");}}
        if(file.equals("appointments.txt")){try{LocalDate.parse(v[3]);LocalTime.parse(v[4]);}catch(Exception e){throw new IllegalArgumentException("Use appointment date YYYY-MM-DD and time HH:MM.");}}
        if(file.equals("vaccinations.txt")&&LocalDate.parse(v[4]).isBefore(LocalDate.parse(v[3])))throw new IllegalArgumentException("Next vaccination date cannot be before the vaccination date.");
        List<String[]> rows=files.read(file);boolean replaced=false;for(int i=0;i<rows.size();i++)if(rows.get(i).length>0&&rows.get(i)[0].equalsIgnoreCase(v[0])){rows.set(i,v);replaced=true;break;}if(!replaced)rows.add(v);files.write(file,rows);return factory.apply(v);
    }
    private void validateDates(String[] v){for(int i=1;i<v.length;i++){String s=v[i];if(s.matches("\\d{4}-\\d{2}-\\d{2}")){try{LocalDate.parse(s);}catch(DateTimeParseException e){throw new IllegalArgumentException("Invalid date: "+s);}}}if(file.equals("appointments.txt")){try{LocalDate.parse(v[3]);LocalTime.parse(v[4]);}catch(Exception e){throw new IllegalArgumentException("Use appointment date YYYY-MM-DD and time HH:MM.");}}if(file.equals("vaccinations.txt")){try{LocalDate.parse(v[3]);LocalDate.parse(v[4]);}catch(Exception e){throw new IllegalArgumentException("Use vaccination dates in YYYY-MM-DD format.");}}}
    @Override public boolean delete(String id){if(file.equals("pets.txt")){for(String related:new String[]{"vaccinations.txt","appointments.txt","care_history.txt"})if(files.read(related).stream().anyMatch(r->r.length>1&&r[1].equalsIgnoreCase(id.trim())))throw new IllegalArgumentException("This pet has related care records. Delete those records before deleting the pet.");}List<String[]> rows=files.read(file);boolean removed=rows.removeIf(v->v.length>0&&v[0].equalsIgnoreCase(id.trim()));if(removed)files.write(file,rows);return removed;}
}
