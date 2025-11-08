import java.math.BigDecimal;

public class Memory {
    private BigDecimal memoryValue = BigDecimal.ZERO;

    public void add(BigDecimal value) { memoryValue = memoryValue.add(value); }
    public void subtract(BigDecimal value) { memoryValue = memoryValue.subtract(value); }
    public BigDecimal recall() { return memoryValue; }
    public void clear() { memoryValue = BigDecimal.ZERO; }
}
