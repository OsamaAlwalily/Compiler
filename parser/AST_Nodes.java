package parser;

import lexer.TokenType;
import java.util.List;

public class AST_Nodes { }

abstract class ASTNode {
    int line;

    ASTNode(int line) {
        this.line = line;
    }
}

class ProgramNode extends ASTNode {
    List<StatementNode> statements;

    ProgramNode(List<StatementNode> statements) {
        super(1);
        this.statements = statements;
    }
}

abstract class StatementNode extends ASTNode {
    StatementNode(int line) {
        super(line);
    }
}

class DeclarationNode extends StatementNode {
    String type;
    String name;

    DeclarationNode(String type, String name, int line) {
        super(line);
        this.type = type;
        this.name = name;
    }
}

class AssignmentNode extends StatementNode {
    String name;
    ExpressionNode value;

    AssignmentNode(String name, ExpressionNode value, int line) {
        super(line);
        this.name = name;
        this.value = value;
    }
}

class PrintNode extends StatementNode {
    ExpressionNode expression;

    PrintNode(ExpressionNode expression, int line) {
        super(line);
        this.expression = expression;
    }
}

class IfNode extends StatementNode {
    ExpressionNode condition;
    List<StatementNode> body;

    IfNode(ExpressionNode condition, List<StatementNode> body, int line) {
        super(line);
        this.condition = condition;
        this.body = body;
    }
}

class WhileNode extends StatementNode {
    ExpressionNode condition;
    List<StatementNode> body;

    WhileNode(ExpressionNode condition, List<StatementNode> body, int line) {
        super(line);
        this.condition = condition;
        this.body = body;
    }
}

abstract class ExpressionNode extends ASTNode {
    ExpressionNode(int line) {
        super(line);
    }
}

class NumberNode extends ExpressionNode {
    String value;

    NumberNode(String value, int line) {
        super(line);
        this.value = value;
    }
}

class IdentifierNode extends ExpressionNode {
    String name;

    IdentifierNode(String name, int line) {
        super(line);
        this.name = name;
    }
}

class BinaryNode extends ExpressionNode {
    ExpressionNode left;
    TokenType operator;
    ExpressionNode right;

    BinaryNode(ExpressionNode left, TokenType operator, ExpressionNode right, int line) {
        super(line);
        this.left = left;
        this.operator = operator;
        this.right = right;
    }
}