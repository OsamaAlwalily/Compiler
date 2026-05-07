package parser;

import lexer.*;
import java.util.*;

public class Parser {

    private Lexer lexer;
    private Token currentToken;

    public Parser(Lexer lexer) {
        this.lexer = lexer;
        this.currentToken = lexer.nextToken();
    }

    public ProgramNode parse() {
        List<StatementNode> statements = statementList();
        match(TokenType.EOF);
        return new ProgramNode(statements);
    }

    private List<StatementNode> statementList() {
        List<StatementNode> statements = new ArrayList<>();

        while (currentToken.getType() != TokenType.EOF &&
                currentToken.getType() != TokenType.RBRACE) {
            statements.add(statement());
        }

        return statements;
    }

    private StatementNode statement() {
        return switch (currentToken.getType()) {
            case INT, BOOL -> declaration();
            case IDENTIFIER -> assignment();
            case IF -> ifStatement();
            case WHILE -> whileStatement();
            case PRINT -> printStatement();
            default -> throw error("أمر غير صحيح");
        };
    }

    private StatementNode declaration() {
        Token typeToken = currentToken;
        String type = typeToken.getType() == TokenType.INT ? "صحيح" : "منطقي";

        match(currentToken.getType());

        Token name = currentToken;
        match(TokenType.IDENTIFIER);
        match(TokenType.SEMICOLON);

        return new DeclarationNode(type, name.getLexeme(), typeToken.getLine());
    }

    private StatementNode assignment() {
        Token name = currentToken;

        match(TokenType.IDENTIFIER);
        match(TokenType.ASSIGN);

        ExpressionNode value = expression();

        match(TokenType.SEMICOLON);

        return new AssignmentNode(name.getLexeme(), value, name.getLine());
    }

    private StatementNode printStatement() {
        Token print = currentToken;

        match(TokenType.PRINT);
        match(TokenType.LPAREN);

        ExpressionNode expr = expression();

        match(TokenType.RPAREN);
        match(TokenType.SEMICOLON);

        return new PrintNode(expr, print.getLine());
    }

    private StatementNode ifStatement() {
        Token ifToken = currentToken;

        match(TokenType.IF);
        match(TokenType.LPAREN);

        ExpressionNode condition = condition();

        match(TokenType.RPAREN);
        match(TokenType.LBRACE);

        List<StatementNode> body = statementList();

        match(TokenType.RBRACE);

        return new IfNode(condition, body, ifToken.getLine());
    }

    private StatementNode whileStatement() {
        Token whileToken = currentToken;

        match(TokenType.WHILE);
        match(TokenType.LPAREN);

        ExpressionNode condition = condition();

        match(TokenType.RPAREN);
        match(TokenType.LBRACE);

        List<StatementNode> body = statementList();

        match(TokenType.RBRACE);

        return new WhileNode(condition, body, whileToken.getLine());
    }

    private ExpressionNode condition() {
        ExpressionNode left = expression();

        Token op = currentToken;

        if (!isRelOp(op.getType())) {
            throw error("متوقع عامل مقارنة");
        }

        match(op.getType());

        ExpressionNode right = expression();

        return new BinaryNode(left, op.getType(), right, op.getLine());
    }

    private ExpressionNode expression() {
        ExpressionNode expr = term();

        while (currentToken.getType() == TokenType.PLUS ||
                currentToken.getType() == TokenType.MINUS) {
            Token op = currentToken;
            match(op.getType());
            ExpressionNode right = term();
            expr = new BinaryNode(expr, op.getType(), right, op.getLine());
        }

        return expr;
    }

    private ExpressionNode term() {
        ExpressionNode expr = factor();

        while (currentToken.getType() == TokenType.STAR ||
                currentToken.getType() == TokenType.SLASH) {
            Token op = currentToken;
            match(op.getType());
            ExpressionNode right = factor();
            expr = new BinaryNode(expr, op.getType(), right, op.getLine());
        }

        return expr;
    }

    private ExpressionNode factor() {
        Token token = currentToken;

        switch (token.getType()) {
            case NUMBER:
                match(TokenType.NUMBER);
                return new NumberNode(token.getLexeme(), token.getLine());

            case IDENTIFIER:
                match(TokenType.IDENTIFIER);
                return new IdentifierNode(token.getLexeme(), token.getLine());

            case LPAREN:
                match(TokenType.LPAREN);
                ExpressionNode expr = expression();
                match(TokenType.RPAREN);
                return expr;

            default:
                throw error("متوقع رقم أو متغير أو تعبير بين أقواس");
        }
    }

    private boolean isRelOp(TokenType type) {
        return type == TokenType.EQUAL ||
                type == TokenType.NOT_EQUAL ||
                type == TokenType.GREATER ||
                type == TokenType.LESS ||
                type == TokenType.GREATER_EQUAL ||
                type == TokenType.LESS_EQUAL;
    }

    private void match(TokenType expected) {
        if (currentToken.getType() == expected) {
            currentToken = lexer.nextToken();
        } else {
            throw error("متوقع " + expected + " لكن الموجود " + currentToken.getType());
        }
    }

    private RuntimeException error(String message) {
        return new RuntimeException("خطأ نحوي في السطر " + currentToken.getLine() + ": " + message);
    }
}