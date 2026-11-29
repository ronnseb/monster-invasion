# Monster Invasion – Tower Defense

A 2D tower defense game developed using Scala and ScalaFX. Defend against waves of enemies by placing towers, upgrading their abilities, and managing resources.

<img width="1647" height="942" alt="image" src="https://github.com/user-attachments/assets/142bb0d9-b056-4397-b6cd-69c8b9fcd1a6" />

### Gameplay

### Tower Upgrades
<img width="192" height="76" alt="image" src="https://github.com/user-attachments/assets/c1e0f796-52bd-477b-bc31-f61636447c86" />
<img width="210" height="67" alt="image" src="https://github.com/user-attachments/assets/f49dfad6-a88f-4a19-9295-926731065a68" />
<img width="192" height="81" alt="image" src="https://github.com/user-attachments/assets/337aea1f-eb09-4e9e-aa4f-3c0ed2c7bcc8" />

### Combat
<img width="622" height="348" alt="image" src="https://github.com/user-attachments/assets/37d179a2-8a9e-4f07-9506-c17427e93e46" />

## Features

- Three tower types: Archer, Wizard, and Totem.
- Three enemy types: Slime, Ghost, and King Slime.
- Tower upgrades with three levels.
- Increasingly challenging enemy waves.
- Projectile attacks, area damage, and tower buffs.
- Resource management and tower selling.

## Technologies

- Scala
- ScalaFX / JavaFX
- uPickle
- JSON

## Implementation

- MVC architecture.
- JavaFX AnimationTimer game loop.
- Grid-based enemy movement.
- Distance-based tower targeting.
- AABB collision detection.
- JSON-based game configuration.

## Known Limitations

- Some tower range and buff calculations need refinement.
- Animation timing is not fully consistent.
- Enemy movement follows predefined paths.

## Future Improvements

- Implement A* pathfinding.
- Add more towers, enemies, and maps.
- Improve animations and targeting mechanics.

## Running the Game

Run the project using the configured Scala build environment.
