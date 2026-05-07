package parser;

import semantic.SymbolTable;
import lexer.TokenType;

public class TypeChecker {

    private final SymbolTable symbolTable = new SymbolTable();

    public void check(ProgramNode program) {
        for (StatementNode stmt : program.statements) {
            checkStatement(stmt);
        }
    }

    private void checkStatement(StatementNode stmt) {

        if (stmt instanceof DeclarationNode node) {
            symbolTable.declare(node.name, node.type, node.line);
        }

        else if (stmt instanceof AssignmentNode node) {
            String varType = symbolTable.getType(node.name, node.line);
            String valueType = checkExpression(node.value);

            if (!varType.equals(valueType)) {
                throw new RuntimeException(
                        "خطأ دلالي في السطر " + node.line +
                                ": لا يمكن إسناد قيمة من نوع '" + valueType +
                                "' إلى متغير من نوع '" + varType + "'"
                );
            }
        }

        else if (stmt instanceof PrintNode node) {
            checkExpression(node.expression);
        }

        else if (stmt instanceof IfNode node) {
            String conditionType = checkExpression(node.condition);

            if (!conditionType.equals("منطقي")) {
                throw new RuntimeException(
                        "خطأ دلالي في السطر " + node.line +
                                ": شرط لو يجب أن يكون منطقي"
                );
            }

            for (StatementNode s : node.body) {
                checkStatement(s);
            }
        }

        else if (stmt instanceof WhileNode node) {
            String conditionType = checkExpression(node.condition);

            if (!conditionType.equals("منطقي")) {
                throw new RuntimeException(
                        "خطأ دلالي في السطر " + node.line +
                                ": شرط طالما يجب أن يكون منطقي"
                );
            }

            for (StatementNode s : node.body) {
                checkStatement(s);
            }
        }
    }

    private String checkExpression(ExpressionNode expr) {

        if (expr instanceof NumberNode) {
            return "صحيح";
        }

        if (expr instanceof IdentifierNode node) {
            return symbolTable.getType(node.name, node.line);
        }

        if (expr instanceof BinaryNode node) {
            String leftType = checkExpression(node.left);
            String rightType = checkExpression(node.right);

            if (isArithmetic(node.operator)) {
                if (!leftType.equals("صحيح") || !rightType.equals("صحيح")) {
                    throw new RuntimeException(
                            "خطأ دلالي في السطر " + node.line +
                                    ": العمليات الحسابية تعمل على أرقام صحيحة فقط"
                    );
                }

                return "صحيح";
            }

            if (isComparison(node.operator)) {
                if (!leftType.equals(rightType)) {
                    throw new RuntimeException(
                            "خطأ دلالي في السطر " + node.line +
                                    ": لا يمكن المقارنة بين نوعين مختلفين"
                    );
                }

                return "منطقي";
            }
        }

        throw new RuntimeException("خطأ دلالي: تعبير غير معروف");
    }

    private boolean isArithmetic(TokenType type) {
        return type == TokenType.PLUS ||
                type == TokenType.MINUS ||
                type == TokenType.STAR ||
                type == TokenType.SLASH;
    }

    private boolean isComparison(TokenType type) {
        return type == TokenType.EQUAL ||
                type == TokenType.NOT_EQUAL ||
                type == TokenType.GREATER ||
                type == TokenType.LESS ||
                type == TokenType.GREATER_EQUAL ||
                type == TokenType.LESS_EQUAL;
    }
}