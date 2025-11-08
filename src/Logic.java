import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;

public class Logic {

    public BigDecimal evaluate(String expr) {
        if (expr == null) return BigDecimal.ZERO;
        expr = expr.trim();
        if (expr.isEmpty()) return BigDecimal.ZERO;
        expr = expr.replaceAll("\\s+", "");
        return parseExpression(expr);
    }

    private BigDecimal parseExpression(String expr) {
        return new Object() {
            int pos = -1, ch;

            void nextChar() {
                ch = (++pos < expr.length()) ? expr.charAt(pos) : -1;
            }

            boolean eat(int charToEat) {
                while (ch == ' ') nextChar();
                if (ch == charToEat) {
                    nextChar();
                    return true;
                }
                return false;
            }

            BigDecimal parse() {
                nextChar();
                BigDecimal x = parseAddSub();
                if (pos < expr.length()) throw new RuntimeException("Unexpected: " + (char) ch + " at pos " + pos);
                return x;
            }

            BigDecimal parseAddSub() {
                BigDecimal x = parseMulDiv();
                for (;;) {
                    if (eat('+')) {
                        x = x.add(parseMulDiv());
                    } else if (eat('-')) {
                        x = x.subtract(parseMulDiv());
                    } else return x;
                }
            }

            BigDecimal parseMulDiv() {
                BigDecimal x = parsePower();
                for (;;) {
                    if (eat('*')) {
                        x = x.multiply(parsePower());
                    } else if (eat('/')) {
                        BigDecimal denom = parsePower();
                        x = x.divide(denom, 50, RoundingMode.HALF_UP);
                    } else return x;
                }
            }

            // RIGHT-ASSOCIATIVE power: a ^ b ^ c => a ^ (b ^ c)
            BigDecimal parsePower() {
                BigDecimal base = parseFactor();
                if (eat('^')) {
                    BigDecimal exponent = parsePower(); // right-associative
                    if (exponent.scale() == 0 && exponent.compareTo(BigDecimal.ZERO) >= 0) {
                        int expInt = exponent.intValueExact(); // امن چون scale()==0
                        if (expInt > 10000) {
                            throw new RuntimeException("Exponent too large to compute exactly");
                        }
                        return base.pow(expInt);
                    } else {
                        throw new RuntimeException("Only non-negative integer exponents are supported");
                    }
                }
                return base;
            }

            BigDecimal parseFactor() {
                if (eat('+')) return parseFactor(); // unary plus
                if (eat('-')) return parseFactor().negate(); // unary minus

                BigDecimal x;
                int startPos = this.pos;

                if (eat('(')) {
                    x = parseAddSub();
                    if (!eat(')')) throw new RuntimeException("Missing closing parenthesis at pos " + pos);
                } else if ((ch >= '0' && ch <= '9') || ch == '.') {
                    while ((ch >= '0' && ch <= '9') || ch == '.') nextChar();
                    String numberStr = expr.substring(startPos, this.pos);
                    // محافظت: شماره خالی یا نقطه تنها را خطا بده
                    if (numberStr.equals(".") || numberStr.isEmpty()) {
                        throw new RuntimeException("Invalid number at pos " + startPos);
                    }
                    x = new BigDecimal(numberStr);
                } else {
                    throw new RuntimeException("Unexpected character: " + (char) ch + " at pos " + pos);
                }

                // پشتیبانی از فاکتوریل پشت سرهم: n!! = (n!)!
                while (eat('!')) {
                    BigInteger fact = factorialBigInteger(x);
                    x = new BigDecimal(fact);
                }

                return x;
            }

            BigInteger factorialBigInteger(BigDecimal n) {
                // باید عدد صحیح و غیرمنفی باشد
                int intValue = n.intValueExact();
                if (intValue < 0) throw new RuntimeException("Factorial of negative number");
                //if (intValue > 5000) throw new RuntimeException("Factorial too large to compute");
                BigInteger res = BigInteger.ONE;
                for (int i = 2; i <= intValue; i++) {
                    res = res.multiply(BigInteger.valueOf(i));
                }
                return res;
            }

        }.parse();
    }

    public String formatResult(BigDecimal value) {
        return value.stripTrailingZeros().toPlainString();
    }
}
