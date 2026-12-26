<p align="center">
  <img src="docs/images/bedrockcracker-logo.png" alt="BedrockCracker logo" width="230">
</p>

<h1 align="center">BedrockCracker</h1>

<p align="center">
  A Java tool for manipulating Minecraft Java Edition world-level RNG to obtain a bedrock item.
</p>

<p align="center">
  <a href="https://github.com/Estolit/BedrockCracker/releases"><img src="https://img.shields.io/badge/Minecraft%20Java-1.5%E2%80%931.7%20supported-3C8527" alt="Minecraft Java 1.5 to 1.7 supported"></a>
  <img src="https://img.shields.io/badge/build-Maven-C71A36?logo=apachemaven&logoColor=white" alt="Built with Maven">
  <a href="https://github.com/Estolit/BedrockCracker/blob/main/LICENSE"><img src="https://img.shields.io/badge/license-MIT-blue.svg" alt="MIT License"></a>
</p>

---

## Overview

**BedrockCracker** is a Java desktop application that helps players manipulate Minecraft Java Edition's world-level random number generation (RNG) to determine End pillar generation configurations as part of a method for obtaining a bedrock item.

With a proper in-game setup, it can help the user generate an End pillar in any location, with a desired height and width.

Different game versions, setups and approaches might require different configurations, that can be saved as profiles to be later loaded back.

It provides two ways of simulating the mob spawning algorithm, either by completely disabling it (by building mob switches for every mobtype) or by generating reusable data files from schematics taken of the in-game setup.

## Screenshots

<table>
  <tr>
    <td align="center" width="50%">
      <img src="docs/images/settings-view.png" alt="Overall view of the settings tab" width="100%">
      <br><em><strong>Customizable settings.</strong> Configure every parameter in every possible way, to suit every world and every location inside it.</em>
    </td>
    <td align="center" width="50%">
      <img src="docs/images/load-profile.png" alt="Loading a profile" width="100%">
      <br><em><strong>Save your settings.</strong> Save a profile containing your settings that you can load at any time, to give yourself a pause.</em>
    </td>
  </tr>
  <tr>
    <td align="center" width="50%">
      <img src="docs/images/save-design.png" alt="Saving a design" width="100%">
      <br><em><strong>Avoid mob switches.</strong> Provide the program with a schematic of your setup and save a reusable design file. It will simulate the mob spawning algorithm so you don't have to disable it.</em>
    </td>
    <td align="center" width="50%">
      <img src="docs/images/reversal-view.png" alt="Overall view of the reversal tab" width="100%">
      <br><em><strong>Use hopper coordinates.</strong> Avoid having to reconstruct part of your setup by hand every time you want to test it. Enter the hopper coordinates, they will get saved into the profile too!</em>
    </td>
  </tr>
</table>

## Supported Minecraft versions

The current supported range is **Minecraft Java Edition 1.5–1.7**. The goal is to expand coverage to **1.0–1.8**. Planned versions are not yet supported; check this table and the release notes for the status of each release.

## Getting started

### Requirements

- Minecraft Java Edition.
- Run BedrockCracker and Minecraft Java Edition using the same Java version.

### Download a release

1. Open the [BedrockCracker releases page](https://github.com/Estolit/BedrockCracker/releases).
2. Download the application package attached to the release.
3. Follow any release-specific instructions. If the release provides a runnable JAR, launch it with:

   ```bash
   java -jar BedrockCracker-X.X.X.jar
   ```

   Replace `X.X.X` with the BedrockCracker version (Shown in the name of the downloaded file).

### Build from source

Clone the repository and build it with Maven:

```bash
git clone https://github.com/Estolit/BedrockCracker.git
cd BedrockCracker
mvn clean package
```

Maven writes build output to `target/`. The compiled program JAR can be found there, and should be allocated together with the `designs` folder and the `Profiles` file, inside `BedrockCracker/`.

## Usage workflow

The exact procedure depends on the Minecraft version and the design you are using. To simply test and use the available setups:

1. **Choose a compatible Minecraft version**. Ideally choose the version where you want to get the bedrock item by yourself.
2. **Choose a design.** Make sure it is compatible with the selected Minecraft version.
3. **Prepare the setup.** Download the corresponding world file. Choose the setup you want to use if there is more than one.
4. **Select the profile.** Select the corresponding profile in the BedrockCracker tool, all settings will be filled automatically so that you don't have to!
5. **Go ahead!** Follow the design specific instructions, found in the documentation. You should hopefully get a bedrock item!

For a walkthrough, see the following tutorial YouTube play-list: "Insert link"

## Profiles and design files.

### Profiles

Profiles are intended to store complete BedrockCracker configurations. Use them to keep different worlds, locations, and setup configurations organized without having to recreate each configuration manually.

### Designs

BedrockCracker has a mob spawning simulation, it can be used to avoid building a mob switch for every mob type, and can be used by importing Schematica mod schematics and saving a design file. Designs are associated with compatible Minecraft versions, a default delay value and the amount of calls its instant-wire makes to the world random instance.

## Dependencies and acknowledgements

BedrockCracker uses the following third-party libraries:

- [LattiCG](https://github.com/mjtb49/LattiCG) — Java RNG reversal library; MIT License.
- [Jackson](https://github.com/FasterXML/jackson) — JSON processing; Apache License 2.0.
- [FlatLaf](https://github.com/JFormDesigner/FlatLaf) — Swing look and feel; Apache License 2.0.

These libraries remain under their respective licenses. The MIT license for BedrockCracker does not replace or change the licenses of third-party components. When redistributing a package that includes third-party libraries, retain the applicable copyright, license, and notice files. See [THIRD-PARTY-NOTICES.md](THIRD-PARTY-NOTICES.md).

## Bug reports and feedback

Found a problem or have an idea? Open an [issue](https://github.com/Estolit/BedrockCracker/issues). When reporting a bug, include (where possible):

- The BedrockCracker release you are using.
- The Minecraft Java Edition version selected.
- Your Java version and operating system.
- The steps needed to reproduce the issue and any relevant error output.

Please avoid attaching private worlds or information you do not have permission to share.

## License

BedrockCracker is distributed under the **MIT License**. You may use, copy, modify, merge, publish, distribute, sublicense, and/or sell copies of the project, subject to the conditions in the [LICENSE](LICENSE) file.

The MIT License applies to the BedrockCracker project code. Third-party dependencies retain their own licenses; see [THIRD-PARTY-NOTICES.md](THIRD-PARTY-NOTICES.md).

## Disclaimer

BedrockCracker is an independent community project. It is not affiliated with, endorsed by, or approved by Mojang or Microsoft.

**NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.**

Minecraft is a trademark of Mojang AB and/or its affiliates. BedrockCracker is not an official Minecraft product. See the [Minecraft Usage Guidelines](https://www.minecraft.net/en-us/usage-guidelines) for rules on using the Minecraft name, brand, and game assets.
