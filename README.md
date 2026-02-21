[![MCAdminGUI](https://img.shields.io/hangar/dt/MCAdminGUI?link=https%3A%2F%2Fhangar.papermc.io%2FSdaminer%2FMCAdminGUI&style=for-the-badge)](https://hangar.papermc.io/Sdaminer/MCAdminGUI)
# MCGuiMap

A Minecraft plugin that provides an admin GUI for server management. Admins can view player locations, see a map of the server, control players, and view structures. Compatible with Geyser for Bedrock clients.

## Features

- **View Players**: See online players and teleport to them.
- **View Map**: Display a chunk-based map around the admin's location.
- **Control Players**: Select players to teleport them to you or kick them.
- **View Structures**: List available structure types.

## Installation

1. Build the plugin: `mvn clean package`
2. Copy the resulting JAR from `target/` to your server's `plugins/` folder.
3. Restart the server.

## Usage

- Use `/adminmap` command (requires `mcguimap.admin` permission, default for ops).
- Opens a GUI menu with options for each feature.

## Compatibility

- Works with Spigot/Paper 1.21+
- Compatible with Geyser for Bedrock Edition clients.

## Development

- Requires Java 21
- Uses Maven for build management
