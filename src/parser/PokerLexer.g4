// Reference: files from lecture repo: tinyHTMLLexer.g4, TinyVarsLexer.g4
lexer grammar PokerLexer;

// (DEFAULT_MODE)
LEADING_SPACE: [ \t]+ -> channel(HIDDEN); // Leading spaces before a keyword

// Keywords that start statements, including a single space in the token forces that one is always used
CREATE_PLAYER: 'CREATE PLAYER ' -> mode(EXP_MODE);
CREATE_STRATEGY: 'CREATE STRATEGY ' -> mode(EXP_MODE);
CREATE_GAME: 'CREATE GAME ' -> mode(EXP_MODE);
CREATE_HAND: 'CREATE HAND ' -> mode(EXP_MODE);
REPORT: 'REPORT ' -> mode(EXP_MODE);
USE_STRATEGY: 'USE STRATEGY ' -> mode(EXP_MODE);
SIMULATE_HANDS: 'SIMULATE HANDS ' -> mode(EXP_MODE);
SIMULATE_GAMES: 'SIMULATE GAMES ' -> mode(EXP_MODE);

// Line breaks are ignored during tokenization (note that this rule only applies in DEFAULT_MODE, not IDENT_MODE)
WS : [\r\n\t ] -> channel(HIDDEN);


// EXP_MODE
mode EXP_MODE;

// Basic tokens inside expressions
NAME: [A-Za-z][A-Za-z0-9]*; // Variable names, player names, strategy names, game names, hand names, etc.
NUMBER: [0-9]+;

// Keywords for expressions
OPEN_BRACE: '{';
CLOSE_BRACE: '}';
OPEN_PAREN: '('; // after if, else if, for conditions
CLOSE_PAREN: ')';
COLON: ':';
COMMA: ','; // separates expressions in a block
IF: 'if';
ELSE: 'else';
ELSE_IF: 'else if';
