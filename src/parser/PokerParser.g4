parser grammar PokerParser;
options { tokenVocab=PokerLexer; }

// Grammar
program : title table* EOF;
title : TITLE_START TEXT;
table: TABLE_START boldrow row*;
boldrow: row;
row: ROW_START (item (SEP item)*)? ROW_END;
item: TEXT;