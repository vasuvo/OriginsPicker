# OriginsPicker

A small Paper plugin that makes the Orb of Origin in [Origins-Reborn](https://modrinth.com/plugin/origins-reborn)
ask for every layer, for example an element and a race, instead of only the first.

Made for the ATDisc server, where Origins has a default for each layer. The orb clears all layers and
opens the picker for the first one. As soon as that is chosen, Origins gives the player the default for
the others, so nobody could ever pick a race.

While a player is picking, this plugin turns those defaults down. Origins then opens the next picker
itself. Leaving halfway is fine: Java players continue where they were when they come back. Bedrock players get
the defaults for what they hadn't chosen, because a form during their join gets them kicked.

No config and no commands. Needs Origins-Reborn 2.10.11 and Paper 26.3. Build: `./gradlew build`.
