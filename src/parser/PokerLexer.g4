// Reference files from lecture repo: tinyHTMLLexer.g4, TinyVarsLexer.g4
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

OPEN_BRACE: '{' -> mode(EXP_MODE); // Open a block statement
CLOSE_BRACE: '}' -> mode(DEFAULT_MODE); // Close a block statement
STMT_NEWLINE: [\r\n]+; // Newline after a statement

// Line breaks are ignored during tokenization (note that this rule only applies in DEFAULT_MODE, not IDENT_MODE)
WS : [\r\n\t ] -> channel(HIDDEN);


// EXP_MODE
mode EXP_MODE;

// Basic tokens inside expressions
NAME: [A-Za-z][A-Za-z0-9]*; // Variable names, player names, strategy names, game names, hand names, etc.
NUMBER: [0-9]+;
ANY_: 'any'; // Used for call any

EXP_OPEN_BRACE: '{' -> type(OPEN_BRACE);
EXP_CLOSE_BRACE: '}' -> type(CLOSE_BRACE);


// Keywords for expressions
IF: 'if';
ELSE: 'else';
ELSE_IF: 'else if';
HOLE_CARDS: 'HOLE CARDS';
FLOP: 'FLOP';
COMMUNITY_CARDS: 'COMMUNITY CARDS';
TURN: 'TURN';
RIVER: 'RIVER';

//OPEN_BRACE: '{';
//CLOSE_BRACE: '}';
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

OR_: 'OR';
AND_: 'AND';

SPACE_IN_EXP: [ \t]+ -> channel(HIDDEN);
NEWLINE_IN_EXP: [\r\n]+ -> channel(HIDDEN);

FOLD: 'fold';
BET: 'bet';
CALL: 'call';
USE: 'USE';
PLAYERS: 'Players'; // Used in Create Game
BALANCES: 'Balances'; // Used in Create Game
MAX_HANDS: 'max hands'; // Used in Simulate Game
REMAINING_PLAYERS: 'remaining players'; // Used in Simulate Game

SPACE: [ \t]+ -> channel(HIDDEN);
