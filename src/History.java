import java.util.ArrayList;
import java.util.List;

public class History {
    private final List<String> historyList = new ArrayList<>();

    public void addEntry(String entry) { historyList.add(entry); }

    public String getAll() {
        StringBuilder sb = new StringBuilder();
        for(String s: historyList) sb.append(s).append("\n");
        return sb.toString();
    }

    public void clear() { historyList.clear(); }
}
