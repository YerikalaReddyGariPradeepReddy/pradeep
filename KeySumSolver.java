import java.io.BufferedReader;
import java.io.FileReader;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class KeySumSolver {

    public static void main(String[] args) throws Exception {
        // --- IMPORTANT: Update this path to your JSON file ---
        String filePath = "testcase1.json";

        // 1. Read the JSON file into a string
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line.trim());
            }
        }
        String json = sb.toString();

        // 2. Extract k from JSON manually
        int k = 0;
        String keysSection = json.split("\"keys\"")[1];
        String kPart = keysSection.split("\"k\"\\s*:\\s*")[1].split("[,}]")[0].trim();
        k = Integer.parseInt(kPart);

        // 3. Extract roots manually
        List<BigInteger> roots = new ArrayList<>();
        String[] entries = json.split("\\{");
        for (String entry : entries) {
            if (entry.contains("\"base\"") && entry.contains("\"value\"")) {
                String baseStr = entry.split("\"base\"\\s*:\\s*\"")[1].split("\"")[0];
                String valueStr = entry.split("\"value\"\\s*:\\s*\"")[1].split("\"")[0];
                int base = Integer.parseInt(baseStr);
                BigInteger root = new BigInteger(valueStr, base);
                roots.add(root);
                if (roots.size() >= k) break; // Only take the first k roots
            }
        }

        // 4. Perform polynomial expansion
        List<BigInteger> coeffs = new ArrayList<>();
        coeffs.add(BigInteger.ONE); // Start with coefficient 1

        for (BigInteger root : roots) {
            List<BigInteger> newCoeffs = new ArrayList<>();
            newCoeffs.add(coeffs.get(0).multiply(root.negate()));

            for (int i = 1; i < coeffs.size(); i++) {
                BigInteger newCoeff = coeffs.get(i).multiply(root.negate()).add(coeffs.get(i - 1));
                newCoeffs.add(newCoeff);
            }
            newCoeffs.add(coeffs.get(coeffs.size() - 1));

            coeffs = newCoeffs;
        }

        // Reverse to get from highest degree to constant
        Collections.reverse(coeffs);

        // 5. Print full polynomial
        System.out.print("Polynomial: ");
        for (int i = 0; i < coeffs.size(); i++) {
            BigInteger c = coeffs.get(i);
            int power = coeffs.size() - 1 - i;

            if (c.equals(BigInteger.ZERO)) continue;

            if (i > 0 && c.compareTo(BigInteger.ZERO) > 0) {
                System.out.print(" + ");
            } else if (c.compareTo(BigInteger.ZERO) < 0) {
                System.out.print(" - ");
                c = c.negate();
            }

            if (!c.equals(BigInteger.ONE) || power == 0) {
                System.out.print(c);
            }
            if (power > 0) {
                System.out.print("x");
                if (power > 1) {
                    System.out.print("^" + power);
                }
            }
        }
        System.out.println();

        // 6. Print constant term
        BigInteger constantTerm = coeffs.get(coeffs.size() - 1);
        System.out.println("Constant term = " + constantTerm);
    }
}
