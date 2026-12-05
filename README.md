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

Our game also incorporates real-world weather conditions to influence resource production. Players can exchange resources, consult the game overview, compete for the Longest Road bonus, and compare persistent win totals on the leaderboard. The main menu provides an integrated game-rules guide, and the application offers a quit confirmation during gameplay.

---

## Game Rules

### 1. Game Setup
- The game supports 2–4 players playing locally on the same device
- Each player enters a nonblank, unique name before starting the game. The setup form limits input to 20 characters, including spaces. Leading and trailing spaces are removed, and names are compared without regard to case
- Players select a city from six predefined locations: Toronto, London, Tokyo, New York, Paris, and Sydney
- A new board is randomly generated for each game. The desert is placed in the centre, while the other 18 resource hexes and number tokens are shuffled. In the normal game setup, the balanced layout ensures that red numbers (6 and 8) are never placed on neighbouring hexes.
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

### User Story 1 — Build Structures
As a player, I want to build roads, settlements, and cities so that I can expand my civilization and earn victory points.

### User Story 2 — Roll Dice
As a player, I want to roll the dice and collect the resources produced by the board so that I can build more structures.

### User Story 3 — Play a Local Multiplayer Game
As a player, I want to play a shared game with 2–4 players taking turns on the same device so that I can compete with my friends locally.

### User Story 4 — Select a City for Weather
As a player, I want to choose a city before starting a game so that its current real-world weather can influence my resource production strategy.

### User Story 5 — View Game Status
As a player, I want to view the current game status so that I can make informed strategic decisions.

### User Story 6 — Earn the Longest Road Bonus
As a player, I want to compete for the Longest Road bonus so that I can earn additional victory points and improve my chances of winning.

### User Story 7 — Win and Restart the Game
As a player, I want the game to recognize the winner when the winning score is reached so that the match has a clear conclusion and we can play another game afterwards.

### User Story 8 — Generate a Randomized Board
As a player, I want to play on a newly randomized board each game so that different layouts encourage different strategies.

### User Story 9 — Track Wins and View the Leaderboard
As a player, I want to view a leaderboard that retains players' win totals across games so that I can compare our performance over time.

### User Story 10 — Exchange Resources
As a player, I want to exchange surplus resources for another resource so that I can obtain the resources needed to build structures.

### User Story 11 — View Game Rules
As a player, I want to read the game rules before starting a game so that I can learn how to play without prior knowledge of Catan.

### User Story 12 — Quit the Program
As a player, I want to quit the program safely so that I can exit without accidentally ending an ongoing game.

---

## Use Cases

The following use cases follow the lightweight format in [CSC207 Course Notes, Section 8.4](https://github.com/Gilda-ChuqianXiao/207-course-notes/blob/main/08-program-specification.md#84-use-cases). Each numbered use case corresponds to the user story with the same number. The original ten MVP use case numbers and their assigned responsibilities are retained. UC3, UC7, and UC9 include separately specified subflows to distinguish their related interactions without changing the original allocation. UC4, UC6, and UC8 are goals realized within other interactions rather than separate controls. UC11 and UC12 describe additional implemented features.

### Use Case 1 — Build Structures

**Primary actor:** Current player

**Preconditions:**
- A game is in progress.

**Trigger:** The current player requests to build a road, settlement, or city during regular gameplay.

**Success outcome:** The selected structure is built at a valid location, the required resources are deducted, and the displayed board, resources, and victory points reflect the resulting game state.

**Main success scenario:**
1. The player chooses a structure to build, and the system displays its resource cost.
2. The system checks that initial placement is complete, the player has rolled the dice, and the player has enough resources.
3. The system identifies and highlights valid locations for that structure.
4. The player selects a location.
5. The system verifies the selected location against the building rules.
6. The system deducts the required resources and places the structure or upgrades the player's settlement to a city.
7. The system updates the Longest Road bonus (UC6) and checks whether any player has reached 10 victory points. If no player has won, the system displays the resulting board and player information and regular gameplay continues.

**Extensions:**
- **2a.** Initial placement is incomplete or the player has not rolled the dice. The system explains the required action and does not build anything.
- **2b.** The player has insufficient resources. The system displays an error including the required cost; resources and structures remain unchanged.
- **3a.** No valid location exists. The system explains that the structure cannot be built; nothing is deducted.
- **4a.** The player requests another game action while choosing a building location. The system refuses the action and instructs the player to finish placement or leave build mode.
- **4b.** The player cancels or closes the building selection. The system clears the location highlights and leaves the board and resources unchanged.
- **5a.** The selected location is invalid, including a city upgrade at a location without an eligible settlement. The system rejects the placement and does not deduct resources; the player may choose a valid location.
- **7a.** A player reaches at least 10 victory points. The system completes the victory flow in UC7, including the automatic win-recording flow owned by UC9, and displays the final game result. The completed build is not undone.

### Use Case 2 — Roll Dice

**Primary actor:** Current player

**Preconditions:**
- A game is in progress.

**Trigger:** The current player requests a dice roll.

**Success outcome:** A dice result is displayed, all eligible players receive the correct resources, and the current player's roll for the turn is marked complete.

**Main success scenario:**
1. The player requests to roll the dice.
2. The system checks that initial placement is complete and that the player has not rolled this turn.
3. The system rolls two six-sided dice and determines their total.
4. The system identifies resource tiles matching the total and the settlements and cities adjacent to those tiles.
5. The system determines each player's resource gains: one resource per adjacent settlement, two per adjacent city, doubled for the resource affected by the applicable weather bonus.
6. The system adds the resources to the eligible players' inventories and marks the current player's roll complete.
7. The system displays both dice, the total, each player's gains, and updated resource counts. The current player may continue their turn.

**Extensions:**
- **2a.** Initial placement is incomplete or the player has already rolled. The system explains why the roll is not allowed and does not distribute resources.
- **4a.** The dice total is 7. No resources are distributed; the roll is still completed and displayed.
- **4b.** No buildings are adjacent to matching tiles. No resources are distributed; the roll is still completed and displayed.
- **5a.** There is no applicable weather bonus. Normal production amounts are used.

### Use Case 3 — Play a Local Multiplayer Game

**Primary actor:** Player setting up the game (and the current player during play)

**Preconditions:**
- The application is running and the main menu is available.

**Trigger:** The player requests to start a local multiplayer game.

**Success outcome:** A shared game for 2–4 named players is initialized; each player establishes their starting position, and regular gameplay proceeds in the established turn order.

**Main success scenario:**
1. The player requests a new game.
2. The system asks for the number of players, their names, and a city.
3. The player selects 2–4 players, enters their names, selects a city (UC4), and submits the setup.
4. The system validates the setup information, including nonblank, unique names and the name-length limit of 20 characters.
5. The system prepares a randomized board (UC8) and determines the weather settings (UC4).
6. The system initializes the shared game and displays the board and the first placement turn.
7. The players place their starting structures following the initial placement subflow below.
8. The system begins regular gameplay with Player 1. Each current player may roll the dice (UC2), build (UC1), and exchange resources (UC10) as permitted by the rules.
9. When the current player requests to end the turn, the system follows the end-turn subflow below. Regular play continues until the winning condition is met (UC7).

**Extensions:**
- **2a.** The player abandons setup. The system returns to the main menu without starting a game.
- **3a.** An unsupported player count is requested. The system does not accept the selection.
- **4a.** A name is blank, duplicated (ignoring case and surrounding whitespace), or too long. The system explains the validation problem and allows correction.
- **4b.** The city selection is invalid. The system asks the player to correct it before starting.
- **5a.** Weather data is unavailable. The game starts with normal resource production, as described in UC4.
- **7a.** A placement is invalid. The system follows the initial placement extensions below and keeps the current placement turn.
- **9a.** The player cannot yet end the turn or declines the confirmation. The system follows the end-turn extensions below and keeps the current turn.

#### UC3 — Initial placement subflow

**Primary actor:** Current player during setup

**Preconditions:** A new game has been initialized and is in the initial placement phase.

**Trigger:** The system is ready for the current player's starting placement, and the player selects a settlement location.

**Success outcome:** Each player has two settlements and two roads without spending resources; starting resources are granted for the second settlement, and regular gameplay begins with Player 1.

**Main success scenario:**
1. The system identifies the current player and highlights valid settlement locations.
2. The player selects a settlement location.
3. The system validates and places the settlement without charging resources. For the player's second settlement, it grants one resource per adjacent resource tile, excluding the desert and without a weather multiplier.
4. The system highlights valid roads adjacent to that settlement.
5. The player selects a road location.
6. The system validates and places the road without charging resources.
7. The system advances the placement turn in snake order (forward, then reverse), repeating steps 1–6 until every player has completed both placement turns.
8. The system begins regular gameplay with Player 1.

**Extensions:**
- **3a.** The settlement location is invalid or violates the distance rule. The system rejects it and allows another selection without changing the game state.
- **6a.** The road location is occupied, unknown, or not adjacent to the settlement just placed. The system rejects it without advancing the turn.
- **7a.** A player requests a regular gameplay action before setup ends. The system explains that starting placements must be completed first.

#### UC3 — End-turn subflow

**Primary actor:** Current player

**Preconditions:** Regular gameplay is in progress.

**Trigger:** The current player requests to end the turn.

**Success outcome:** Control passes to the next player in the established order, who may roll the dice for the new turn.

**Main success scenario:**
1. The player requests to end the turn.
2. The system checks whether the current player has rolled the dice.
3. The system determines whether the player can still afford and legally place a structure.
4. If no such build is available, the system advances to the next player, wrapping to Player 1 after the last player.
5. The system displays the new current player and prompts them to roll the dice.

**Extensions:**
- **2a.** The player has not rolled the dice. The system explains the requirement and leaves the turn unchanged.
- **3a.** The player can still build. The system asks for confirmation before ending the turn. If the player confirms, steps 4–5 follow; otherwise, the current turn continues unchanged.

### Use Case 4 — Select a City for Weather

**Primary actor:** Player setting up the game

**Supporting actor:** Open-Meteo Weather API

**Preconditions:**
- The player is setting up a new game.

**Trigger:** The player chooses a city for the new game's weather conditions.

**Success outcome:** The selected city and its available weather condition are reflected in the new game's status, and the corresponding production bonus, if any, remains fixed throughout the game.

**Main success scenario:**
1. The system offers the supported cities: Toronto, London, Tokyo, New York, Paris, and Sydney.
2. The player chooses a city and submits the new-game setup.
3. The system validates the city selection and requests its current weather.
4. The system determines the weather category and applicable resource production bonus according to the Weather Bonus rules.
5. The system starts the game with the selected weather settings and displays the city, condition, and bonus in the game status.

**Extensions:**
- **3a.** The player has not selected a supported city. The system asks for a valid selection and does not start the game.
- **3b.** The weather request fails or the returned data is unavailable. The system indicates that weather information is unavailable, applies no bonus, and allows the game to start.
- **4a.** The weather is a recognized condition without a bonus. The system displays the condition and uses normal resource production.
- **4b.** The weather cannot be classified. The system uses normal resource production and indicates that no weather bonus applies.

### Use Case 5 — View Game Status

**Primary actor:** Player

**Preconditions:**
- A game has started and its game screen is available.

**Trigger:** The player consults the displayed game status.

**Success outcome:** The displayed information reflects the current game state and allows the player to understand the players' resources and scores, the current turn, available actions, and weather settings.

**Main success scenario:**
1. The player consults the game overview.
2. The system displays each player's name, victory points, and inventory of Lumber, Brick, Wool, Grain, and Ore.
3. The system identifies the current player, the next possible actions based on the current phase and turn, and the previous action.
4. The system displays the selected city, weather condition, and resource production bonus.
5. The system refreshes the information after initial placement, dice rolls, building, resource exchanges, and turn changes. After a roll, it reports which players received which resources.

**Extensions:**
- **3a.** No previous action has occurred. The system does not invent an action.
- **4a.** Weather information is unavailable or unclassified. The system indicates that no bonus applies.
- **4b.** The weather condition has no associated bonus. The condition is displayed with no production bonus.
- **5a.** A dice roll produces no resources. The system reports that no resources were distributed.

### Use Case 6 — Earn the Longest Road Bonus

**Primary actor:** Current player

**Preconditions:**
- Regular gameplay is in progress.

**Trigger:** The player completes a valid build that may change the road network (UC1).

**Success outcome:** The eligible Longest Road holder and the two-point bonus are determined correctly, including retention, transfer, or removal, and the displayed score reflects the result.

**Main success scenario:**
1. The player completes a valid build.
2. The system determines each player's longest continuous road according to the road rules, without counting a road segment more than once and respecting interruptions by opponents' buildings.
3. The system identifies a new unique longest road of at least five segments.
4. The system removes the previous holder's two-point bonus, if any, and awards two points to the new holder.
5. The system evaluates victory using the updated points as part of UC1 and displays the resulting Longest Road information and scores when gameplay continues.

**Extensions:**
- **3a.** No player has a continuous road of at least five segments. The system removes any existing bonus and leaves the title unassigned.
- **3b.** The current holder remains among the players tied for the longest qualifying road. The existing holder retains the bonus.
- **3c.** Multiple players tie for the longest qualifying road and the current holder is not among them. No player receives the title, and any previous bonus is removed.
- **3d.** The existing holder remains uniquely eligible. The existing bonus is retained without awarding extra points.
- **5a.** The bonus results in a winning score. The system follows UC7 through extension 7a of UC1.

### Use Case 7 — Win and Restart the Game

**Primary actor:** Player completing a build that may result in a winning score

**Preconditions:** Regular gameplay is in progress.

**Trigger:** A player successfully completes a build (UC1) that may change victory points, including the Longest Road bonus (UC6).

**Success outcome:** When a player reaches at least 10 victory points, the match ends, the winner and final scores are displayed, and players can return to the main menu to start another match.

**Main success scenario:**
1. The player completes a valid build.
2. The system evaluates victory using the resulting scores, including any change to the Longest Road bonus.
3. The system identifies the winner at the winning threshold of 10 points and ends regular gameplay.
4. The system automatically records the winner's win as described in UC9 before displaying the final result.
5. The system displays the winner and all players' final scores, with an option to return to the main menu.

**Extensions:**
- **2a.** No player has reached 10 victory points. The current turn continues and no win is recorded.
- **4a.** The win cannot be recorded. The system handles the storage failure according to UC9 and still displays the final game result.
- **5a.** The player chooses to return to the main menu. The system follows the restart subflow below.

#### UC7 — Restart subflow

**Primary actor:** Player on the game-over screen

**Preconditions:** A game has finished and the final result is displayed.

**Trigger:** The player requests to return to the main menu.

**Success outcome:** The finished game's active state is cleared, the main menu is displayed, and the player can start a new game without relaunching the program.

**Main success scenario:**
1. The player requests to return to the main menu.
2. The system clears the finished game and resets the relevant display state.
3. The system displays the main menu, retaining stored win records. The player may begin UC3 again.

**Extensions:**
- **2a.** A restart request is received without a finished game. The system rejects the request without clearing an ongoing game.

### Use Case 8 — Generate a Randomized Board

**Primary actor:** Player setting up the game

**Preconditions:**
- The player is setting up a new game.

**Trigger:** The player submits the new-game setup (UC3), initiating preparation of a board for the match.

**Success outcome:** The game uses a newly randomized, valid standard board that remains fixed for the duration of the match.

**Main success scenario:**
1. The player requests to start the new game.
2. The system prepares the standard board with 19 hexes: four forest, three hills, four fields, four pasture, three mountains, and one desert.
3. The system places the desert in the centre and randomizes the resource terrains and number tokens, ensuring that no 6 or 8 token is adjacent to another 6 or 8 token.
4. The system uses the resulting board for the new game and displays its complete layout, including the connected vertices and edges for building.

**Extensions:**
- **2a.** A game is already in progress. The system refuses to replace the active game's board and reports that the board cannot be changed.
- **4a.** No prepared board is available when the new game is initialized. The system generates a standard randomized board as a fallback. This fallback uses the basic random layout rather than the balanced layout used by the normal setup flow.

### Use Case 9 — Track Wins and View the Leaderboard

**Primary actor:** Player

**Preconditions:**
- The player is on the main menu.

**Trigger:** The player requests to view the leaderboard.

**Success outcome:** The player can view the stored player names, total wins, and ranks without modifying the stored win records.

**Main success scenario:**
1. The player requests the leaderboard.
2. The system retrieves the persistent win records from previous games.
3. The system orders players by total wins from highest to lowest, with ties ordered by name ignoring case. Equal win totals share the same rank (for example, 1, 2, 2, 4).
4. The system displays each player's rank, name, and total wins.

**Extensions:**
- **2a.** No win records exist. The system displays that there are no records yet.
- **2b.** The win records cannot be read or are corrupted. The system displays an error, logs the details, and leaves the records untouched.

#### UC9 — Automatic win-recording subflow

This supporting flow belongs to UC9 and runs automatically as part of UC7. It is not a separate interaction initiated by the software system as an actor.

**Primary actor:** Player completing the winning action in UC7

**Preconditions:** A winner has been determined and the match has ended.

**Trigger:** The winning action completes and the system invokes the win-recording flow (UC7, step 4).

**Success outcome:** The winner's recorded win total increases by one and persists across application restarts.

**Main success scenario:**
1. The system identifies the winner from the completed game.
2. The system retrieves the existing win records.
3. The system increments the winner's total, or creates a record with one win if none exists. Names are matched ignoring case and surrounding whitespace, retaining the spelling first recorded.
4. The system saves the updated win records before the final game result is displayed.

**Extensions:**
- **2a.** No stored records exist. The system begins with an empty record collection and records the win.
- **2b.** The records are corrupted. The system preserves the unreadable data as a backup and records the win in a new collection if recovery succeeds.
- **4a.** Reading, recovery, or writing fails. The system logs the failure, protects previously valid stored records, and continues to the game-over screen without retrying the failed recording.

### Use Case 10 — Exchange Resources

**Primary actor:** Current player

**Preconditions:**
- A game is in progress.

**Trigger:** The current player requests a resource exchange.

**Success outcome:** Four units of the offered resource are exchanged for one unit of a different requested resource, the current player's displayed inventory is updated, and other players' inventories remain unchanged.

**Main success scenario:**
1. The player requests an exchange, and the system displays the current player's inventory and the 4:1 exchange rate.
2. The player selects the resource to offer and a different resource to receive, then confirms the exchange.
3. The system checks that initial placement is complete, the player has rolled the dice, both selections are valid and different, and the player has at least four units of the offered resource.
4. The system deducts four units of the offered resource and adds one unit of the requested resource.
5. The system displays the successful exchange and updated inventory. The player retains control of the turn and may request another exchange.

**Extensions:**
- **3a.** Initial placement is incomplete or the player has not rolled. The system explains why an exchange is not yet permitted.
- **3b.** Either resource is missing or invalid. The system asks for valid selections.
- **3c.** Both resources are the same type. The system asks for two different resources.
- **3d.** The player has fewer than four units of the offered resource. The system reports insufficient resources.
- In every rejected exchange, all players' inventories remain unchanged.

### Use Case 11 — View Game Rules

**Primary actor:** Player

**Preconditions:**
- The player is on the main menu.

**Trigger:** The player requests to read the game rules.

**Success outcome:** The player can read the rules and return to the main menu without changing game state or stored data.

**Main success scenario:**
1. The player requests the game rules.
2. The system displays the game objectives, board, setup procedure, turn rules, building costs, weather bonuses, resource exchanges, Longest Road rules, and victory conditions.
3. The player reads the desired sections.
4. The player dismisses the rules, and the system returns to the main menu.

**Extensions:**
- **3a.** The player chooses not to finish reading. The player may dismiss the rules at any time and return to the main menu without changing game state or stored data.

### Use Case 12 — Quit the Program

**Primary actor:** Player

**Preconditions:**
- The application is running.

**Trigger:** The player requests to exit the application.

**Success outcome:** The application closes after confirmation during an ongoing game, or immediately when no game is in progress.

**Main success scenario:**
1. The player requests to quit.
2. The system determines that a game is in progress and asks the player to confirm quitting.
3. The player confirms the request.
4. The system closes the application.

**Extensions:**
- **2a.** The player is on the main menu or the game-over screen. The system closes the application without asking for confirmation.
- **3a.** The player declines or dismisses the confirmation. The application stays open, and the current game continues unchanged.

---

## Minimal Viable Product (MVP)

| Team Member | MVP Use Case |
|-------------|--------------|
| Alison Cai | Use Case 1, 8, 11, 12|
| Taito Sugiyama | Use Case 2, 9 |
| James Wong | Use Case 3, 7, 11, 12 |
| Chuqian Xiao | Use Case 4, 5, 6, 10 |

---

## Entities

### Entity 1: Game
**Instance variables**
- Board board
- List<Player> players
- GamePhase phase
- WeatherData weather
- int currentPlayerIndex
- Dice dice
- boolean hasRolled
- SetupStep setupStep
- int setupIndex
- Vertex lastPlacedSettlement
- Player longestRoadHolder
- Player winner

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

### Supporting entities and value objects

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

These are supporting types rather than regular entities.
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

**Implementation:**

`use_case.weather.WeatherInteractor` retrieves the weather code through `WeatherDataAccessInterface`, implemented by `data_access.weather.OpenMeteoWeatherDataAccessObject`. `WeatherOutputData` carries the selected city name, coordinates, and nullable WMO code as plain data. `use_case.startgame.StartGameInteractor` uses `WeatherData.fromWmoCode` to classify a successful result, or `WeatherData.none()` if the request fails. The resulting `WeatherData` remains fixed in the game.

**API Status:**

The Open-Meteo Weather API has been successfully called and integrated into the game. The retrieved weather data is used to determine resource production bonuses and is displayed during gameplay.

**API Testing:**

The weather API integration is tested using a local HTTP server to verify successful requests, JSON response parsing, invalid responses, and network failure handling. The weather use case is also tested to ensure that unavailable weather information does not prevent players from starting a game.

---

## Design Diagrams

### Viewing Diagrams

Some diagrams may be difficult to read in the GitHub or README preview. For better readability, use either of the following methods:

**Method 1 — IntelliJ IDEA**

Open the desired image file in IntelliJ IDEA and use the Zoom In and Zoom Out controls.

**Method 2 — Google Chrome (macOS)**

Open the IntelliJ IDEA Terminal from the project root and use the following command:

```bash
open -a "Google Chrome" "<relative-path-to-image>"
```

For example:

```bash
open -a "Google Chrome" "diagrams/sequence-diagrams/UC01-Build-Structures.svg"
```

Replace `<relative-path-to-image>` with the path of the desired diagram. Use `Command +` and `Command -` to zoom in and out.

### UML Class Diagram

[![Overall UML Class Diagram](diagrams/UML/UML%20diagram%20for%20whole%20project.png)](diagrams/UML/UML%20diagram%20for%20whole%20project.png)

[View full-size class diagram](diagrams/UML/UML%20diagram%20for%20whole%20project.png)


### Sequence Diagrams

The following sequence diagrams illustrate the main interactions
of each use case based on the implemented code. Some internal
method calls, library operations, and UI callbacks are omitted
for readability.

#### UC1 — Build Structures

**Select Structure**

When the player selects a structure to build, the system checks
whether the player is allowed to build it and identifies the valid
placement locations on the board. These locations are highlighted
without modifying the game state.

[![Select Structure Sequence Diagram](diagrams/sequence-diagrams/UC01-Select-Structure.svg)](diagrams/sequence-diagrams/UC01-Select-Structure.svg)

[View full-size diagram](diagrams/sequence-diagrams/UC01-Select-Structure.svg)

**Build Structure**

When the player selects a placement location, the system validates
the location, deducts the required resources, and places the
structure. It then recalculates the Longest Road bonus (UC6)
and checks the victory condition (UC7). If a winner is identified,
the system records the win (UC9).

[![Build Structure Sequence Diagram](diagrams/sequence-diagrams/UC01-Build-Structures.svg)](diagrams/sequence-diagrams/UC01-Build-Structures.svg)

[View full-size diagram](diagrams/sequence-diagrams/UC01-Build-Structures.svg)

#### UC2 — Roll Dice

[![Roll Dice Sequence Diagram](diagrams/sequence-diagrams/UC02-Roll-Dice.svg)](diagrams/sequence-diagrams/UC02-Roll-Dice.svg)

[View full-size diagram](diagrams/sequence-diagrams/UC02-Roll-Dice.svg)

#### UC3 — Play a Local Multiplayer Game

**Start Game**

[![Start Game Sequence Diagram](diagrams/sequence-diagrams/UC03-Start-Game.svg)](diagrams/sequence-diagrams/UC03-Start-Game.svg)

[View full-size diagram](diagrams/sequence-diagrams/UC03-Start-Game.svg)

**Initial Placement**

[![Initial Placement Sequence Diagram](diagrams/sequence-diagrams/UC03-Initial-Placement.svg)](diagrams/sequence-diagrams/UC03-Initial-Placement.svg)

[View full-size diagram](diagrams/sequence-diagrams/UC03-Initial-Placement.svg)

**End Turn**

[![End Turn Sequence Diagram](diagrams/sequence-diagrams/UC03-End-Turn.svg)](diagrams/sequence-diagrams/UC03-End-Turn.svg)

[View full-size diagram](diagrams/sequence-diagrams/UC03-End-Turn.svg)

#### UC4 — Select a City for Weather

The sequence diagram illustrates city validation, weather
retrieval through `WeatherDataAccessInterface`, and the
concrete `OpenMeteoWeatherDataAccessObject` implementation.
The underlying HTTP request and response handling are
encapsulated within the data access object.

[![Weather Sequence Diagram](diagrams/sequence-diagrams/UC04-Weather.svg)](diagrams/sequence-diagrams/UC04-Weather.svg)

[View full-size diagram](diagrams/sequence-diagrams/UC04-Weather.svg)

#### UC5 — View Game Status

[![Game Status Sequence Diagram](diagrams/sequence-diagrams/UC05-Game-Status.svg)](diagrams/sequence-diagrams/UC05-Game-Status.svg)

[View full-size diagram](diagrams/sequence-diagrams/UC05-Game-Status.svg)

#### UC6 — Earn the Longest Road Bonus

[![Longest Road Sequence Diagram](diagrams/sequence-diagrams/UC06-Longest-Road.svg)](diagrams/sequence-diagrams/UC06-Longest-Road.svg)

[View full-size diagram](diagrams/sequence-diagrams/UC06-Longest-Road.svg)

#### UC7 — Win and Restart the Game

**Victory Detection**

Victory detection is automatically triggered after a successful build in UC1. The `BuildInteractor` first invokes the Longest Road use case (UC6) to update victory points and then calls `Game.checkVictory()`.

If a winner is identified, the game state is saved and the win-recording use case (UC9) is invoked. The final result is then displayed through the presentation layer.

The UC1 sequence diagram illustrates the core victory detection and win-recording calls.

[View UC1 Build Sequence Diagram](diagrams/sequence-diagrams/UC01-Build-Structures.svg)

**Return to Main Menu**

The restart flow is triggered separately when the player chooses to return to the main menu after the game has ended.

[![Restart Game Sequence Diagram](diagrams/sequence-diagrams/UC07-Restart-Game.svg)](diagrams/sequence-diagrams/UC07-Restart-Game.svg)

[View full-size diagram](diagrams/sequence-diagrams/UC07-Restart-Game.svg)

#### UC8 — Generate a Randomized Board

[![Generate Board Sequence Diagram](diagrams/sequence-diagrams/UC08-Generate-Board.svg)](diagrams/sequence-diagrams/UC08-Generate-Board.svg)

[View full-size diagram](diagrams/sequence-diagrams/UC08-Generate-Board.svg)

#### UC9 — Track Wins and View the Leaderboard

**Record Win**

The win-recording process is automatically triggered by the `BuildInteractor` when a player wins the game (UC7). The `RecordWinInteractor` retrieves the existing win records, updates the winner's total wins, and saves the updated records.

[![Record Win Sequence Diagram](diagrams/sequence-diagrams/UC09-Record-Win.svg)](diagrams/sequence-diagrams/UC09-Record-Win.svg)

[View full-size diagram](diagrams/sequence-diagrams/UC09-Record-Win.svg)

**View Leaderboard**

Viewing the leaderboard is a separate interaction initiated by the player from the main menu. The `LeaderboardInteractor` retrieves and ranks the stored win records without modifying them.

[![View Leaderboard Sequence Diagram](diagrams/sequence-diagrams/UC09-View-Leaderboard.svg)](diagrams/sequence-diagrams/UC09-View-Leaderboard.svg)

[View full-size diagram](diagrams/sequence-diagrams/UC09-View-Leaderboard.svg)

#### UC10 — Exchange Resources

[![Resource Shop Sequence Diagram](diagrams/sequence-diagrams/UC10-Resource-Shop.svg)](diagrams/sequence-diagrams/UC10-Resource-Shop.svg)

[View full-size diagram](diagrams/sequence-diagrams/UC10-Resource-Shop.svg)


#### UC11 — View Game Rules

This use case is implemented directly in the view layer because it displays predefined game rules without modifying the game state. When the player requests the rules from the main menu, the system creates a new rules dialog and opens it.

**Rules Dialog Initialization**

The constructor initializes the rules content, layout, close button, and dialog properties.

[![Rules Dialog Initialization Sequence Diagram](diagrams/sequence-diagrams/UC11-Rules-Dialog-Initialization.svg)](diagrams/sequence-diagrams/UC11-Rules-Dialog-Initialization.svg)

[View full-size diagram](diagrams/sequence-diagrams/UC11-Rules-Dialog-Initialization.svg)

**Open Rules Dialog**

The `open()` method displays the modal rules dialog and waits until the player closes it.

[![Open Rules Dialog Sequence Diagram](diagrams/sequence-diagrams/UC11-Open-Rules-Dialog.svg)](diagrams/sequence-diagrams/UC11-Open-Rules-Dialog.svg)

[View full-size diagram](diagrams/sequence-diagrams/UC11-Open-Rules-Dialog.svg)


#### UC12 — Quit the Program

Both the Quit button and the window's close button invoke
`QuitBar.requestQuit()`. The `ViewManagerModel` determines whether
the game screen is active. If a game is in progress, the system
requests confirmation through a dialog.

If the player confirms or no game is in progress, the quit callback
disposes of the application window and terminates the program.
If the player declines or dismisses the confirmation dialog,
the application remains open and the game state is unchanged.

[![Quit Program Sequence Diagram](diagrams/sequence-diagrams/UC12-Quit-Program.svg)](diagrams/sequence-diagrams/UC12-Quit-Program.svg)

[View full-size diagram](diagrams/sequence-diagrams/UC12-Quit-Program.svg)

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
7. Open `src/main/java/app/Main.java`
8. Run the `main()` method to launch the game in a Java Swing window

### Starting a Game

The program opens on the main menu, with **Play**, **Rules** (UC11) and **Leaderboard** (UC9) stacked in the middle of the screen. The **Quit** action (UC12) is available on every main screen.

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

### Using the Resource Shop (UC10)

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

### Ending and Restarting the Game (UC7)

1. Once a player wins, the Game Over screen displays the winner and the final victory points of all players
2. Click **Back to Main Menu** to return to the start menu
3. Set up a new game by selecting the number of players, entering player names, and selecting a city

### Quitting the Program (UC12)

1. Click **Quit** in the top-right corner (shown on every screen), or close the window with its X button. Both work the same way
2. During a game, confirm with **Yes** when asked "A game is in progress. Quit anyway?", or choose **No** to keep playing
3. On the main menu and the Game Over screen, the program closes straight away

### Reading the Rules (UC11)

1. Click **Rules** on the main menu
2. Scroll through the game rules, written for players who have never played Catan: the goal, the board, setup, a turn, building costs, the weather bonus, the Resource Shop, Longest Road and winning
3. Click **Close** to return to the main menu

### Viewing the Leaderboard (UC9)

1. Click **Leaderboard** on the main menu
2. View the recorded player names and their total number of wins

### Weather API

An internet connection is required to retrieve real-world weather data when starting a new game. However, if the API request fails, returns invalid weather data, or the weather condition does not have an assigned bonus, the game continues with normal resource production.

---

## Interface Adapter Package Structure

Controllers and presenters are grouped by use case under `src/main/java/interface_adapter/`, matching the corresponding packages in `use_case/`. Use-case-specific view models live with their related adapters. Shared board display components are in `interface_adapter.boardstate`, and common presentation utilities and view models are in `interface_adapter.shared`. The test tree follows the same structure for use-case-specific tests; tests that cover multiple adapters are grouped in `interface_adapter.integration`.

The `gamestatus` packages in `use_case` and `interface_adapter` contain the Game Status interaction and its presentation components. Rules and Quit are implemented in `view` and `app` without dedicated use-case packages.

This organization follows the package-by-use-case layout illustrated in the [CAVE documentation](https://ca-visualizer-for-education.github.io/Clean-Architecture-Visualizer/users/intro/#cave-usecase-usecasename), while retaining shared components rather than duplicating them.

## Clean Architecture Verification

The project separates domain entities, application business rules, interface adapters, and framework components. `app.AppBuilder` assembles the concrete components. Shared repository interfaces are located in `use_case.port`, and their implementations are located in `data_access.persistence`. Weather access is defined by `use_case.weather.WeatherDataAccessInterface` and implemented in `data_access.weather`.

Related use cases collaborate within the application business rules layer. For example, Build invokes Longest Road and Record Win, and Start Game invokes Weather. These collaborations are consistent with the instructor's clarification on Piazza (#265) that interactors in the same layer may depend on one another when the design is justified. Weather and Longest Road return results to their calling interactors rather than requiring separate user-facing controllers or presenters for those calls. Build and Longest Road share the current live game through the same `GameRepository`; Longest Road updates that instance before Build checks victory and saves the result. The weather lookup returns plain data, and Start Game creates the domain weather object.

Data passed to presentation components is represented by input/output data objects and shared snapshots rather than domain entities. `BoardSnapshotMapper` and `GameResultMapper` perform entity-to-data conversion within the use case layer. Shared presentation components are reused rather than duplicated.

CAVE is used to visualize use case dependencies:

```bash
npx --package=clean-architecture-visualizer@1.1.3 cave verify
npx --package=clean-architecture-visualizer@1.1.3 cave start
```

The CAVE results are reviewed against the actual code. Some remaining warnings appear to reflect component classification or restrictions on cross-use-case dependencies rather than direct dependencies between architecture layers. CAVE does not report a completely violation-free project.

The compiled production classes were also checked independently using the JDK's `jdeps` tool. The following checks found no direct dependencies between the prohibited project layers listed below:

| Source layer | Prohibited target layers checked |
|---|---|
| Entity | Use Case, Interface Adapter, View, Data Access, App |
| Use Case | Interface Adapter, View, Data Access, App |
| Interface Adapter | Entity, View, Data Access, App |
| View | Entity, Use Case, Data Access, App |

To reproduce the checks from the project root after compiling:

```bash
mvn clean compile
jdeps -verbose:class -filter:none target/classes > /tmp/catan-dependencies.txt
wc -l /tmp/catan-dependencies.txt

grep -E '^[[:space:]]*entity\.' /tmp/catan-dependencies.txt | grep -E -- '-> (use_case|interface_adapter|view|data_access|app)\.'
grep -E '^[[:space:]]*use_case\.' /tmp/catan-dependencies.txt | grep -E -- '-> (interface_adapter|view|data_access|app)\.'
grep -E '^[[:space:]]*interface_adapter\.' /tmp/catan-dependencies.txt | grep -E -- '-> (entity|view|data_access|app)\.'
grep -E '^[[:space:]]*view\.' /tmp/catan-dependencies.txt | grep -E -- '-> (entity|use_case|data_access|app)\.'
```

Confirm that the dependency report contains class-level records before interpreting an empty result from the four filters. Third-party libraries may be reported as unresolved if they are not on the `jdeps` classpath. These checks complement source review and CAVE; they do not by themselves establish compliance with every Clean Architecture or SOLID principle.

---

## Code Style

The code follows the Google Java Style Guide and is checked with Checkstyle 10.26.1. The configuration is in `checkstyle/google_checks.xml`.

The package naming rule has been customized to allow package names both with and without underscores for compatibility with the Clean Architecture Visualizer for Education (CAVE). This customization follows the instructor's clarification on Piazza (#263 and #268). All other Checkstyle rules remain unchanged.

### Checking Code Style in IntelliJ IDEA

Install the **CheckStyle-IDEA** plugin, select version 10.26.1, add `checkstyle/google_checks.xml` as a configuration in **Settings → Tools → Checkstyle**, and run **Check Project** from the **CheckStyle** tab. Ensure that both production and test code are included in the scan scope.

### Checking Code Style in the Terminal

The project does not pin a Maven Checkstyle plugin version in `pom.xml`. Running `mvn checkstyle:check` may resolve an older Checkstyle version that is not compatible with our configuration. To ensure consistent results, use Checkstyle 10.26.1 directly.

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

- `mvn test` runs the JUnit 5 test suite. Tests under `src/test/java` cover entities, use cases, interface adapters, data access implementations, Swing components, and integrated game flows. The final project test run completed with 1,259 tests, 0 failures, 0 errors, and 0 skipped tests.
- Use case interactors are tested with fake repositories and weather data access objects, rather than real file storage or the live weather API.
- Swing tests drive components without requiring interactive gameplay. Shared helpers such as `SwingTestSupport.find` and `flush` are in `src/test/java/view`.
- UC11 is covered by `RulesContentTest`, `RulesPanelTest`, `RulesDialogTest`, and `StartMenuRulesButtonTest`. UC12 is covered by `QuitBarTest` and `AppBuilderQuitTest`.
- `GameFlowTest` covers integrated game interactions; `BoardSnapshotTest` and `GameResultTest` cover the shared data representations and their mapping.
- To see test coverage, run:

  ```
  mvn clean org.jacoco:jacoco-maven-plugin:0.8.16:prepare-agent test org.jacoco:jacoco-maven-plugin:0.8.16:report
  ```

  Then open `target/site/jacoco/index.html`.

## Credits

- Start menu background art by sergsev ([u/sergsev](https://www.reddit.com/user/sergsev/) on Reddit). The image is in `src/main/resources/images/`, and the start menu credits the artist in its bottom right corner.


---
