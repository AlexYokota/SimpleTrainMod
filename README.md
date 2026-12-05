<h1>
  <img src="preview.png" width="72" align="middle" alt="Simple Train icon">
  Simple Train
</h1>

A Necesse mod that adds a rideable train: a locomotive for your minecart tracks that pulls up to eight cargo and passenger wagons.<br>
**[Steam Workshop](https://steamcommunity.com/sharedfiles/filedetails/?id=3801507565)** · Java · Gradle

## Overview

Minecart tracks in Necesse carry a single cart. Simple Train turns them into a rail line: craft a locomotive, fill its wagon slots with cargo wagons and passenger wagons, put it on a track and ride. The wagons spawn behind the locomotive and follow its exact path through curves and junctions. Cargo wagons carry their own 20-slot inventory that you open straight from the wagon, and passenger wagons let other players hop on and off while the train is moving.

![A locomotive pulling three cargo wagons and two open wagons over a track bridge](preview1.png)

*A locomotive with its wagons on the track.*

![The inventory of a cargo wagon opened by interacting with it](preview2.png)

*Interacting with a cargo wagon opens its own 20-slot inventory.*

![The locomotive configuration window with its wagon slots](preview3.png)

*Right-clicking the locomotive in your inventory opens the window where you choose which wagons it pulls.*

## Features

- **Locomotive.** Placed on minecart tracks and ridden like a mount. It accelerates, brakes with particles and sound, and follows the track layout including curves
- **Up to 8 wagons.** The locomotive item has 8 wagon slots. Only wagon items fit into them
- **Cargo wagons.** Every wagon has its own 20-slot inventory that is stored inside the wagon item, so the contents travel with it
- **Passenger wagons.** Players interact with a wagon to board it and interact again to get off
- **Wagons follow the locomotive.** Each wagon follows the path the locomotive actually drove, so a long train takes curves the way a real one does
- **Configuration is kept.** The wagon setup is saved with the locomotive item, so when a locomotive is picked up again it keeps its wagons
- **Safe by default.** Wagons cannot be hit or pushed, and the locomotive can only be damaged by players using tools and by explosions
- **Craftable.** Locomotive, cargo wagon and passenger wagon are each crafted at an iron anvil
- **Built for multiplayer.** Wagons are spawned and removed by the server, and their position is synced to every client

## How it works

The mod is a locomotive that owns a path history and a set of wagon mobs that read from it. The locomotive does the movement, the wagons only follow.

```mermaid
flowchart LR
    Config["Wagon slots on the locomotive item"] --> Spawn["Server spawns one wagon mob per filled slot"]
    Move["Locomotive moves along the track"] --> Trail["TrailRecorder stores the travelled path"]
    Trail --> Follow["Each wagon reads the path at its own distance behind"]
    Spawn --> Follow
```

### Moving along the track

`LocomotiveMob` replaces the vanilla movement step with its own `tickCollisionMovement`. On a `MinecartTrackObject` (trap tracks are excluded) it asks the track for its `MinecartLines`, finds the current `MinecartLinePos` and progresses along the lines with a speed that accelerates toward the rider's input, brakes when the rider reverses, and turns around when the speed drops below zero. Off the tracks it stops and falls back to normal collision movement. The speed and direction are part of the movement packet, so every client animates the same train.

### Wagons follow a recorded path

`TrailRecorder` keeps a list of position samples keyed by the total distance the locomotive has travelled, and trims it to the length of the longest possible train. A wagon in slot `n` asks for the sample `(n + 1) * 48` units behind the locomotive, interpolates between the two nearest samples and places itself there with the sample's direction. Because the wagons read a history instead of chasing the one in front, they never drift apart or cut corners, and the whole train stays in step at any speed.

### Wagons are driven by the item

The locomotive item implements the game's internal inventory interface with 8 slots, and a custom `WagonContainerSlot` only accepts items that implement `WagonItemInterface`. On the server, `reconcileWagons` runs whenever the slots change: a filled slot without a wagon spawns the mob named by `getWagonMobStringID`, and an emptied slot removes it. When the standing locomotive is destroyed it drops itself as an item with the configured wagons written back into it.

### Cargo inventories

`CargoWagonItem` extends the game's `PouchItem`, so the 20 slots live inside the item and move with it. Interacting with a `WagonMob` makes the server write the wagon's inventory into a packet and open `WagonCargoContainer` for the player. The container saves the inventory back into the item in the locomotive's slot whenever it changes, and closes if the wagon or its slot disappears.

### Two ways to use the locomotive

`LocomotiveMountItem` is a `MountItem`, so the locomotive can be summoned as a mount (`LocomotiveMountMob`) when the player stands next to a track. It can also be placed on a track as a standing `LocomotiveMob` with a placement preview, which is saved with the world and can be boarded by interacting with it. Both share the same movement, trail and wagon logic through the `TrainLocomotive` interface.

## Installation

Subscribe on the [Steam Workshop page](https://steamcommunity.com/sharedfiles/filedetails/?id=3801507565) and Steam downloads the mod for you. Enable it in Necesse's mod list if it is not already enabled, then load your world.

**Multiplayer.** The mod has to be installed on the server as well as on the players' clients, because it adds new mobs, items and containers.

**Crafting.** All three items are crafted at an iron anvil for 50 logs of any type, 50 iron bars and 50 copper bars each.

**Using it.**

1. Craft a locomotive and the wagons you want.
2. Right-click the locomotive in your inventory and put wagons into its slots.
3. Place the locomotive on a minecart track, or use it as a mount while standing next to one.
4. Interact with the locomotive to ride it. Interact with a cargo wagon to open its inventory, or with a passenger wagon to board it.

## Building from source

The build compiles against the game's own `Necesse.jar` and `lib` folder, so you need Necesse installed and a JDK. I build with JDK 12, while the code itself is compiled at Java 8 level. The Gradle wrapper is included, so no separate Gradle install is needed.

1. Set `gameDirectory` at the top of `build.gradle` to your Necesse install folder. The build stops with an error if it cannot find `Necesse.jar` there.
2. Point `JAVA_HOME` at your JDK and run the `buildModJar` task from the repository root. In PowerShell:

   ```powershell
   $env:JAVA_HOME = "C:\Program Files\Java\jdk-12.0.2"
   .\gradlew.bat buildModJar
   ```

   The mod jar is written to `build/jar/Simple Train.jar`.
3. To test the built mod without being subscribed to it on Steam, and to publish or update it, add a launch option to Necesse in Steam that points at the build output:

   ```
   -mod G:\path\to\SimpleTrain\build\jar
   ```

   When the game is started with that option, the in-game mod browser lets you upload the mod as a new Workshop item or update the existing one.

## Tech stack

- Java, compiled at source and target level 1.8
- Gradle build (wrapper included) that generates the mod info file and packages the mod jar
- Necesse modding API: custom mobs and mounts, mob containers and forms, internal inventory items, minecart track lines, recipe registration and texture loading
- Mod ID `thealmightylootius.simpletrain`