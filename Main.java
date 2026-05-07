import lexer.*;
import parser.*;
import semantic.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;

public class Main {

    public static void main(String[] args) throws IOException {

        String source = Files.readString(Path.of("code.txt"));

        Lexer lexer = new Lexer(source);

        Parser parser = new Parser(lexer);

        var program = parser.parse();

        TypeChecker checker = new TypeChecker();
        checker.check(program);

        System.out.println("تم التحليل بنجاح بدون أخطاء");
    }
}