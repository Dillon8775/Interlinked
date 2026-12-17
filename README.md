<img alt = "Interlinked Logo" src="https://cdn.modrinth.com/data/cached_images/ce27ac6b99cd3a0de46bf56a15bc0e6a8deb1c07.png">

<hr>

<div align="center">
    <h2>Link players with different modes and settings!</h2>
    <a href="https://fabricmc.net/" target="_blank">
        <img alt = "Available for Fabric" width = 200 src="https://raw.githubusercontent.com/Dillon8775/ImageGIFs/6e5ecaeeba41290a48787e4ae35ef2b99c22cafa/badges/available-for-fabric.svg">
    </a>
    <a href="https://neoforged.net/" target="_blank">
        <img alt = "Available for NeoForged" width = 225 src="https://raw.githubusercontent.com/Dillon8775/ImageGIFs/6e5ecaeeba41290a48787e4ae35ef2b99c22cafa/badges/available-for-neoforge.svg">
    </a>
    <a href="https://files.minecraftforge.net/net/minecraftforge/forge/" target="_blank">
        <img alt = "Available for Forge 1.20.1" width = 250 src="https://raw.githubusercontent.com/Dillon8775/ImageGIFs/79122b2ec073da7379591d703dcda079982f1f85/badges/available-for-forge-1-20-1.svg">
    </a>
    <br><br>
      <img alt = "Minecraft Latest Version" width = 500 src="https://raw.githubusercontent.com/Dillon8775/ImageGIFs/6e5ecaeeba41290a48787e4ae35ef2b99c22cafa/badges/minecraft-latest-version.svg">
    <br><br>
      <img alt = "Server-side, client optional" width = 400 src="https://raw.githubusercontent.com/Dillon8775/ImageGIFs/6e5ecaeeba41290a48787e4ae35ef2b99c22cafa/badges/side-server-client-optional.svg">
    <br><br>
    <a href="https://modrinth.com/mod/dillon-lib/versions" target="_blank">
      <img alt = "Requires DillonLib" width=350 src="https://raw.githubusercontent.com/Dillon8775/ImageGIFs/6e5ecaeeba41290a48787e4ae35ef2b99c22cafa/badges/requires-dillonlib.svg">
    </a>
    <br><br>
    <a href="https://modrinth.com/mod/balm/versions" target="_blank">
      <img alt = "Requires Balm" width="300" src="https://raw.githubusercontent.com/Dillon8775/ImageGIFs/6e5ecaeeba41290a48787e4ae35ef2b99c22cafa/badges/requires-balm.svg">
    </a>

<hr>

<h1>📜 About</h1>
<ul>
  <li>Interlinked is a Fabric/NeoForge mod to interlink players with different modes and settings.</li>
  <br>
  <li>Using the <b>/interlinked</b> command, server operators can create teams to link a group of players together.</li>
  <li>Each team has a <b>team leader</b>, which plays a part in certain modes.</li>
  <li>Each team can have different <b>modes</b>.</li>
  <br>
  <li>To learn more and configure more, read below!</li>
</ul>

<hr>

<details>
  <summary>
    <h2>▶ Getting Started</h2>
  </summary>
  To create a new team, use the following command:
  <br>
  <code><i>/interlinked create <u>teamName</u></i></code>
  <br><br>
  This will create a team with default settings.
  <br><br>
  By default, players will be <b>linked</b> to the team's leader, meaning they can't go any further than <b>50 blocks</b> away from them.
  <br>
  All players on the team will also have <b>linked health.</b>
  <br><br>
  If you would like to configure different modes for your team, keep reading below about team modes and how to change them!
  <br><br>
  Otherwise, that's all you need to do!
</details>

<details>
  <summary>
    <h2>👤 Adding Players to Teams</h2>
  </summary>
  To add a player to a team, do the following:
  <br>
  <code><i>/interlinked add_player <u>teamName</u> <u>player</u></i></code>
  <br><br>
  To remove a player from a team, do the following:
  <br>
  <code><i>/interlinked remove_player <u>teamName</u> <u>player</u></i></code>
</details>

<details>
  <summary>
    <h2>⚙️ Modes</h2>
  </summary>
    <details>
      <summary>
        <h2>🌀 TeleLink</h2>
      </summary>
      Forces all player's inside a team to stay within a proximity of the team's <b>leader</b>.
      <br>
      If any player goes <b>too far</b> from their leader, they will be instantly teleported to the leader.
      <br><br>
      You can configure the proximity for your team by doing the following:
      <br>
      <code><i>/interlinked set <u>teamName</u> teleLinkDistance <u>distance</u></i></code>
      <br><br>
      You can disable TeleLink entirely by doing the following:
      <br>
      <code><i>/interlinked set <u>teamName</u> teleLink false</i></code>
    </details>
    <details>
      <summary>
        <h2>🗘 Swap Leaders</h2>
      </summary>
      Auto-swaps leaders after a given amount of time.
      <br><br>
      By default, this mode is disabled. To enable it, do the following:
      <br>
      <code><i>/interlinked set <u>teamName</u> swapLeaders true</i></code>
      <br><br>
      Every <b>5 minutes</b>, the next player in the team will be set to the team leader.
      <br><br>
      You can change how long it takes to swap leaders by doing the following:
      <br>
      <code><i>/interlinked set <u>teamName</u> timeUntilSwapLeaders <u>time<sub>(minutes)</u></sub></i></code>
    </details>
    <details>
      <summary>
        <h2>💞 Health Link</h2>
      </summary>
      Links all players in a team health together.
      <br>
      If one takes damage, the others take the same hit. If one heals, the others heal the same amount.
      <br><br>
      To disable (or enable) this mode on your team, do the following:
      <br>
      <code><i>/interlinked set <u>teamName</u> healthLink <u>true/false</u></i></code>
    </details>
    <details>
      <summary>
        <h2>💖 Give Extra Heart Per Player</h2>
      </summary>
    Gives each player an extra heart based on how many players are on their team.
    <br>
    For example, if there are <b>5</b> players on team <b>Blue</b>, each player in that team receives 5 extra hearts.
    <br><br>
    By default, this mode is disabled. To enable it, do the following:
    <br>
    <code><i>/interlinked set <u>teamName</u> giveExtraHeartPerPlayer</i> true</code>
    </details>
    <details>
      <summary>
        <h2>🛡️ Friendly Fire</h2>
      </summary>
      Prevents players from damaging other players in their team.
      <br><br>
      By default, this mode is disabled. To enable it, do the following:
      <br>
      <code><i>/interlinked set <u>teamName</u> friendlyFire true</i></code>
    </details>
    <details>
      <summary>
        <h2>📦 Keep Inventory</h2>
      </summary>
      Prevents any player on a team from losing their inventory upon death.
      <br><br>
      By default, this mode is disabled. To enable it, do the following:
      <br>
      <code><i>/interlinked set <u>teamName</u> keepInventory true</i></code>
    </details>
</details>

<hr>

<details>
  <summary>
    <h2>🚨 Things to Know</h2>
  </summary>
  Some interesting but important things that you should know about this mod!
  <br><br>
  <ul>
    <li>If any player uses a <b>totem of undying</b>, that player will be saved, but the rest of team will die to <b>magic</b> <i>(unless they also have a totem ready)</i>.</li>
    <li>If a player is  standing in water, but another player dies by fall damage, the player standing in the water can get the <i>death.fell.accident.water</i> death message.</li>
    <li>If the leader of a team is <b>offline</b>, all players in that team are free to roam wherever they want, but other modes <i>(like health link, give extra heart per player, swap leaders, etc.)</i> will still apply.</li>
    <li>If a team has the <b>Give Extra Heart Per Player</b> mode enabled, only players that are online will be counted to give extra hearts.</li>
  </ul>
</details>

<details>
  <summary>
    <h2>>_ Useful Commands</h2>
  </summary>
  <b>IT</b> <sub><i>(Interlinked)</i></sub> <b>Operator</b> command: gives any player permission to execute all Interlinked commands, including creating, managing and deleting teams, even if they are not a server operator.
  <br>
  <code><i>/interlinked operator <u>add/remove</u> <u>player</u></i></code>
  <br><br>
  Change Team <b>Name</b> Command: changes the team name for a certain team.
  <br>
  <code><i>/interlinked set <u>teamName</u> <u>newTeamName</u></i></code>
  <br><br>
  Change Team <b>Leader</b> Command: changes the team leader for a certain team.
  <br>
  <code><i>/interlinked set <u>teamName</u> <u>newTeamLeader</u><sub>(player)</sub></i></code>
  <br><br>
  <b>List All Players in Team Command</b>: lists all players in a certain team.
  <br>
  <code><i>/interlinked list_players_in_team <u>teamName</u></i></code>
  <br><br>
  <b>List All Teams Command</b>: lists all active Interlinked teams.
  <br>
  <code><i>/interlinked list_all_teams</i></code>
  <br><br>
  <b>Get Team Data Command</b>: prints the settings for a certain team.
  <br>
  <code><i>/interlinked get_data <u>teamName</u></i></code>
  <br><br>
  <b>Delete Team Command</b>: deletes a team. (this is irriversable!)
  <br>
  <code><i>/interlinked delete <u>teamName</u></i></code>
  <br><br>
  <b>Disband All Teams Command</b>: deletes and disbands all Interlinked teams. (this is irriversable, use with caution!)
  <br>
  <code><i>/interlinked disband_all_teams</i></code>
</details>

<hr>
</div>

Created by Dillon8775. All rights reserved unless explicitly stated.