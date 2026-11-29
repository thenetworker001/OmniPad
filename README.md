# OmniPad

**A customizable virtual gamepad for controlling and playing games.**

OmniPad is an open-source project that aims to turn an Android device into a customizable game controller for games running on a desktop system.

The project consists of an Android application that provides the virtual controller and a desktop-side server responsible for receiving and handling controller input.

> 
> **Development Status: Early Development**
>
> OmniPad is actively being developed. Features, interfaces, and implementation details may change. It is not yet a stable or production-ready release.

## Current Status

OmniPad is currently in its early development stage.

The project currently has the following limitations:

- **Android Client:** Under development.
- **Server Support:** Currently Linux only.
- **Server Implementation:** The Linux server is currently provided as a script, not a standalone application with a graphical interface.
- **Other Platforms:** Windows and other desktop platforms are not currently supported.
- **Connectivity:** Currently supports manual connection setup only. Wi-Fi/LAN is the initial connection method, while USB and Bluetooth are planned for the future.

## Features and Goals

The long-term goal of OmniPad is to provide a flexible alternative to a physical gamepad through customizable virtual controls.

Planned capabilities include:

- **Flexible Connectivity** — Explore different connection methods, including Wi-Fi, USB, and Bluetooth.
- **Extensibility** — Support for additional desktop platforms and features.

These are project goals and may not all be available in the current development version.

## Project Structure

```text
OmniPad/
├── clients/
│   └── android/       # Android application
│
├── servers/
│   └── linux/         # Linux server script
│
├── docs/              # Project documentation
│
├── .gitignore
└── README.md
```

## Technologies

### Android Client
- Kotlin
- Jetpack Compose
- Android SDK

### Linux Server
- Currently implemented as a server script.
- Linux is the only supported desktop platform at this stage.

Additional technical details will be documented as development progresses.

## Development Roadmap

OmniPad is being developed incrementally, with the initial focus on establishing a reliable core experience.

Planned development goals include:

- [ ] **Initial Release (v1.0)** — Deliver a stable and usable core experience.

Development tasks and progress are tracked through [GitHub Issues](../../issues) and [Milestones](../../milestones).

## Future Plans

Possible areas of future development include:

- A graphical interface for the desktop server.
- Support for Windows and additional desktop platforms.
- USB and Bluetooth connectivity.
- Additional controller customization options.
- Further improvements to usability and compatibility.

These are future possibilities, not features currently available.

## Contributing

Contributions, suggestions, and bug reports are welcome.

If you are interested in contributing, feel free to open an Issue to discuss a bug, feature request, or improvement before submitting significant changes.

## License

This project is licensed under the MIT License. See the `LICENSE` file for details.
