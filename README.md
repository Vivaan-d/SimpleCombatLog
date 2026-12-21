# SimpleCombatLog

hi
I asked copilot to summarize for the readme, it didn't listen

## how to build

- download file
- ./gradlew build (linux)
- ./gradlew.bat build (windows)

The mod is very simple.

- CombatLogMod (main class): Registers allow damage event, leave event and end server tick event for combat manager
- CombatManager (Other class): creates a map for all combat stuff, hooks on the onDamage event to place people in combat, watching server tick to reduce the time and expire it and the leave event kills and resets.

open a pull req if u want to improve something (including this readme)


## fabric setup

For setup instructions, please see the [Fabric Documentation page](https://docs.fabricmc.net/develop/getting-started/creating-a-project#setting-up) related to the IDE that you are using.

## License

license is the WTFNMFPL (LICENSE.md)
