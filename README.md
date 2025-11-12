# Next Level Spleef Plugin

A feature-rich Minecraft Spleef minigame plugin for Paper 1.21.1+

## Features

### Core Gameplay
- **Multiple Arenas**: Create and manage unlimited Spleef arenas
- **Automatic Game Management**: Games start automatically when enough players join
- **Spectator Mode**: Eliminated players become spectators
- **Arena Regeneration**: Arenas automatically regenerate after each game
- **Customizable Settings**: Configure min/max players, countdown times, and more

### Power-Ups System
- **Double Jump**: Jump twice in the air for mobility advantage
- **Speed Boost**: Move faster to avoid falling
- **Multi-Break**: Break multiple blocks at once in a radius
- **Freeze**: Freeze nearby players temporarily

### Statistics & Leaderboards
- **Player Stats**: Track wins, losses, games played, and win rate
- **Leaderboard**: View top players ranked by wins
- **Persistent Storage**: Stats are saved and persist across server restarts

### Arena Features
- **Flexible Arena Setup**: Define arena boundaries with corner positions
- **Custom Spawn Points**: Set multiple spawn points for players
- **Death Zone**: Configure the Y-level where players are eliminated
- **Lobby System**: Waiting area for players before game starts
- **Material Customization**: Choose which floor material to use

## Commands

### Player Commands
- `/spleef join <arena>` - Join a Spleef game
- `/spleef leave` - Leave your current game
- `/spleef list` - List all available arenas
- `/spleef stats [player]` - View player statistics
- `/spleef leaderboard` - View the top 10 players

### Admin Commands
- `/spleefadmin create <name>` - Create a new arena
- `/spleefadmin delete <arena>` - Delete an arena
- `/spleefadmin setlobby <arena>` - Set lobby spawn location
- `/spleefadmin setspectator <arena>` - Set spectator spawn location
- `/spleefadmin addspawn <arena>` - Add a player spawn point
- `/spleefadmin setcorner <arena> <1|2>` - Set arena boundaries
- `/spleefadmin setdeathzone <arena>` - Set the elimination Y-level
- `/spleefadmin enable <arena>` - Enable an arena
- `/spleefadmin disable <arena>` - Disable an arena
- `/spleefadmin info <arena>` - View arena configuration
- `/spleefadmin stop <arena>` - Force stop a game
- `/spleefadmin reload` - Reload plugin configuration

## Permissions

### Player Permissions
- `spleef.play` - Allows playing Spleef (default: true)
- `spleef.join` - Allows joining games (default: true)
- `spleef.leave` - Allows leaving games (default: true)
- `spleef.vip` - VIP features access (default: false)

### Admin Permissions
- `spleef.admin` - Full admin access (default: op)
- `spleef.admin.create` - Create arenas (default: op)
- `spleef.admin.delete` - Delete arenas (default: op)
- `spleef.admin.edit` - Edit arenas (default: op)
- `spleef.admin.reload` - Reload configuration (default: op)
- `spleef.admin.start` - Force start games (default: op)
- `spleef.admin.stop` - Force stop games (default: op)

## Setup Guide

### Creating Your First Arena

1. **Create the arena**:
   ```
   /spleefadmin create myarena
   ```

2. **Set the lobby location** (where players wait):
   ```
   /spleefadmin setlobby myarena
   ```

3. **Set spectator spawn** (where eliminated players go):
   ```
   /spleefadmin setspectator myarena
   ```

4. **Add spawn points** (where players start the game):
   ```
   /spleefadmin addspawn myarena
   ```
   Add at least 2-8 spawn points around your arena floor

5. **Set arena boundaries** (the playing area):
   - Stand at one corner: `/spleefadmin setcorner myarena 1`
   - Stand at opposite corner: `/spleefadmin setcorner myarena 2`

6. **Set death zone** (Y-level where players are eliminated):
   ```
   /spleefadmin setdeathzone myarena
   ```
   Stand at the Y-level below the arena floor

7. **Enable the arena**:
   ```
   /spleefadmin enable myarena
   ```

8. **Verify configuration**:
   ```
   /spleefadmin info myarena
   ```

### Building Tips

- Build your arena with snow blocks, ice, or packed ice
- Make sure there's empty space below the arena for players to fall
- Create a lobby area near the arena entrance
- Add a spectator platform with a good view of the action
- Test the arena thoroughly before making it public

## Configuration

### config.yml

```yaml
game:
  min-players: 2              # Minimum players to start
  max-players: 8              # Maximum players per game
  countdown-time: 10          # Countdown before game starts
  max-game-time: 300          # Maximum game duration in seconds
  enable-powerups: true       # Enable power-up system
  powerup-spawn-chance: 0.15  # Chance to get powerup on block break
  enable-stats: true          # Enable statistics tracking
  broadcast-winner: true      # Broadcast winner to entire server

arena:
  default-floor-material: SNOW_BLOCK
  regenerate-on-end: true     # Regenerate arena after game
  fall-damage: false          # Enable/disable fall damage
  pvp-enabled: false          # Enable/disable PvP
  block-place: false          # Allow block placement
  item-drop: false            # Allow item dropping
  item-pickup: false          # Allow item pickup

powerups:
  double-jump:
    enabled: true
    duration: 10              # Duration in seconds
  speed:
    enabled: true
    duration: 8
    amplifier: 2              # Speed level (1-3)
  multi-break:
    enabled: true
    duration: 5
    radius: 1                 # Blocks around the broken block
  freeze:
    enabled: true
    duration: 3               # How long players are frozen
```

## Building

### Requirements
- Java 21 or higher
- Gradle 8.0+

### Build Instructions

```bash
# Clone the repository
git clone https://github.com/Noctivag/Minecratf-Spleef.git
cd Minecratf-Spleef

# Build the plugin
./gradlew shadowJar

# The compiled plugin will be in build/libs/
```

## Installation

1. Download the latest release or build from source
2. Place the JAR file in your server's `plugins` folder
3. Restart your server
4. Configure the plugin in `plugins/NextLevelSpleef/config.yml`
5. Create your first arena using the setup guide above

## Compatibility

- **Server Software**: Paper 1.21.1+
- **Java Version**: 21+
- **Dependencies**: None required

## Support

For issues, questions, or feature requests:
- Open an issue on [GitHub](https://github.com/Noctivag/Minecratf-Spleef/issues)
- Check the wiki for detailed documentation

## License

This project is licensed under the MIT License.

## Credits

Developed with ❤️ by NextLevel

---

**Enjoy your Next Level Spleef experience!**
