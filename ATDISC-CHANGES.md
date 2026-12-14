# What OriginsPicker changes in Origins-Reborn

OriginsPicker is our own plugin. It changes how Origins-Reborn (by cometcake575, MIT) behaves while the server runs; the
author's jar stays untouched.

Before updating Origins-Reborn, run `python tools/fork.py hooks OriginsPicker --jar <new jar>` in the ATDisc workspace. It
checks that everything this plugin uses is still there. How it works: `plugins/MODIFYING.md` in the workspace.

## C1: The orb asks for every layer

- **What:** After an Orb of Origin, players pick an element and then a race. Leaving halfway is remembered. The orb also no longer teleports the player to spawn.
- **Why:** Origins filled the race with the default (`humanoid`) as soon as the element was chosen, so the race picker never opened. That counted as a first choice, which teleports to spawn.
- **Since:** 1.0.0
- **Status:** active
- **When updating:** Use an orb: the race menu must open after the element. If the author fixed this, remove the plugin.

## Updates from the author

| Date | Author's version | Our version | Notes |
| :--- | :--- | :--- | :--- |
| 2026-12-14 | 2.10.11 | 1.0.0 | First version |
