# Catan-Remix

## Team Information

### Team Members
- Taito Sugiyama
- James Wong
- Chuqian Xiao
- Alison Cai

---

## Project Description

### Domain
Our own rendition of the classic board game Catan.

A local multiplayer strategy board game where players compete to build and expand their civilizations. Place roads, settlements (1 point each), and cities (2 points each), and roll dice to gather resources. Build more infrastructure, compete for the Longest Road, and be the first to reach 10 victory points!

Our game also incorporates real-world weather conditions to influence resource production.

---

## Game Rules

### 1. Game Setup
- The game supports 2–4 players playing locally on the same device
- Each player enters a unique name of at most 20 characters (spaces included) before starting the game. Spaces at the start and end of a name are removed
- Players select a city from six predefined locations: Toronto, London, Tokyo, New York, Paris, and Sydney
- A new board is randomly generated for each game. The desert is placed in the centre, while the other 18 resource hexes and number tokens are shuffled. The red numbers (6 and 8) are never placed on neighbouring hexes
- After the game starts, players take turns placing their initial settlements and roads
- Initial placement follows a snake order (forward order followed by reverse order):
  - **2 players:** P1 → P2 → P2 → P1
  - **3 players:** P1 → P2 → P3 → P3 → P2 → P1
  - **4 players:** P1 → P2 → P3 → P4 → P4 → P3 → P2 → P1
- During each placement turn, the player places one settlement followed by one road adjacent to that settlement
- Initial placements do not require resources
- Until the initial placement phase is finished, the Roll Dice, Build, Shop and End Turn buttons do nothing and show "Finish placing the starting settlements and roads first." under the board
- After placing their second settlement (the one placed in the reverse half of the snake order), each player receives 1 resource for each resource tile adjacent to that settlement. The desert gives nothing. A player's first settlement gives no resources
- Each player starts regular gameplay with 2 settlements and 2 roads

### 2. Turn Rules
- After the initial placement phase, regular gameplay begins with Player 1
- Players take turns in ascending player order (P1 → P2 → P3 → P4, depending on the number of players), returning to Player 1 after the last player finishes their turn
- At the beginning of each turn, the active player rolls 2 six-sided dice once
- The sum of the 2 dice determines which tiles produce resources
- After rolling the dice and collecting resources, the active player can build roads, settlements, or cities if they have sufficient resources and the selected locations are valid
- The active player can exchange resources through the Resource Shop after rolling the dice
- If the active player can still afford a road, settlement or city and has a valid place for it, the game asks them to confirm before ending their turn
- Once the active player ends their turn, the game proceeds to the next player

### 3. Resource Production
- The game uses five resources: Lumber, Brick, Wool, Grain, and Ore
- The active player rolls 2 six-sided dice, and their results are added together
- Tiles with number tokens matching the dice total produce resources
- Players with settlements or cities adjacent to those tiles receive the corresponding resources:
  - **Settlement:** Produces 1 resource
  - **City:** Produces 2 resources
- Weather-based production bonuses double the production of the corresponding resource for both settlements and cities
- Weather bonuses apply to dice-based resource production, not to the starting resources received during initial placement
- If the dice total is 7, no resources are distributed
- If no players have settlements or cities adjacent to the matching tiles, no resources are distributed

### 4. Building Rules
- Players can build roads, settlements, and cities by spending the required resources
- The resource costs for each structure are:
  - **Road:** 1 Lumber + 1 Brick
  - **Settlement:** 1 Lumber + 1 Brick + 1 Wool + 1 Grain
  - **City:** 2 Grain + 3 Ore
- Roads are placed on edges, while settlements and cities are placed on vertices
- A road must connect to the player's existing road network or building, following the game's placement rules
- A new settlement must connect to the player's road network, except during the initial placement phase
- A settlement must be at least 2 edges away from any other settlement or city, regardless of ownership
- A city can only be built by upgrading an existing settlement owned by the player
- Each settlement is worth 1 victory point, while each city is worth 2 victory points. Upgrading a settlement to a city increases the player's total victory points by 1

### 5. Longest Road
- A player must have a continuous road of at least 5 segments to qualify for the Longest Road bonus
- The player holding the Longest Road receives 2 additional victory points
- Each road segment can only be counted once
- An opponent's settlement or city can interrupt a player's continuous road
- If another player has a longer qualifying road, the bonus transfers to that player
- If another player ties with the current holder for the longest qualifying road, the current holder retains the bonus
- If multiple players tie for the longest qualifying road and none of them is the current holder, no player receives the bonus
- If no player meets the minimum requirement of 5 segments, the bonus is removed
- The system recalculates Longest Road after each successful build
- Longest Road is recalculated before checking the victory condition, allowing a player to win by earning the 2-point Longest Road bonus

### 6. Weather Bonus
- When a new game starts, the system retrieves the selected city's current weather conditions using the Open-Meteo Weather API
- The weather data is stored in the game and remains fixed throughout the game
- Each of the following weather categories doubles the production of one resource:
  - **Sunny (WMO codes 0–1):** Lumber ×2
  - **Cloudy (WMO codes 2–3):** Brick ×2
  - **Rainy (WMO codes 51–67, 80–82):** Grain ×2
  - **Snowy (WMO codes 71–77, 85–86):** Wool ×2
  - **Stormy (WMO codes 95–99):** Ore ×2
- **Fog (WMO codes 45, 48):** No resource production bonus
- Weather bonuses apply to all players when the corresponding resource-producing tiles are activated by the dice
- The selected city, weather condition, and resource production bonus are displayed in the Game Overview panel
- If the API request fails or the weather code is unclassified, the game continues with normal resource production
- Weather is retrieved again when a new game is started

### 7. Victory Conditions
- Each settlement is worth 1 victory point
- Each city is worth 2 victory points
- The player holding the Longest Road bonus receives 2 additional victory points
- The first player to reach 10 victory points wins the game
- The game ends once a winner is determined
- The Game Over screen displays the winner and the final victory points of all players
- The system records the winner's win in the persistent leaderboard
- Players can select "Back to Main Menu" to return to the start menu and begin a new game

### 8. Resource Shop
- Players can exchange resources through the Resource Shop at a fixed 4:1 exchange rate
- Only the current player can exchange resources
- Players must complete the initial placement phase and roll the dice before exchanging resources
- Players must exchange 4 resources of the same type for 1 resource of a different type
- Players cannot exchange resources if they have insufficient resources
- Players can perform multiple exchanges during their turn as long as they have sufficient resources
- Weather bonuses do not affect the resource exchange rate
- The resource inventory and Game Overview panel are updated immediately after each successful exchange
- Resource exchanges are not allowed after the game ends

---

## User Stories

### User Story 1
As a player, I want to place roads, settlements and cities so I can expand my civilization.

### User Story 2
As a player, I want to roll dice and receive resources based on the board so I can build more structures.

### User Story 3
As a player, I want to be able to start a game on the same device with 2-4 players and be able to play on the same board, switching turns.

### User Story 4
As a player, I want to select a city before starting the game so that its current real-world weather can influence resource production.

### User Story 5
As a player, I want to view each player's victory points and resources, whose turn it is, and the current weather conditions and resource bonuses so that I can monitor the progress of the game and make informed strategic decisions.

### User Story 6
As a player, I want to compete for the Longest Road and earn additional victory points so that I can gain a strategic advantage and increase my chances of winning.

### User Story 7
As a player, I want to win the game (stop the game) if someone reaches 10 points.

### User Story 8
As a player, I want the game board to be randomly generated at the start of each new game so that each game offers a new layout and strategy.

### User Story 9
As a player, I want the ability to check a leaderboard in which player names and their total games won are permanently tracked and stored.

### User Story 10
As a player, I want to exchange resources through a resource shop so that I can obtain the resources I need to build structures and expand my civilization.

---


## Use Cases

### Use Case 1
Primary actor: Player
Goal: Allows a player to build roads, settlements, and cities to expand their civilization and earn points
Preconditions:
- The player is in an active game
- It is their turn
- They have rolled the dice this turn
- Sufficient resources to build the selected structure

Main path:
1. The player clicks Build under the board and presses Build next to Road, Settlement or City in the Build menu, which shows each one's resource cost
2. The system checks that the game is in progress, the player has rolled the dice, and the player has enough resources
3. The system highlights every valid location: edges for a road, corners for a settlement, and the player's own settlements for a city. The Build menu stays open and says "Place the road on the valid highlighted locations." (or settlement, or city)
4. The player clicks a highlighted location
5. The system checks whether the selected location is valid according to the game rules
6. The system deducts the required resources from the player's inventory
7. The system places the structure on the board
8. The system updates the player's total points if applicable
9. The system updates the board to display the newly built structure

Alternate path:
2. If the player has not rolled the dice yet, the Build menu displays "Roll the dice before building." at the bottom and nothing is highlighted
2. If the player does not have enough resources, the Build menu displays an error message with the structure's cost and the player cannot build
4. While the player is placing a structure, Roll Dice, Shop, End Turn and the other Build buttons do nothing, and the Build menu says "Can not perform such action. Place the road on the valid highlighted locations." (or settlement, or city)
4. If the player clicks Cancel in the Build menu, the system leaves build mode without building anything and the Build menu stays open
4. If the player closes the Build menu, with its X or by clicking Build under the board again, the system also leaves build mode
5. If the selected location is invalid, the system displays an error message and allows the player to select another location
5. If the player attempts to build a city without an existing settlement at the selected location, the system rejects the action

Post conditions:
- The structure is successfully placed on the board
- The player's resources and points are updated accordingly

### Use Case 2
Primary actor: Player
Goal: Allows a player to roll the dice and collect resources from eligible hexes based on the dice result and their settlements or cities
Preconditions:
- The player is in an active game
- It is their turn
- The player has not already rolled during their current turn

Main path:
1. The player selects the Roll Dice button
2. The system generates a random result from rolling 2 six-sided dice
3. The system opens the Rolled Dice menu, which shows each die, the total value rolled, and every player in turn order
4. The system identifies all hexes with a matching number
5. The system checks which players have settlements or cities adjacent to those hexes
6. The system calculates the resources each eligible player should receive, applying the weather-based production bonus when applicable.
7. The system adds the resources to each player's inventory
8. The system shows the resources each player received in the Rolled Dice menu and updates the resource counts displayed on the screen
9. The system allows the active player to continue their turn

Alternate path:
4. If the dice result is 7, no resources are distributed.
5. If no players have settlements or cities adjacent to the matching hexes, no resources are distributed.

Post conditions:
- The dice result is displayed in the Rolled Dice menu until the turn ends
- All eligible players receive the appropriate resources
- Player inventories are updated

### Use Case 3
Primary actor: Player
Goal: Allows 2–4 players to play a game on the same device, sharing the same board and taking turns
Preconditions:
- The game has been launched

Main path:
1. The player clicks **Play** on the main menu
2. The system opens the **Game Setup** window, which cannot be resized
3. The system prompts the player to select the number of players (2–4)
4. The player selects the desired number of players
5. The system prompts each player to enter their name.
6. Each player enters their name and confirms their selection by clicking **Start Game** at the bottom of the Game Setup window
7. The system closes the Game Setup window and initializes a shared game board
8. The system establishes the initial placement order using a snake order (forward order followed by reverse order), and each player places one settlement and one adjacent road during each placement turn. After a player places their second settlement, the system gives them 1 resource for each resource tile adjacent to it (the desert gives nothing).
9. Once all players have placed two settlements and two roads, regular gameplay begins with Player 1, following the player order (P1 → P2 → P3 → P4, depending on the number of players).
10. The system displays the game board and indicates which player's turn it is
11. Players take turns interacting with the same board
12. After a player's turn ends, the system switches control to the next player

Alternate path:
2. If the player closes the Game Setup window without clicking Start Game, the system returns to the main menu and no game is started.
4. If the player selects fewer than 2 or more than 4 players, the system does not allow the selection.
6. If a player enters an empty or invalid name, the system prompts them to enter a valid name.
6. If two players enter the same name, the system prompts them to choose different names.
6. The name field does not accept more than 20 characters, spaces included. If a longer name still reaches the system, it prompts the player to enter a name of at most 20 characters.
6. If the system prompts for a valid name, the Game Setup window stays open so the names can be fixed.
11. If a player attempts to perform an action during another player's turn, the system prevents the action.
12. If the current player clicks **End Turn** while they can still afford a road, settlement or city and have a valid place for it, the system asks "You can still build. End your turn anyway?" before ending the turn.
    - 12a. If the player chooses **Yes**, the turn ends and the system switches control to the next player.
    - 12b. If the player chooses **No** or closes the question, nothing changes and the player continues their turn.

Post-conditions:
- A game with 2–4 players is successfully initialized
- All players share the same game board
- The system tracks whose turn it is and switches turns accordingly

### Use Case 4
Primary Actor: Player

Goal: Allows players to select a city before starting the game and use its current real-world weather conditions to determine resource production bonuses.

Preconditions:
- The game has been launched.
- Players are setting up a new game.

Main Path:
1. The system displays a predefined list of available cities.
2. The player selects a city from the list.
3. The player clicks the Start Game button.
4. The system retrieves the current weather information for the selected city.
5. The system determines the weather condition and the corresponding resource production bonus.
6. The system saves the weather information and resource production bonus for the game.
7. The game proceeds to the initial settlement and road placement phase.
8. The system displays the selected city, weather condition, and resource production bonus.

Alternate Paths:
- 3a. If the player has not selected a city, the system prompts the player to select one before starting the game.
- 4a. If the weather information cannot be retrieved, the system continues without a weather bonus and indicates that weather information is unavailable.
- 5a. If the weather condition has no associated resource production bonus, the system applies normal resource production.
- 5b. If the weather information cannot be classified, the system continues with normal resource production.

Postconditions:
- The selected city is recorded for display during the game.
- The weather condition and corresponding resource production bonus are determined if available.
- The weather condition and resource production bonus remain fixed throughout the game.
- The game proceeds to the initial placement phase, even if weather information is unavailable.

### Use Case 5
Primary Actor: Player

Goal: Allows players to view the current game status so that they can monitor the progress of the game and make informed strategic decisions.

Preconditions:
- A game has been successfully started.

Main Path:
1. The system displays the current game status throughout the game.
2. The system displays each player's name and current total victory points.
3. The system displays the quantity of each resource (Lumber, Brick, Wool, Grain, and Ore) in each player's inventory.
4. The system indicates whose turn it is.
5. The system displays the selected city, weather condition, and associated resource production bonus.
6. The system updates the displayed information after initial placement, resource production, building structures, successful resource exchanges, or ending a turn.
7. Above the board, the system shows three lines: **Current turn** (the player's name), **Next possible actions** (what the player can do now, in the order of the buttons, without checking their resources), and **Previous action** (the last thing that happened, such as "Ann rolled an 8.", "Ann built a road.", "Ann traded 4 Ore for 1 Wool." or "Ann ended their turn.", with a symbol beside each resource). After a roll, the line underneath says who received what, such as "Bob got 2 Lumber, Ann got 1 Grain."; only players who received something are named, and if nobody did, it says "No resources were distributed."

Alternate Paths:
- 5a. If weather information is unavailable or unclassified, the system indicates that the weather is unavailable and that no bonus applies.
- 5b. If the weather condition has no associated resource production bonus, the system displays the weather condition and indicates that no bonus applies.

Postconditions:
- Players can view each player's victory points and resource inventory.
- Players can identify whose turn it is, what they can do next and what the last player did.
- The selected city, weather condition, and resource production bonus are displayed.
- The displayed information reflects the current game state.

### Use Case 6
Primary Actor: Player

Goal: Allows players to compete for the Longest Road and earn 2 additional victory points by holding the longest continuous road of at least 5 segments.

Preconditions:
- A game is in progress.
- It is the player's turn.

Main Path:
1. The player successfully builds a road, settlement, or city following Use Case 1.
2. The system determines the longest continuous road of each player.
3. The system compares the road lengths of all players.
4. The system determines the eligible Longest Road holder based on the minimum requirement of 5 road segments.
5. The system removes the 2 additional victory points from the previous holder, if any.
6. The system awards 2 additional victory points to the new holder.
7. The system checks whether the victory condition has been met using the updated victory points.
8. The system displays the current Longest Road holder, their road length, and the associated victory point bonus.
9. The system displays the updated total victory points of each player.

Alternate Paths:
- 4a. If no player has a continuous road of at least 5 segments, no player receives the title, and any existing Longest Road bonus is removed.
- 4b. If multiple players tie for the longest qualifying road and the current holder is among them, the current holder retains the title and the 2 additional victory points.
- 4c. If multiple players tie for the longest qualifying road and none of them is the current holder, the title remains unassigned or is removed from the previous holder.
- 5a. If the current holder remains the eligible Longest Road holder, their existing bonus is retained without awarding additional victory points.
- 8a. If there is no Longest Road holder, the system displays that the title is unassigned and that no victory point bonus applies.

Postconditions:
- The Longest Road holder is correctly determined.
- The 2 additional victory points are assigned, retained, transferred, or removed according to the game rules.
- The displayed Longest Road information and player victory points reflect the current game state.
- The victory condition is evaluated using the updated victory points.

### Use Case 7
Primary Actor: Player
Goal: End the game immediately when a player reaches 10 victory points and declare that player the winner
Preconditions:
- The player is in an active game
- The player performs an action that modifies their victory points

Main path:
1. A player completes an action that increases their total victory points (e.g., building a settlement/city or securing Longest Road)
2. The system recalculates the player's total victory points
3. The system checks whether the player's total victory points have reached or exceeded the winning threshold of 10 points
4. The system triggers the game-over sequence and stops further gameplay actions
5. The system displays a victory screen naming the winning player and showing final player scores and statistics
6. The system offers a **Back to Main Menu** option, which clears the finished game so a new one can be set up

Alternate path:
3. If the player's point total is less than 10 points, the game continues normally and turn control passes to the next phase or player

Post conditions:
- The game state changes from active to completed
- Gameplay interactions are disabled
- Winning player and final standing are displayed on screen
- The **Back to Main Menu** option is displayed

### Use Case 8
Primary actor: Player
Goal: Allows the system to generate a new randomized game board at the start of each new game
Preconditions:
- Players have completed the setup phase (entered names and selected a city)

Main path:
1. The player clicks **Start Game** after setup
2. The system initializes the fixed standard terrain pool (4 forest, 3 hills, 4 fields, 4 pasture, 3 mountains, 1 desert) and standard number tokens (2, 3, 3, 4, 4, 5, 5, 6, 6, 8, 8, 9, 9, 10, 10, 11, 11, 12, and 0 for the desert)
3. The system places the desert on the centre tile (tile 9) and shuffles the other 18 terrains onto the remaining tiles
4. The system shuffles the number tokens onto the 18 resource tiles, reshuffling until no 6 or 8 is next to another 6 or 8
5. The system assigns sequential IDs from 0 through 18, instantiates 19 Tile objects, and populates the board's 54 vertices and 72 edges while wiring up full geometric adjacencies
6. The system stores the generated board, and the new game is started on that board
7. The game renders the complete randomized board layout on the screen

Alternate path:
1. If a game is already in progress, the system does not change the board and displays "A game is already in progress, so the board cannot be changed."
6. If no board has been generated, the system creates a random board when the game starts

Post conditions:
- A new, randomized game board (Board) containing all 19 tiles, vertices, and edges is generated and locked in for the match
- The game state successfully transitions to the initial setup phase

### Use Case 9
Primary actor: System (recording a win), Player (viewing the leaderboard)
Goal: Automatically records and permanently saves game win statistics (player name and total wins) to a persistent file after a game concludes, and lets a player view a leaderboard built from them
Preconditions:
- Recording: a game has reached its winning condition (a player reached 10 victory points)
- Viewing: the player is on the start menu

Main path (recording a win):
1. The system detects the game-over event and retrieves the winning player's name
2. The system opens the local persistent storage file (`data/game_stats.json`)
3. The system reads the existing win history data from the file
4. The system updates the winning player's record by incrementing their total win count by 1 (or adds a new entry with 1 win if the player has no previous wins). Names are matched ignoring letter case and surrounding whitespace, and the spelling first recorded is kept
5. The system writes the updated win records to a temporary file and then replaces the JSON file with it, so a failed write never damages the stored records
6. The system logs the result. Nothing is shown on screen, the win is recorded before any victory screen is shown, and a failure to record never stops the game

Alternate path (recording a win):
2. If the storage file (or its `data` folder) does not exist, the system automatically creates a new JSON file with the initial win record structure
3. If the stored data cannot be understood (invalid JSON, wrong structure, a negative win count, or the same player twice), the system moves the file to `game_stats.json.bak`, replacing any earlier backup, and records the win in a new file
5. If the file write operation fails due to system permissions or I/O errors, the system does not retry; the previously stored records stay unchanged, the error is logged and the game continues

Main path (viewing the leaderboard):
1. The player clicks **Leaderboard** on the start menu
2. The system reads the win records from the storage file without changing it
3. The system sorts the players by total wins, highest first, with ties ordered by name (ignoring letter case), and ranks them so that players with the same number of wins share a rank (for example 1, 2, 2, 4)
4. The system opens a dialog listing the rank, name and total wins of every player, scrolling when the list is longer than the dialog

Alternate path (viewing the leaderboard):
2. If nothing has been recorded yet, the dialog shows "No records yet."
2. If the file cannot be read or is corrupted, the dialog shows a short error message instead of the list, the details are logged, and the file is left untouched

Post conditions:
- The winning player's name and updated total win count are permanently saved to a file on the system
- The stored win data persists across application restarts
- Unreadable stored data is set aside as a backup instead of being lost
- Viewing the leaderboard never changes the stored data


### Use Case 10
Primary actor: Player

Goal: Exchange surplus resources for another resource through the Resource Shop.

Preconditions:
- A game is in progress
- The initial placement phase has been completed
- The player is the current player
- The player has rolled the dice during the current turn

Main path:
1. The player clicks the **Shop** button
2. The system opens the Resource Shop dialog and displays the current player's resource inventory
3. The player selects the resource they want to give
4. The player selects a different resource they want to receive
5. The player clicks **Exchange Resources**
6. The system validates the selected resources and checks whether the player has sufficient resources
7. The system deducts 4 units of the offered resource and adds 1 unit of the requested resource
8. The system displays a success message and updates the resource inventory in both the Resource Shop and the Game Overview panel
9. The player can perform another exchange or close the Resource Shop

Alternate path:
- 6a. If no game is in progress or the game has ended, the system displays an error message
- 6b. If the initial placement phase has not been completed, the system displays an error message
- 6c. If the player has not rolled the dice during the current turn, the system displays an error message
- 6d. If either resource has not been selected, the system displays an error message
- 6e. If the selected resources are of the same type, the system displays an error message
- 6f. If the player has fewer than 4 units of the offered resource, the system displays an error message
- In all unsuccessful exchanges, the players' resource inventories remain unchanged

Post conditions:
- The current player's resource inventory is updated after a successful exchange
- The resource inventories of other players remain unchanged
- The Resource Shop and Game Overview panel reflect the updated resource inventory
- The current player retains control of the turn

---

## Minimal Viable Product (MVP)

| Team Member | MVP Use Case |
|-------------|--------------|
| Alison Cai | Use Case 1, 8 |
| Taito Sugiyama | Use Case 2, 9 |
| James Wong | Use Case 3, 7 |
| Chuqian Xiao | Use Case 4, 5, 6, 10  |

---

## Entities

### Entity 1: Game
**Instance variables**
- Board board
- List<Player> players
- Player currentPlayer
- GamePhase phase
- WeatherData weather
- int currentPlayerIndex
- Dice dice
- boolean hasRolled
- SetupStep setupStep
- int setupIndex
- Vertex lastPlacedSettlement
- Player longestRoadHolder

**Methods**
- Game(Board board, List<Player> players, WeatherData weather, Dice dice) (starts in the SETUP phase; throws for fewer than 2 or more than 4 players, a null player, or the same player listed twice. Player names are validated by the StartGame use case, not here)
- startGame() (enters the setup phase, same as startSetupPhase(); throws `IllegalStateException` once setup has begun)
- startSetupPhase() (puts the game at the start of setup, with Player 1 to place a settlement)
- getSetupOrder() (the player of each placement turn in snake order, for example P1 P2 P2 P1)
- setLastPlacedSettlement(Vertex vertex) (records the settlement just placed during setup; the vertex must hold the current player's building)
- advanceSetup() (after a settlement, SETTLEMENT becomes ROAD; after a road, the next placement turn starts, or regular play begins with Player 1 after the last one. Throws if no settlement was recorded or the game is not in setup)
- canRoll() (true only in the PLAYING phase and before the current player has rolled)
- markRolled() (throws if canRoll() is false)
- endTurn() (passes the turn to the next player; the current player must have rolled, otherwise it throws)
- getPlayers() (unmodifiable)
- getCurrentPlayer() (derived from currentPlayerIndex; during setup it is the player whose placement turn it is)
- checkVictory() (returns true and ends the game, setting phase GAME_OVER and the winner, if a player has 10 or more points. The current player is checked first, then the others in turn order. Does nothing during setup)
- getWinner() (null until the game is over)
- updateLongestRoadHolder() (recalculates Longest Road with `LongestRoadCalculator`, moves the `hasLongestRoad` flag between players and returns the holder or null. Call it after a new road, or a settlement or city that may break an opponent's road, then call checkVictory())
- getBoard(), getWeather(), getDice(), getPhase(), getCurrentPlayerIndex(), hasRolled(), getSetupStep() (null once setup is over), getSetupIndex() (placement turns completed), getLastPlacedSettlement(), getLongestRoadHolder()

Constants: `Game.MIN_PLAYERS` (2), `Game.MAX_PLAYERS` (4), `Game.WINNING_POINTS` (10).

Turn flow during setup: place the settlement with `Board.placeBuilding`, call `setLastPlacedSettlement`, call `advanceSetup()`, then check the road with `Board.isValidRoadLocation(edge, player, game.getLastPlacedSettlement())`, place it with `Board.placeRoad`, and call `advanceSetup()` again. `Game` and `Board` do not give any resources for setup placements: the place-initial use case gives a player 1 resource per adjacent resource tile (using `Board.getTilesAdjacentTo` and `Tile.getResourceType()`, skipping the desert) after their second settlement, which is a placement turn with `getSetupIndex()` at or above the number of players. `Game` does not roll the dice: the roll-dice use case calls `getDice().roll()`, then `markRolled()`.

### Entity 2: Board
**Instance variables**
- List<Tile> tiles
- List<Vertex> vertices
- List<Edge> edges

**Methods**
- Board(List<Tile> tiles, List<Vertex> vertices, List<Edge> edges) (normally built by `BoardFactory`)
- getTiles(), getVertices(), getEdges() (unmodifiable lists)
- getTile(int tileId) (throws `IllegalArgumentException` for an unknown id)
- getVertex(int vertexId) (same)
- getEdge(int edgeId) (same)
- getMatchingTiles(int diceTotal) (tiles whose token equals the total; 7 matches none, and the desert never matches)
- getTilesAdjacentTo(Vertex vertex) (the 1 to 3 tiles that have the vertex as a corner)
- isValidSettlementLocation(Vertex vertex, Player player, boolean isSetup) (the vertex must be on this board, empty, and have no occupied neighbour, so settlements and cities stay at least 2 edges apart whoever owns them; outside setup it must also touch one of the player's roads)
- isValidRoadLocation(Edge edge, Player player, Vertex setupAnchor) (setupAnchor is the settlement just placed during setup; null otherwise. The edge must be on this board and empty. In setup it must touch the anchor. Otherwise it must connect to the player's own building or road, and an opponent's settlement or city blocks the connection through that vertex)
- placeBuilding(Vertex vertex, Building building) (places a settlement and adds it to the owner's buildings; rejects a City, an occupied vertex, a mismatched location and a vertex from another board)
- upgradeToCity(Vertex vertex, City city) (replaces the city owner's own settlement with the city, on the vertex and in the owner's buildings; rejects an empty vertex, an existing city, another player's settlement and a mismatched location)
- placeRoad(Edge edge, Road road) (places a road and adds it to the owner's roads; rejects an occupied edge, a mismatched location and an edge from another board)

The `place...` and `upgradeToCity` methods update both the board and the owner's `Player`, so callers must not also call `Player.addBuilding`, `removeBuilding` or `addRoad`, or the points and roads would be counted twice. They only check that the placement is consistent (they throw `IllegalArgumentException` otherwise), not the game rules, so call the `isValid...` methods first. Resource costs and turn checks are the use case's job.

### Entity 3: Tile
**Instance variables**
- int id
- TerrainType terrain
- ResourceType resource (null for the desert)
- int numberToken (none for the desert)
- List<Vertex> vertices
- List<Edge> edges

**Methods**
- Tile(int id, TerrainType terrain, int numberToken) (the resource is derived from the terrain; the token must be 2-12 except 7, or `Tile.NO_TOKEN` (0) for the desert; invalid combinations throw `IllegalArgumentException`)
- resourceFor(TerrainType terrain) (static: FOREST→LUMBER, HILLS→BRICK, FIELDS→GRAIN, PASTURE→WOOL, MOUNTAINS→ORE, DESERT→null)
- getId()
- getTerrain()
- getResourceType()
- getNumberToken() (`Tile.NO_TOKEN` for the desert)
- hasNumberToken()
- getVertices() (unmodifiable view, the 6 corners in order)
- getEdges() (unmodifiable view, the 6 sides; edge i joins corners i and i+1)

### Entity 4: Vertex
**Instance variables**
- int id
- List<Edge> edges
- Building building

**Methods**
- getId()
- isOccupied()
- getBuilding()
- setBuilding(Building building)
- getAdjacentVertices() (the vertices one edge away)
- getAdjacentEdges()

Edges are added to a vertex only by constructing an `Edge`, which registers itself with both of its vertices.

### Entity 5: Edge
**Instance variables**
- int id
- Vertex vertex1
- Vertex vertex2
- Road road

**Methods**
- getId()
- getVertex1()
- getVertex2()
- getOtherVertex(Vertex vertex) (the endpoint that is not the given vertex; throws if the vertex is not on this edge)
- isOccupied()
- getRoad()
- setRoad(Road road)
- getAdjacentEdges() (edges sharing a vertex with this one, not including itself)

The constructor `Edge(int id, Vertex vertex1, Vertex vertex2)` registers the edge with both vertices and rejects null or identical vertices.

### Entity 6: Player
**Instance variables**
- String name
- ResourceHand resources
- List<Building> buildings
- List<Road> roads
- boolean hasLongestRoad

**Methods**
- getName()
- addBuilding(Building building) (only updates the player's list. Do not call it directly when placing: `Board.placeBuilding` and `Board.upgradeToCity` already do)
- removeBuilding(Building building)
- addRoad(Road road) (only updates the player's list. Do not call it directly when placing: `Board.placeRoad` already does)
- getResources()
- getBuildings() (unmodifiable view)
- getRoads() (unmodifiable view)
- hasLongestRoad()
- setHasLongestRoad(boolean value)
- getVictoryPoints() (computed: sum of building points, plus 2 if hasLongestRoad)

### Entity 7: ResourceHand
**Instance variables**
- Map<ResourceType, Integer> resources

**Methods**
- addResource(ResourceType type, int amount)
- removeResource(ResourceType type, int amount)
- getResourceCount(ResourceType type)
- canAfford(Map<ResourceType, Integer> cost)
- spendResources(Map<ResourceType, Integer> cost) (throws and changes nothing if the hand cannot afford it)
- getTotalResources()

Negative amounts, and removing more than the hand holds, throw `IllegalArgumentException`.

### Entity 8: Building (abstract class)
**Instance variables**
- Player owner
- Vertex location

**Methods**
- getOwner()
- getLocation()
- getVictoryPoints() (abstract)

The constructor is `protected` and rejects a null owner or location. `Settlement(Player owner, Vertex location)` and `City(Player owner, Vertex location)` are the public constructors.

### Entity 9: Settlement (extends Building)
**Instance variables**
- No additional instance variables.

**Methods**
- getVictoryPoints()

### Entity 10: City (extends Building)
**Instance variables**
- No additional instance variables.

**Methods**
- getVictoryPoints()

### Entity 11: Road
**Instance variables**
- Player owner
- Edge location

**Methods**
- Road(Player owner, Edge location) (rejects null arguments)
- getOwner()
- getLocation()

### Supporting entity and value objects

### Entity 12: WeatherData
**Instance variables**
- WeatherType condition
- ResourceType bonusResource
- int multiplier

**Methods**
- fromWmoCode(int code) (static; classifies the weather code and determines the corresponding resource production bonus)
- none() (static; returns weather data with no classified condition, no bonus resource, and a multiplier of 1)
- getCondition() (returns the weather condition, or null if unclassified)
- getBonusResource() (returns the resource receiving the weather bonus, or null if no bonus applies)
- getMultiplier() (returns 2 if a weather bonus applies, otherwise 1)
- hasBonus() (returns whether a resource receives a weather bonus)

WeatherData is immutable and remains unchanged throughout the game. Fog has no resource production bonus. If the weather API request fails or the weather code is unclassified, normal resource production applies.

### Entity 13: Dice
**Instance variables**
- int die1
- int die2
- Random random

**Methods**
- Dice(Random random) (a seeded Random can be passed in for testing)
- roll() (returns void; read the result with getDie1(), getDie2() and getTotal(). The dice read 0 before the first roll)
- getDie1()
- getDie2()
- getTotal()

### Entity 14: CityLocation
**Instance variables**
- String name
- double latitude
- double longitude

**Methods**
- CityLocation(String name, double latitude, double longitude) (validates the city name and geographic coordinates)
- defaults() (static; returns an unmodifiable list of six predefined cities: Toronto, London, Tokyo, New York, Paris, and Sydney)
- getName() (returns the city name)
- getLatitude() (returns the latitude of the city)
- getLongitude() (returns the longitude of the city)

CityLocation is an immutable entity representing a geographic location used for weather selection. The latitude must be between -90 and 90, and the longitude must be between -180 and 180. Invalid city names or coordinates result in an IllegalArgumentException.

### Entity 15: BoardFactory
**Instance variables**
- No instance variables

**Methods**
- createStandardBoard(Random random) (static; a random board: desert in the centre, other terrain and number tokens shuffled, no other rule. Same as createBoard(new RandomLayoutStrategy(), random))
- createBoard(BoardLayoutStrategy strategy, Random random) (static; asks the strategy for a BoardLayout, then builds it)
- createBoard(BoardLayout layout) (static; creates the 19 tiles, 54 vertices and 72 edges, wires up adjacency, and gives tile i the terrain and token at position i of the layout; throws IllegalArgumentException if the layout does not have 19 tiles)

BoardFactory only builds the geometry. What goes on each tile is decided by a BoardLayoutStrategy. Tiles are created in HexCoordinate.standardBoard() order, so tile 9 is the centre. Ids are sequential from 0. The same seeded Random always gives the same board. The game itself uses BalancedLayoutStrategy (set in AppBuilder).

### Entity 16: BuildCost
**Instance variables**
- No instance variables

**Methods**
- of(StructureType type) (static; returns the unmodifiable Map<ResourceType, Integer> cost)

BuildCost and ProductionCalculator only have static methods and cannot be instantiated.

### Entity 17: HexCoordinate
**Instance variables**
- int q
- int r

**Methods**
- HexCoordinate(int q, int r) (axial coordinates; (0, 0) is the centre of the board)
- standardBoard() (static; the 19 coordinates of the standard board in tile-id order, row by row from r = -2 to 2)
- ofStandardTile(int tileId) (static; the coordinate of a tile; throws IllegalArgumentException for an unknown id)
- neighbours() (the 6 coordinates touching this one, some may be off the board)
- isAdjacentTo(HexCoordinate other) (true if the two hexes share a side)
- distanceTo(HexCoordinate other) (number of steps between the two hexes)
- q(), r()

Constants: HexCoordinate.STANDARD_RADIUS (2), HexCoordinate.CENTRE_TILE_ID (9, the desert's tile).

### Entity 18: BoardLayout
**Instance variables**
- List<TerrainType> terrains
- List<Integer> numberTokens

**Methods**
- BoardLayout(List<TerrainType> terrains, List<Integer> numberTokens) (one terrain and one token per tile, in tile-id order; Tile.NO_TOKEN for the desert only. Throws IllegalArgumentException if the lists differ in size or a token does not match its terrain)
- assignTokens(List<TerrainType> terrains, List<Integer> tokensForResourceTiles) (static; gives the tokens, in order, to every non-desert tile)
- size()
- terrainAt(int tileId)
- numberTokenAt(int tileId)
- getTerrains(), getNumberTokens() (unmodifiable lists)

### Entity 19: StandardPieces
**Instance variables**
- No instance variables

**Methods**
- terrainPool() (static; 4 forest, 3 hills, 4 fields, 4 pasture, 3 mountains, 1 desert)
- resourceTerrainPool() (static; the terrain pool without the desert, 18 hexes)
- shuffledTerrainsWithDesertInCentre(Random random) (static; all 19 terrains in tile-id order, the 18 resource hexes shuffled and the desert on HexCoordinate.CENTRE_TILE_ID)
- tokenPool() (static; 2, 3, 3, 4, 4, 5, 5, 6, 6, 8, 8, 9, 9, 10, 10, 11, 11, 12)

Each method returns a new list, so callers can shuffle it.


### Domain services
These hold game rules that do not belong to a single entity. They have no state.

### Service 1: ProductionCalculator
**Methods**
- distribute(Board board, int diceTotal, WeatherData weather) (static; returns the resources each player receives; settlement x1, city x2, weather multiplier on the bonus resource)

`distribute` returns an unmodifiable `Map<Player, Map<ResourceType, Integer>>`. Players who receive nothing are not in the map, and a total of 7, no matching tile, or no adjacent building gives an empty map. The weather multiplier applies only to the bonus resource and only for tiles that were rolled. It does not change any player's hand: the roll-dice use case adds the result to each player's `ResourceHand`.

### Service 2: LongestRoadCalculator
**Instance variables**
- No instance variables

**Methods**
- longestRoadOf(Player player, Board board) (static; returns the length of a player's longest continuous road without counting any road segment twice)
- findHolder(List<Player> players, Board board, Player currentHolder) (static; determines the eligible Longest Road holder, or null if no player qualifies or a tie is unresolved)

Constant: `LongestRoadCalculator.MIN_ROAD_LENGTH` (5).

A continuous road cannot pass through a vertex occupied by another player's settlement or city, but it may start or end at that vertex. A player's own buildings do not interrupt their road.

`findHolder` rules:
- A player must have a continuous road of at least 5 segments to qualify.
- The current holder retains the title if tied for the longest qualifying road.
- If another player has a uniquely longest qualifying road, the title transfers to that player.
- If multiple players tie for the longest qualifying road and none of them is the current holder, the title is unassigned.
- If no player qualifies, the title is unassigned.

Both methods perform calculations without modifying the game state. The Game entity updates the Longest Road holder and the corresponding player bonuses based on the calculation results.

### Board generation strategies (Strategy pattern)

### Interface: BoardLayoutStrategy
**Methods**
- createLayout(Random random) (returns a BoardLayout for the 19 tiles; must use only the given Random, so the same seed gives the same layout)

### Strategy 1: RandomLayoutStrategy (implements BoardLayoutStrategy)
**Methods**
- createLayout(Random random) (desert in the centre, other terrain shuffled, tokens shuffled; nothing else is checked, so 6 and 8 may touch)

### Strategy 2: BalancedLayoutStrategy (implements BoardLayoutStrategy)
**Methods**
- createLayout(Random random) (desert in the centre, other terrain shuffled once, then tokens reshuffled until no 6 or 8 is next to another 6 or 8)
- hasAdjacentRedNumbers(BoardLayout layout) (static; true if two neighbouring tiles both have a 6 or an 8)
- isRed(int token) (static; true for 6 and 8)

**Enumerations**

These are supporting types rather than regular entity.
- **Enum:**    Values
- **GamePhase:**    SETUP, PLAYING, GAME_OVER
- **SetupStep:**    SETTLEMENT, ROAD
- **StructureType:**    ROAD, SETTLEMENT, CITY
- **ResourceType:**    LUMBER, BRICK, GRAIN, WOOL, ORE
- **TerrainType:**    FOREST, HILLS, FIELDS, PASTURE, MOUNTAINS, DESERT
- **WeatherType:**    SUNNY, CLOUDY, RAINY, SNOWY, STORMY, FOG

---

## API Usage

**API Name:** Open-Meteo Weather API

**Documentation:** https://open-meteo.com/en/docs

**API Endpoint:** https://api.open-meteo.com/v1/forecast

**How it is used in the program:**

Our game uses the Open-Meteo Weather API to retrieve current real-world weather conditions and incorporate them into resource production.

- The game provides six predefined cities (Toronto, London, Tokyo, New York, Paris, and Sydney) for players to choose from
- Each city has predefined coordinates (latitude and longitude), which are used to request its current weather conditions from the API
- The program sends an HTTP GET request and retrieves the current weather code from the JSON response
- The API is called once when a new game starts, and the retrieved weather data remains fixed throughout the game
- The program classifies the returned WMO weather code according to the following weather bonus rules:
  - **Sunny (WMO codes 0–1):** Lumber production ×2
  - **Cloudy (WMO codes 2–3):** Brick production ×2
  - **Rainy (WMO codes 51–67, 80–82):** Grain production ×2
  - **Snowy (WMO codes 71–77, 85–86):** Wool production ×2
  - **Stormy (WMO codes 95–99):** Ore production ×2
  - **Fog (WMO codes 45, 48):** No resource production bonus
- Weather bonuses apply to both settlements and cities
- The selected city, weather condition, and associated resource production bonus are displayed in the Game Overview panel
- If the API request fails, times out, or returns invalid weather data, the game continues with normal resource production
- Unclassified weather codes do not provide any resource production bonus

**API Status:**

The Open-Meteo Weather API has been successfully called and integrated into the game. The retrieved weather data is used to determine resource production bonuses and is displayed during gameplay.

**API Testing:**

The weather API integration is tested using a local HTTP server to verify successful requests, JSON response parsing, invalid responses, and network failure handling. The weather use case is also tested to ensure that unavailable weather information does not prevent players from starting a game.

---

## Design Diagrams

### UML Class Diagram


### Sequence Diagrams

---


## How to Run

### Requirements

- Java Development Kit (JDK 26)
- IntelliJ IDEA
- Maven (bundled with IntelliJ IDEA)
- Internet connection (for downloading Maven dependencies and retrieving real-world weather data; gameplay can continue without weather data)

### Running the Game

1. Open the GitHub repository and click the green **Code** button
2. Select **HTTPS** and copy the repository URL
3. Open IntelliJ IDEA and select **Clone Repository**
4. Paste the copied URL into the **URL** field, choose a local directory, and click **Clone**
5. Wait for IntelliJ IDEA to open the project and load the Maven dependencies
6. Go to **File → Project Structure → Project** and make sure the Project SDK is set to **JDK 26**
7. Open `src/main/java`
8. Run the `main()` method to launch the game in a Java Swing window

### Starting a Game

The program opens on the main menu, with **Play**, **Rules** and **Leaderboard** stacked in the middle of the screen.

1. Click **Play** to open the **Game Setup** window (it cannot be resized and closes by itself once the game starts)
2. Select the number of players (2–4)
3. Enter a unique name for each player
4. Select a city from the predefined list (Toronto, London, Tokyo, New York, Paris, or Sydney)
5. Click **Start Game** at the bottom of the window
6. The system retrieves the weather information, determines the corresponding resource production bonus, and generates a new game board
7. Players take turns placing their initial settlements and roads: click a corner of the board to place a settlement, then click an edge next to it to place a road. The places where the next piece can go are highlighted
8. Once all players have placed two settlements and two roads, regular gameplay begins

### Playing the Game

1. Click **Roll Dice** at the beginning of your turn. The Rolled Dice menu opens and shows both dice, the total, and what every player received. It can be moved or closed, and it is cleared when the turn ends
2. Receive resources based on the dice result and the weather-based production bonus
3. Click **Shop** to exchange resources if needed
4. Build roads, settlements, or cities if you have sufficient resources: click **Build** under the board, press **Build** next to **Road**, **Settlement** or **City**, then click one of the highlighted locations. The Build menu stays open and can be moved out of the way. Until the structure is placed, Roll Dice, Shop and End Turn do nothing. To stop placing it, click **Cancel** in the Build menu or close the menu
5. View each player's victory points, resource inventory, the current player, the selected city, weather condition, and resource production bonus in the Game Overview panel. The three lines above the board show whose turn it is, what they can do next and what the last player did. A long name makes the turn line's font smaller so it never runs into the Game Overview, and a long previous action wraps onto another line. Each player has a number, shown beside their name and on their roads, settlements and cities, so you can tell players apart without relying on colour
6. View the current Longest Road holder, their road length, and the associated victory point bonus
7. Click **End Turn** to pass the turn to the next player. If you can still build something, the game asks "You can still build. End your turn anyway?" first; choose **No** to keep playing. The Rolled Dice menu is cleared for the next player's roll
8. The first player to reach 10 victory points wins the game

### Keyboard Shortcuts

On the game screen, these keys press the buttons under the board. The letter is underlined on each button.

| Key | Button |
|---|---|
| **R** | Roll Dice |
| **B** | Build (opens or closes the Build menu) |
| **S** | Shop |
| **E** | End Turn |

The shortcuts work while the game window is selected. If another window such as the Build menu is selected, click the game window first. Pieces are still placed on the board with the mouse.

### Using the Resource Shop

1. Roll the dice during your turn
2. Click **Shop** to open the Resource Shop dialog
3. View your current resource inventory
4. Select the resource you want to give
5. Select a different resource you want to receive
6. Click **Exchange Resources** to exchange 4 units of the offered resource for 1 unit of the requested resource
7. View the updated resource inventory in both the Resource Shop and the Game Overview panel
8. Perform additional exchanges if needed and if you have sufficient resources
9. Close the dialog to return to the game

Only the current player can exchange resources. Resource exchanges are not allowed during the initial placement phase, before rolling the dice, or after the game ends.

### Ending and Restarting the Game

1. Once a player wins, the Game Over screen displays the winner and the final victory points of all players
2. Click **Back to Main Menu** to return to the start menu
3. Set up a new game by selecting the number of players, entering player names, and selecting a city

### Quitting the Program

1. Click **Quit** in the top-right corner (shown on every screen), or close the window with its X button. Both work the same way
2. During a game, confirm with **Yes** when asked "A game is in progress. Quit anyway?", or choose **No** to keep playing
3. On the main menu and the Game Over screen, the program closes straight away

### Reading the Rules

1. Click **Rules** on the main menu
2. Scroll through the game rules, written for players who have never played Catan: the goal, the board, setup, a turn, building costs, the weather bonus, the Resource Shop, Longest Road and winning
3. Click **Close** to return to the main menu

### Viewing the Leaderboard

1. Click **Leaderboard** on the main menu
2. View the recorded player names and their total number of wins

### Weather API

An internet connection is required to retrieve real-world weather data when starting a new game. However, if the API request fails, returns invalid weather data, or the weather condition does not have an assigned bonus, the game continues with normal resource production.

---

## Interface Adapter Package Structure

Controllers and presenters are grouped by use case under `src/main/java/interface_adapter/`, matching the corresponding packages in `use_case/`. Use-case-specific view models live with their related adapters. Shared board display components are in `interface_adapter.boardstate`, and common presentation utilities and view models are in `interface_adapter.shared`. The test tree follows the same structure for use-case-specific tests; tests that cover multiple adapters are grouped in `interface_adapter.integration`.

This organization follows the package-by-use-case layout illustrated in the [CAVE documentation](https://ca-visualizer-for-education.github.io/Clean-Architecture-Visualizer/users/intro/#cave-usecase-usecasename), while retaining shared components rather than duplicating them.

## Code Style

The code follows the Google Java Style Guide and is checked with Checkstyle 10.26.1. The configuration is in `checkstyle/google_checks.xml`.

The package naming rule has been customized to allow package names both with and without underscores for compatibility with the Clean Architecture Visualizer for Education (CAVE). This customization follows the instructor's clarification on Piazza (#263 and #268). All other Checkstyle rules remain unchanged.

### Checking Code Style in IntelliJ IDEA

Install the **CheckStyle-IDEA** plugin, select version 10.26.1, add `checkstyle/google_checks.xml` as a configuration in **Settings → Tools → Checkstyle**, and run **Check Project** from the **CheckStyle** tab. Ensure that both production and test code are included in the scan scope.

### Checking Code Style in the Terminal

The default Maven Checkstyle plugin uses an older Checkstyle version that may not be compatible with our configuration. To ensure consistent results, use Checkstyle 10.26.1 directly.

Download Checkstyle 10.26.1:

```bash
curl -fL https://github.com/checkstyle/checkstyle/releases/download/checkstyle-10.26.1/checkstyle-10.26.1-all.jar -o /tmp/checkstyle.jar
```

From the project root, check both production and test code:

```bash
java -jar /tmp/checkstyle.jar -c checkstyle/google_checks.xml src/main/java src/test/java
```

### Code Formatting

Code is formatted with [google-java-format](https://github.com/google/google-java-format), which fixes indentation, line length and import order to match the Checkstyle rules. Use a recent version: 1.37.0 works on JDK 26, while 1.25 and older do not. In IntelliJ IDEA, the **google-java-format** plugin can format on save.
## Testing

- `mvn test` runs all the unit tests (JUnit 5). Each class has a test class in the same package under `src/test/java`.
- Use case interactors are tested with fake repositories and gateways, never the real file storage or weather API.
- Swing tests drive the real components without showing a window. Shared helpers such as `SwingTestSupport.find` and `flush` are in `src/test/java`.
- To see test coverage, run:

  ```
  mvn clean org.jacoco:jacoco-maven-plugin:0.8.16:prepare-agent test org.jacoco:jacoco-maven-plugin:0.8.16:report
  ```

  Then open `target/site/jacoco/index.html`.

## Credits

- Start menu background art by sergsev ([u/sergsev](https://www.reddit.com/user/sergsev/) on Reddit). The image is in `src/main/resources/images/`, and the start menu credits the artist in its bottom right corner.


---
