<p align="center"><img src="assets/fork-icon.png" alt="App icon" width="160" height="160" /></p>

# Metrolist (SeveriT's fork)

A personal fork of [Metrolist](https://github.com/MetrolistGroup/Metrolist), the Material Design YouTube Music client, with a few player and navigation tweaks. It is kept in sync with upstream, so it has all of Metrolist's features too.

> [!WARNING]
> Using Metrolist to access YouTube Music may violate YouTube's Terms of Service. You use it at your own risk.

## Changes in this fork

- **Smart shuffle:** a third shuffle mode that mixes recommendations into playlists and albums
- **Add to playlist** button in the player's button group (in place of the sleep timer); shows a check if the song is already saved
- **Player layout:** play controls centred between progress bar and bottom row; Repeat before Lyrics
- **Landscape player:** progress bar at the vertical centre
- **Fullscreen lyrics:** ··· becomes Next track
- Shorter progress bar handle
- **Pill navbar:** Home, Library and Search in one pill, with an action button per page
- **Navbar stays visible** on albums, artists, playlists and History
- **Rounded page corners** under the top bar
- **Queue:** tap jumps to a song, long press selects
- **Pinned playlists:** pin playlists to the top of Library and long-press to drag them into order
- **Spotify-style explicit badge**
- **New releases for you:** weekly playlist from your top artists, every Friday (Settings → Auto playlists)
- **Top 100:** each play counts up to 5 minutes, so long album videos don't top the list
- In-app updater off (different signing key)

## Install

There are no prebuilt releases; build the Android app yourself:

```
./gradlew :androidApp:assembleStandardRelease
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
