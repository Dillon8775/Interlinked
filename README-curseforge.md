<img alt = "Simple Keybinds Logo" src="https://cdn.modrinth.com/data/cached_images/ce27ac6b99cd3a0de46bf56a15bc0e6a8deb1c07.png">

---
<h1>Link players with different modes and settings!</h1>
<img alt = "Latest Version" width = 300 src="https://img.shields.io/badge/MC-Latest_Version-313E51?style=for-the-badge&logo=anycubic&labelColor=555555">
<br><br>
<img alt = "Server-side, client optional" width = 350 src="https://img.shields.io/badge/Side-Server_(Client_Optional)-05A358?style=for-the-badge&logo=anycubic&labelColor=555555">

---

# Interlinked Modes
Interlinked a Fabric/NeoForge mod for modern Minecraft to interlink players with different modes and settings.
- Using the /interlinked command, server operators can create teams to link certain players together.
- Each team has a team leader, which is useful for certain Interlinked modes.
- Each team can have different modes. Below are the different modes that Interlinked currently offers.

## Tele-Link
- Forces all player's inside a team to stay within proximity of the team's leader.
- If any player goes too far from their team's leader, they will be instantly teleported to the leader.
- You can configure the proximity with the /interlinked command.

## Health Link
- Links all player's health together.

## Heart-Per-Player
- Gives each player an additional heart for each player in a team.
- For example, if there are 3 players in a team, each player will receive 3 additional hearts.

## Friendly Fire
- Prevents team player's from attacking each other.

---

# /interlinked command
- Creates teams, with a list of players for each team.
- Each team has a team leader, who can control the team's settings.

Command usages:
- /interlinked operator add/remove *player* - gives *player* permission to execute all interlinked commands, including creating, managing and deleting teams. You must be an operator to execute *this* command.


- /interlinked create...
    1. *team_name (string)*
    2. *player_leader*
    3. *tele_link (true/false)*
    4. *tele_link_distance (integer, ranging from 10-10,000)*
    5. *health_link (true/false)*
    6. *heart_per_player (true/false)*
    7. *friendly_flight (true/false)*


- /interlinked set *team_name*...
    1. leader *player* - sets the leader for a team
    2. tele_link *true/false*
    3. tele_link_distance *(integer, ranging from 10-10,000)*
    4. health_link *true/false*
    5. heart_per_player *true/false*
    6. friendly_flight *true/false)*


- /interlinked add_player...
    1. *team_name*
    2. *player* - adds a player to a team


- /interlinked remove_player...
    1. *team_name*
    2. *player* - removes a player from a team (cannot remove team leader)


- /interlinked list_all_teams - lists all teams


- /interlinked list_players_in_team *team_name* - lists all players in the specified team


- /interlinked get_data *team_name* - lists all the data (Tele-Link, Leader, etc.) for the specified team


- /interlinked delete *team_name* - deletes a team
---

Created by Dillon8775.

#### All rights reserved unless explicitly stated.