package aquaflow;


enum TokenType {
    // Single-character tokens.
    LEFT_PAREN, RIGHT_PAREN,
    PLUS, SEMICOLON, EQUAL, COMMA,

    // Literals.
    IDENTIFIER, NUMBER,

    // Keywords.
    LET, ROOT, OUTPUT, RAIN, SIMULATE, DAYS,

    EOF
}
