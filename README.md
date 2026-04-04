# randomkits

This is a Minestom reimplementation of [lifesteal.rip](https://lifesteal.rip)'s "random kits" server.<br />
It was largely a hobby project, and vast swathes of it currently go unimplemented or unfinished.

# what _is_ done

Right now, it has the following features:
- Not really a gameplay feature, but the server is organized into plugins:
  - The main project (`src/`) has the core gameplay implemented
  - The `server` module has the server, which is responsible for running plugins & data management
  - The `fluids` module has a fluid implementation
- Map generation implemented
  - It isn't fully 1:1, it has inaccuracies (particularly due to the lack of 3D noise)
  - There is a "desert" map I was working on, but it's highly incomplete.
- Moving fluids
  - This uses a modified fork of the MinestomFluids library to update it to 1.21.11, and add functionality.
  - You can see this fork in the `fluids` module.
- Dropping items and picking them up.
- Random kits; items are given to the player on spawn and on death
  - Currently, special items are not implemented, and are not given to the player.
- The infrastructure for saving money in the purse is implemented, but the shop itself is not.

# what needs to be done

- [ ] Gameplay features:
  - [ ] Block breaking
  - [ ] Make ores give you gold/XP when you mine them
  - [ ] Special items; give them to the player, and let them be used.
  - [ ] Shop
  - [ ] Bank
  - [ ] Map clears
  - [ ] Ender chests
  - [ ] Foodstuffs
  - [ ] Enchantments
  - [ ] Auction house
- [ ] Various smaller features:
  - [ ] Coin flip
  - [ ] Glows?
  - [ ] Leaderboards
  - [ ] Crafting stairs and slabs for the house builders of the community
- [ ] Server features:
  - [ ] Tab and sidebar
  - [ ] Chat format
  - [ ] Staff chat
  - [ ] Moderation utilities
  - [ ] Periodic announcements
  - [ ] Chat games
  - [ ] Nametag display
  - [ ] Join/leave messages