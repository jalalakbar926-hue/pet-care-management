import java.util.List;
public interface ManagementOperations { List<CareRecord> all(); CareRecord find(String id); CareRecord save(String[] values); boolean delete(String id); }
