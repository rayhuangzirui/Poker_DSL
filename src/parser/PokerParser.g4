parser grammar PokerParser;
options { tokenVocab=PokerLexer; }

// Grammar
// Each statement is either ending with a newline or a block statement '{}' with a newline
// The block statement can contain multiple sub-statements
program : (statement)* EOF;
statement: createPlayer | createStrategy |
            createGame | createHand |
            report | useStrategy |
            simulateHands | simulateGames;
// Create Player
createPlayer: CREATE_PLAYER playerName OPEN_BRACE STMT_NEWLINE* defineAttribute* CLOSE_BRACE STMT_NEWLINE*;
defineAttribute: attribute COLON NUMBER COMMA STMT_NEWLINE*;

// Create Strategy
createStrategy: CREATE_STRATEGY strategyName OPEN_BRACE blockStatement? compositeAction? CLOSE_BRACE STMT_NEWLINE*;
blockStatement: ifConditional elseIfConditional* elseStatement;
ifConditional: IF OPEN_PAREN compositeCondition CLOSE_PAREN OPEN_BRACE compositeAction CLOSE_BRACE;
compositeCondition: condition (logicalOperator condition)?;
elseIfConditional: ELSE_IF OPEN_PAREN compositeCondition CLOSE_PAREN OPEN_BRACE compositeAction CLOSE_BRACE;
elseStatement: ELSE OPEN_BRACE compositeAction CLOSE_BRACE;
compositeAction: action (OR_ action)*;
condition: attribute operator NUMBER;
attribute: NAME; // <attribute>, e.g. aggressiveness, patience, risk_tolerance etc. must be defined at the CREATE PLAYER statement

action: FOLD | ALLIN | (BET NUMBER) | (CALL (NUMBER | ANY_)) | (USE strategyName) | (SET OPEN_PAREN attribute COMMA (NUMBER | exp ) CLOSE_PAREN) compositeAction?;

operator: GT | LT | GTE | LTE | EQ | NEQ;
logicalOperator: OR_ | AND_;
exp: (attribute arithOperator NUMBER) | (NUMBER arithOperator attribute);
arithOperator: PLUS | MINUS | MUL | DIV;

// Create Game
createGame: CREATE_GAME gameName OPEN_BRACE gameConfig CLOSE_BRACE; // CREATE GAME <game name> {<block>}
gameConfig: players COMMA? balances COMMA?; // Players: <player>, <player> Balances: <balance>, <balance>
players: PLAYERS COLON playerName (COMMA playerName)*; // Players: <player>, <player>
balances: BALANCES COLON (NUMBER COMMA)* NUMBER; // Balances: <balance>, <balance>

// Create Hand
createHand: CREATE_HAND handName OPEN_BRACE players balances handConfig* CLOSE_BRACE;
handConfig: holeCards | flop | communityCards | turn | river;
holeCards: HOLE_CARDS COLON OPEN_BRACE hand COMMA? (hand COMMA?)* CLOSE_BRACE; // HOLE CARDS: { player: <cards>, player: <cards> }
flop: FLOP COLON cards COMMA?; // FLOP: {<cards>}
communityCards: COMMUNITY_CARDS COLON cards COMMA?; // COMMUNITY CARDS: {<cards>}
turn: TURN COLON card COMMA?; // TURN: {<card>}
river: RIVER COLON card COMMA?; // RIVER: {<card>}
hand: playerName COLON cards; // <hand name>: <cards>
cards: card (COMMA card)*;
card: CARD;

// Use Strategy
useStrategy: USE_STRATEGY OPEN_PAREN playerName COMMA strategyName CLOSE_PAREN; // USE STRATEGY (<player name, strategy name>)

// Simulate Hands
simulateHands: SIMULATE_HANDS OPEN_PAREN handName COMMA NUMBER CLOSE_PAREN; // SIMULATE HANDS (<hand name, number>)

// Simulate Games
simulateGames: SIMULATE_GAMES OPEN_PAREN gameName COMMA NUMBER CLOSE_PAREN (OPEN_BRACE endCondition (COMMA endCondition)? CLOSE_BRACE)?;
endCondition: maxHands? remainingPlayers?;
maxHands: MAX_HANDS COLON NUMBER; // max hands: <number>
remainingPlayers: REMAINING_PLAYERS COLON NUMBER; // remaining players: <number>

// Report
report: REPORT gameName;

playerName: NAME;
strategyName: NAME;
gameName: NAME;
handName: NAME;
