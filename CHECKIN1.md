**What is the high-level purpose of your DSL? What kind of users is it aimed at? What will it enable users to do?** 

At a high level, our DSL may be described as a language to generate simulation data for configurable poker games (Monte Carlo simulations for poker).

The target user for this DSL is a poker player who wishes to generate statistical data for given poker hands. The user will be able to set up various parameters of a poker game (eg. player betting strategy, player hole cards, community cards), and run multiple simulations of the game to generate statistical data for the outcome of the game.

The DSL should also provide summary statistics on the outcomes of the simulations (ex. with the given configuration, what is the expected winnings of player 1).

---

**What are the 2-3 rich features of your DSL? A rich feature should be more complex than a choice in a set (e.g., the ability to choose between colours for a title is not a “rich” feature). What customisation will each feature enable? Which features can be combined to interact in useful or creative ways?**

- Ability to configure AI players with different playstyles
- Given a game state, compare each player’s cards and determine a winner
- Mutable State: Each player will have a certain amount of money. As they play hands, this amount will change
- For loop: We have the ability to simulate multiple games. This will repeat the game loop for many iterations

--- 

**Example snippets of your DSL that illustrate at least each rich feature, and any interesting interaction between those.**

This snippet:

1. Create 2 AI players, with configurable strategies
2. Set up a game with the 2 players, “fix” the hole cards dealt to each player, “fix” the cards that are dealt on the flop, and have a list of cards to exclude (eg. these cards will never be dealt)
3. Simulate the outcome of 10 hands, resetting the game state after every simulation
4. Print out the statistics of the 10 simulated hands
5. Simulate a game, and play until there is only 1 player left
6. Print out the results of the simulated game

```
Create Player AI Bot1 {
	strategy: “aggressive”,
	balance: 100
}
Create Player AI Bot2 {
	strategy: “tight”,
	balance: 100
}


Create Game G1 {
	Players: Bot1, Bot2
}
G2 Configure {
	Bot1: AC AS
	Bot2: AD AH
	Flop:  2H 7S KD
	Exclude:  9S 10C JH QD
}

G2 Simulate {
	Hands: 10
	Reset: true
}
G2 Show Stats

# Example Output:
==========================================================
Average win: {
	Bot1: 10
	Bot2: -10
}
Win rate: {
	Bot1: 0.3
	Bot2: 0.7
}
Fold rate {
	Bot1: 0.4
	Bot2: 0.8
}
==========================================================


G2 Simulate
G2 Show Results
# Example Output:
==========================================================
Average win: {
	Bot1: 10
	Bot2: -10
}
Win rate: {
	Bot1: 0.3
	Bot2: 0.7
}
Fold rate {
	Bot1: 0.4
	Bot2: 0.8
}
Final balance: {
	Bot1: 200
	Bot2: 0
}
```

---

**Note any important changes/feedback from TA discussion**

Our TA told us to ensure there are enough rich features in our DSL. I believe there is more than enough complexity in our DSL to accommodate at least 3 rich features. Our TA suggested we be able to configure the betting strategy for each AI player. Our TA said that, while they are not familiar with poker, the poker DSL seems appropriate.

---

**Note any planned follow-up tasks or features still to design**

List of features we still need to design:
- What betting strategies do we want to support for the AI players? What settings will the user be able to configure?
- Make an exhaustive list of settings the user will be able to configure for a poker game
- The user will be able to simulate a given number of hands, or an entire game (eg. until there is only 1 winner). Do we want to support any other simulations?
- Make an exhaustive list of the summary statistics we want our DSL to report


