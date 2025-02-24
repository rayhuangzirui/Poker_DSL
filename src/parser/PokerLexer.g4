// Reference files from lecture repo: tinyHTMLLexer.g4, TinyVarsLexer.g4
lexer grammar PokerLexer;

@members {
    int braceDepth = 0;
}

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
ELSE_IF: 'else if' SPACE* -> mode(EXP_MODE);
ELSE: 'else' SPACE* ->mode(EXP_MODE);

OPEN_BRACE: '{'; // Open a block statement
CLOSE_BRACE: '}'; // Close a block statement


STMT_NEWLINE: [\r\n]+ ->channel(HIDDEN); // Newline after a statement

// Line breaks are ignored during tokenization (note that this rule only applies in DEFAULT_MODE, not IDENT_MODE)
WS : [\r\n\t ] -> channel(HIDDEN);


// EXP_MODE
mode EXP_MODE;

CREATE_PLAYER_EXP: 'CREATE PLAYER ' -> type(CREATE_PLAYER);
CREATE_STRATEGY_EXP: 'CREATE STRATEGY ' -> type(CREATE_STRATEGY);
CREATE_GAME_EXP: 'CREATE GAME ' -> type(CREATE_GAME);
CREATE_HAND_EXP: 'CREATE HAND ' -> type(CREATE_HAND);
REPORT_EXP: 'REPORT ' -> type(REPORT);
USE_STRATEGY_EXP: 'USE STRATEGY ' -> type(USE_STRATEGY);
SIMULATE_HANDS_EXP: 'SIMULATE HANDS ' -> type(SIMULATE_HANDS);
SIMULATE_GAMES_EXP: 'SIMULATE GAMES ' -> type(SIMULATE_GAMES);

ELSE_IF_EXP: 'else if' SPACE* -> type(ELSE_IF);
ELSE_EXP: 'else' SPACE* -> type(ELSE);

IF: 'if' SPACE*;

FOLD: 'fold' SPACE*;
BET: 'bet' SPACE*;
CALL: 'call' SPACE*;
USE: 'USE' SPACE*;
SET: 'SET' SPACE*;
ALLIN: 'all in' SPACE*;
ANY_: 'any' SPACE*;
OR_: 'OR' SPACE*;
AND_: 'AND' SPACE*;

PLAYERS: 'Players' SPACE*;
BALANCES: 'Balances' SPACE*;
MAX_HANDS: 'max hands' SPACE*;
REMAINING_PLAYERS: 'remaining players' SPACE*;
CARD : ('10' | [2-9] | [JQKA]) [CDHS];

// Keywords for expressions
//EXP_OPEN_BRACE: '{' -> type(OPEN_BRACE);
EXP_OPEN_BRACE: '{' {braceDepth++;} -> type(OPEN_BRACE);

//EXP_CLOSE_BRACE: '}' -> type(CLOSE_BRACE), mode(DEFAULT_MODE);
EXP_CLOSE_BRACE: '}' {
    braceDepth--;
    if (braceDepth == 0) { // only if this is the outer-most brace, switch to default mode
        mode(DEFAULT_MODE);
    }
} -> type(CLOSE_BRACE);

HOLE_CARDS: 'HOLE CARDS' SPACE*;
FLOP: 'FLOP' SPACE*;
COMMUNITY_CARDS: 'COMMUNITY CARDS' SPACE*;
TURN: 'TURN' SPACE*;
RIVER: 'RIVER' SPACE*;

// Basic tokens inside expressions
NAME: [A-Za-z][A-Za-z0-9]*; // Variable names, player names, strategy names, game names, hand names, etc.
NUMBER: [0-9]+;

OPEN_PAREN: '(';
CLOSE_PAREN: ')';
COLON: ':';
COMMA: ','; // separates expressions and arguments
GT: '>';
LT: '<';
GTE: '>=';
LTE: '<=';
EQ: '==';
NEQ: '!=';
PLUS: '+';
MINUS: '-';
MUL: '*';
DIV: '/';




STMT_NEWLINE_IN_EXP: [\r\n]+ -> channel(HIDDEN);

SPACE_IN_EXP: [ \t]+ -> channel(HIDDEN);
SPACE: [ \t]+ -> channel(HIDDEN);
