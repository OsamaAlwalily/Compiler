package semantic;

import java.util.*;

public class SymbolTable {

    private final Map<String, String> symbols = new HashMap<>();

    public void declare(String name, String type, int line) {
        if (symbols.containsKey(name)) {
            throw new RuntimeException("خطأ دلالي في السطر " + line +
                    ": المتغير '" + name + "' تم تعريفه مسبقًا");
        }

        symbols.put(name, type);
    }

    public String getType(String name, int line) {
        if (!symbols.containsKey(name)) {
            throw new RuntimeException("خطأ دلالي في السطر " + line +
                    ": المتغير '" + name + "' غير معرف");
        }

        return symbols.get(name);
    }
}