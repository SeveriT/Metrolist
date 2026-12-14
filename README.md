<p align="center"><img src="assets/fork-icon.png" alt="App icon" width="160" height="160" /></p>

# Metrolist (SeveriT's fork)

A personal fork of [Metrolist](https://github.com/MetrolistGroup/Metrolist), the Material Design YouTube Music client, with a few player and navigation tweaks. It is kept in sync with upstream, so it has all of Metrolist's features too.

> [!WARNING]
> Using Metrolist to access YouTube Music may violate YouTube's Terms of Service. You use it at your own risk.

## Changes in this fork

- **Smart shuffle:** the shuffle button goes Off → Shuffle → Smart shuffle on playlists and albums, mixing YouTube Music recommendations in between your songs (how often is a setting). Album and playlist pages have a Smart button too.
- **Add to playlist** button next to ⋮ in the player, in portrait and landscape. It fills with a check when the song is already in one of your playlists.
- **Player layout:** the play and skip buttons sit centred between the progress bar and the bottom row, and Repeat comes before Lyrics in the button row
- **Landscape player:** the progress bar sits at the vertical centre of the screen
- **Fullscreen lyrics:** the ··· button becomes Next track
- A shorter progress bar handle
- **Navbar like Overclock and Overtime:** Home, Library and Search in one pill with an action button beside it, as wide as the mini player: a Speed Dial dice on Home (replaces the dice in the grid), New playlist on Library, Play on albums, playlists and podcasts, Radio on artists, and Shuffle on song lists and History. Search has no navbar, sound recognition replaces Home's shuffle button, and the mini player's Add to playlist button is off by default
- **Home, Library and Search stay visible** while browsing albums, artists, playlists, podcasts, song lists and History, so getting back takes one tap instead of several back swipes
- **Rounded page corners** under the top bar, like Overclock
- **Queue:** tapping a song jumps to it and a long press selects it; checkboxes only show while something is selected
- **Spotify-style explicit badge:** a solid rounded square with the E cut out
- **New releases for you:** a playlist that rebuilds every Friday with new songs from the artists you listen to most, plus other new releases from YouTube Music's New releases page (Settings → Privacy)
- The in-app updater is off, because these builds are signed with a different key than the official ones

## Install

There are no prebuilt releases; build the Android app yourself:

```
./gradlew :androidApp:assembleRelease
```

See [docs/development.md](docs/development.md) for the setup (Java 25, Android SDK, NDK). Release builds are signed with the key set in `~/.gradle/gradle.properties` (`metrolist.signing.storeFile`, `.storePassword`, `.keyAlias`).

The app keeps Metrolist's package name, so it replaces the official app instead of installing next to it. Because the signing key differs, uninstall the official app first, after exporting a backup in Settings → Backup and restore.

## Branches

- `custom` (default): Metrolist plus the changes above
- `main`: an unchanged copy of upstream Metrolist

## Credits

All credit for Metrolist goes to the [Metrolist team and contributors](https://github.com/MetrolistGroup/Metrolist#contributors). If you like the app, support the original project: [metrolist.cc](https://metrolist.cc).

## License

GNU General Public License v3.0, like Metrolist. See [LICENSE](LICENSE).
