[![Latest release](https://img.shields.io/github/release/plasmoapp/plasmo-voice.svg)](https://github.com/plasmoapp/plasmo-voice/releases/latest)
[![Discord](http://img.shields.io/discord/833693644501286993?label=Discord&style=flat&logo=discord)](https://discord.gg/uueEqzwCJJ)

<div align="center">
  <img src="https://imgur.com/3ccgCRz.png" alt="Plasmo Voice Logo">
  <div>
    <a href="https://modrinth.com/mod/plasmo-voice">Modrinth</a>
    <span> | </span>
    <a href="https://www.curseforge.com/minecraft/mc-mods/plasmo-voice">CurseForge</a>
    <span> | </span>
    <a href="https://github.com/plasmoapp/plasmo-voice">GitHub</a>
    <span> | </span>
    <a href="https://plasmovoice.com">Documentation</a>
    <span> | </span>
    <a href="https://plasmovoice.com/docs/addons/">Addons</a>
    <span> | </span>
    <a href="https://discord.com/invite/uueEqzwCJJ">Discord</a>
    <span> | </span>
    <a href="https://www.patreon.com/plasmomc">Patreon</a>
  </div>
</div>

## Available for all popular platforms

Paper, Folia, Fabric, and NeoForge servers are fully compatible with both Fabric and NeoForge clients.

To use voice chat, players must install the client-side mod for **Fabric** or **NeoForge**.
Players without the mod can still join the server and play as usual – they just won't have access to voice chat
features.

## Features

![](https://plasmovoice.com/landing/hud-icons.png)

![](https://plasmovoice.com/landing/player-icons.png)

![](https://plasmovoice.com/landing/voice-settings.png)

<img src="https://plasmovoice.com/landing/visualise-distance.gif" width="1280px" alt="Voice chat proximity and settings demonstration" />

<img src="https://plasmovoice.com/landing/rmb-scroll.gif" width="1280px" alt="Voice chat interface and controls demonstration" />

## Client features

**Audio Quality & Processing**

- RNNoise noise reduction
- OpenAL sound engine with great 3D positioning
- Stereo audio sources
- Smooth volume transitions
- HRTF for more accurate 3D positioning
- Voice recording in Replay Mod and Flashback with [pv-addon-replaymod](https://modrinth.com/mod/pv-addon-replaymod) and [pv-addon-flashback](https://modrinth.com/mod/pv-addon-flashback)

**Immersion & Realism**

- Optional sound occlusion (muffles voices through blocks)
- Optional directional audio sources (quieter if the speaker is not facing you)
- [Sound Physics Remastered](https://modrinth.com/mod/sound-physics-remastered) compatibility with [pv-addon-soundphysics](https://modrinth.com/mod/pv-addon-soundphysics)

**Controls & Interaction**

- Adjustable voice chat distance
- Choose between Push to Talk or Voice Activation
- Hold **RMB** while looking at a player and use the scroll wheel to adjust their volume
- Voice distance visualization

**Devices & UI**

- Select input and output audio devices
- Configurable GUI icon positions
- Toggle player icon visibility
- Discord-like in-game overlay
- Microphone works on macOS with the official Minecraft launcher

![](https://plasmovoice.com/landing/keybindings.png)

Check out voice settings by pressing `V`.
*Make sure you have the right devices selected and your microphone is working.*

## Server features

**Audio & Performance**

- Opus codec for low bandwidth usage and high audio quality
- Configurable voice distance
- Scales across CPU cores on Linux for large servers (optional `SO_REUSEPORT`)

**Moderation & Control**

- Server-side muting via chat commands
- Option to kick players without the client mod installed
- Permissions support
- Vanish support
- Hide icons above players' heads server-wide (e.g. speaking or "mod not installed" icon)

**Compatibility & Networking**

- Works in singleplayer and Open to LAN
- BungeeCord and Velocity support with addons that work across servers (e.g. cross-server [groups](https://modrinth.com/mod/pv-addon-groups))

**Integration & Extensibility**

- PlaceholderAPI support
- [Advanced API](https://plasmovoice.com/docs/api/)

**Security**

- Encrypted voice communication

## Addons

[![Click to browse addons](.github/assets/addons.png)](https://plasmovoice.com/docs/addons/)

## Download

- [Plasmo Voice on Modrinth](https://modrinth.com/mod/plasmo-voice)
- [Plasmo Voice on CurseForge](https://www.curseforge.com/minecraft/mc-mods/plasmo-voice)
- [Releases](https://github.com/plasmoapp/plasmo-voice/releases/)

## Documentation

- [Documentation](https://plasmovoice.com)
