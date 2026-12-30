# Override Connect

Override Connect lets your devices communicate and work together, for example your phone and your computer.

## Features

- **Shared clipboard**: copy and paste between your phone and your computer (or any other device).
- **Notification sync**: read and reply to your Android notifications from the desktop.
- **Share files and URLs** instantly from one device to another.
- **Multimedia remote control**: use your phone as a remote for Linux media players.
- **Virtual touchpad**: use your phone screen as your computer's touchpad and keyboard.

All of this without wires, over the existing Wi-Fi network, using TLS encryption.

## About this app

Override Connect is a native Android app for connecting and sharing between devices.

## Architecture and documentation

The Android UI is implemented with **Jetpack Compose** (single-activity main flow with AndroidX Navigation 3, Compose-only plugin screens and Compose preferences). The only remaining UI XML is the `RemoteViews` layout required by the home-screen widget, plus platform XML resources (IME keyboard definition, manifest, strings, drawables, etc.).

Technical documentation lives in [`docs/`](docs/README.md):

- [Architecture](docs/compose-architecture.md)
- [Compose components catalog](docs/compose-components.md)
- [Screens and navigation](docs/screens-and-navigation.md)
- [Plugins](docs/plugins.md)
- [Development, build and testing](docs/development.md)

To build and verify:

```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
./gradlew lintDebug
```

## Contributing

Issues and pull requests are welcome in the project repository:
[github.com/christopher-two/kdeconnect-android-expressive](https://github.com/christopher-two/kdeconnect-android-expressive).

## License

[GNU GPL v2](https://www.gnu.org/licenses/gpl-2.0.html) and [GNU GPL v3](https://www.gnu.org/licenses/gpl-3.0.html). See [`COPYING`](COPYING) and [`LICENSES/`](LICENSES/) for the full license texts. Copyright and license notices in the source files are preserved.
