# eco.gg

eco.gg is a focused Wynncraft mod based on the original [fuy.gg repository](https://github.com/Essentuan/fuy.gg). It carries forward selected territory-economy tools and tower-stat features, rather than the full feature set of fuy.gg.

## Supported features

- **Territory economy menu:** inspect territory production, storage, costs, upgrades, treasury bonuses, and guild-wide totals.
- **Territory search and filters:** search, pin territories, and use quick-access filters to narrow the territory list.
- **Tower statistics and war history:** print war duration, average DPS, and initial/final tower stats when a war ends; retain results for later review.
- **Queued-territory markers:** show beacons and outlines for queued territories. The countdown and War Info overlays are omitted, and the Wynntils War Horn is disabled.
- **War configuration:** configure the supported features in the War tab.

## Commands

- `/ecogg config` (alias: `/ecogg cf`) — open the configuration screen.
- `/ecogg wars <filter>` — count recorded wars matching a filter.
- `/ecogg wars details <filter>` — show matching war results, three per page.
- `/ecogg wars details page <page> <filter>` — show a specific results page.

## Requirements

- Minecraft 1.21.11
- Fabric Loader 0.20.1 or newer
- Fabric Language Kotlin 1.13.7 or newer (Kotlin 2.2.21)
- Wynntils 4.2.23 or newer

## Credits

eco.gg is based on the original [fuy.gg project by Essentuan](https://github.com/Essentuan/fuy.gg). Credit for the original project and its work belongs to its original contributors.