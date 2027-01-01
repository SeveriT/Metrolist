<p align="center"><img src="assets/fork-icon.png" alt="App icon" width="160" height="160" /></p>

# Metrolist (SeveriT's fork)

A personal fork of [Metrolist](https://github.com/MetrolistGroup/Metrolist), the Material Design YouTube Music client, with a few player and navigation tweaks. It is kept in sync with upstream, so it has all of Metrolist's features too.

> [!WARNING]
> Using Metrolist to access YouTube Music may violate YouTube's Terms of Service. You use it at your own risk.
>
> YouTube Music is only available in [some countries and regions](https://support.google.com/youtubemusic/answer/6313540). Metrolist does not change where your connection comes from, so YouTube's regional limits apply in the app too.

## Changes in this fork

- **Smart shuffle:** a third shuffle mode that mixes recommendations into playlists and albums
- **Add to playlist** button in the player's button group (in place of the sleep timer); shows a check if the song is already saved
- **Player layout:** play controls centred between progress bar and bottom row; Repeat before Lyrics
- **Landscape player:** progress bar at the vertical centre
- **Fullscreen lyrics:** ··· becomes Next track
- Shorter progress bar handle; no queue drag handle above the bottom row
- **Pill navbar:** Home, Library and Search in one pill, with an action button per page
- **Navbar stays visible** on albums, artists, playlists and History
- **Rounded page corners** under the top bar
- **Queue:** tap jumps to a song, long press selects
- **Pinned playlists and albums:** pin them to the top of Library, long-press to reorder
- **Spotify-style explicit badge**
- **New releases for you:** weekly playlist from your top artists, every Friday (Settings → Auto playlists)
- **Top 100:** ranked by listening time, each play capped at 10 minutes (YouTube-history plays at 3); plays under 30 s skipped; shows plays, average play and ranked time per song
- **History off icon** on the History button and in Search while that history is paused; long-press History to pause or resume
- **Swipe on a song:** right adds to queue, left plays next
- **Display density:** 80–120% in 5% steps
- **About:** fork owner listed above the creator; note app icon in the header
- In-app updater off (different signing key)

## Install

Download the APK from [Releases](https://github.com/SeveriT/Metrolist/releases/latest).

The app keeps Metrolist's package name, so it replaces the official app instead of installing next to it. Because the signing key differs, export a backup first (Settings → Backup and restore), uninstall the official app, install this one and restore the backup. Updates don't come through the app: check Releases for new versions.

### Build it yourself

```
./gradlew :androidApp:assembleFossRelease
```

See [docs/development.md](docs/development.md) for the setup (Java 25, Android SDK, NDK). Release builds are signed with the key set in `~/.gradle/gradle.properties` (`metrolist.signing.storeFile`, `.storePassword`, `.keyAlias`).

## Branches

- `custom` (default): Metrolist plus the changes above
- `main`: an unchanged copy of upstream Metrolist

## Credits

All credit for Metrolist goes to the [Metrolist team and contributors](https://github.com/MetrolistGroup/Metrolist#contributors). If you like the app, support the original project: [metrolist.cc](https://metrolist.cc).

## License

GNU General Public License v3.0, like Metrolist. See [LICENSE](LICENSE).
