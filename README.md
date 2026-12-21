[//]: # (This is a link to the raw location so that the image can be displayed from pages like Modrinth)
![Advanced portals](https://raw.githubusercontent.com/sekwah41/Advanced-Portals/refs/heads/main/docs/logo.png)

An advanced portals plugin designed to have a wide range of features which are easy to use. It adds a bunch of commands to create and edit portals and destinations.

# Usage

Check out the [Tutorial](https://advancedportals.sekwah.com/docs/intro), [List of Commands](https://advancedportals.sekwah.com/docs/commands), and [List of Portal Tags](https://advancedportals.sekwah.com/docs/portal-tags).

To be clear, the main target for this plugin is 1.13+ spigot. If you find any issues or inconsistencies with other versions please raise an issue!

# Download
**Note:** Please make sure you download the right version for the right loader and mc version.

Also the proxy plugin for both velocity as well as bungee is contained within the jar files.

- [Modrinth](https://modrinth.com/plugin/advanced-portals)
- [Bukkit](https://dev.bukkit.org/projects/advanced-portals)
- [Spigot](https://www.spigotmc.org/resources/advanced-portals.14356/)
- [Curseforge](https://www.curseforge.com/minecraft/bukkit-plugins/advanced-portals)
- [Codeberg (Source Code)](https://codeberg.org/Sekwah/advanced-portals/)

# Environment Configuration
The `.env.example` file is used to specify environments like `spigot`, `legacyspigot`, `forge-1-18`, and `neoforge-26-4-1`. Copy this file and rename it to `.env`, then uncomment the environments you want to run locally.

The `neoforge-26-4-1` module targets Minecraft 26.4.1 with NeoForge 26.4.1.4-beta. Cloche 0.19.16 uses the Gradle 9.4 wrapper. Install JDK 25 for the Minecraft toolchain.

```sh
TARGET_MODULE=neoforge-26-4-1 ./gradlew :neoforge-26-4-1:build
```

# Pre-commit Checks
Pre-commit checks are configured in `.github/workflows/pre-commit-check.yaml`. The `pre-commit` tool is used for code consistency. If this is not run it will be automatically applied once pr's are merged so please do not make reformatting pr's or reformat any files you are working on heavily.

# Release Process
The release process is managed using `release-please` as configured in `.github/workflows/release-please.yml`.

# Snapshot Builds
Snapshot builds are defined in the workflow `.github/workflows/snapshots.yml`.

# Code Formatting
Code formatting is handled using `.clang-format` and `.clang-format-ignore` for ignored files. Though there seem some odd consistencies on different operating systems currently.

# Contributing
Please ensure that your commits are in the following style for PR's

https://www.conventionalcommits.org/en/v1.0.0/

Also if you could, please run `pre-commit run --files ...` or `pre-commit run --all-files` to ensure that the code is formatted correctly.
You will need to have clang-format installed for this to work.

## Types available
* **build**: Changes that affect the build system or external dependencies
* **ci**: Changes to our CI configuration files and scripts
* **docs**: Documentation only changes
* **feat**: A new feature
* **fix**: A bug fix
* **perf**: A code change that improves performance
* **refactor**: A code change that neither fixes a bug nor adds a feature
* **style**: Changes that do not affect the meaning of the code (white-space, formatting, missing semi-colons, etc)
<!---
We don't currently do tests. But in case.
 * **test**: Adding missing tests or correcting existing tests
-->

## Scopes available
The scopes available should be the specific modules being worked on. E.g. core, spigot, docs

## Documentation
That is handled on the [website](https://github.com/sekwah41/Advanced-Portals/tree/website) branch.

At some point I may merge this onto this branch to try to push for documentation changes with new features, though for now this works.
