# Multiplayer architecture — alpha.5

Previously every player's vanilla chunk position was anchored near the origin, even when their astronomical coordinates differed by billions of metres. Alpha.5 allocates a distinct local empty-space sector per active player, with anchors spaced 65,536 blocks apart; rebases occur beyond 8192 blocks. The server adjusts the stored astronomical offset when relocating a local player, keeping the absolute position intact. Entry and rejoin use server allocation; logout releases the slot. No additional dimension IDs are created per player.

This is isolation, not shared astronomical world simulation. Players in the same astronomical region still occupy distinct local sectors, cannot fly side by side in space, and should not build persistent structures in space. Surface dimensions are normal shared Minecraft worlds. Dedicated server startup and three representative dimension chunks are tested by CI; actual two-client travel/relog/landing tests remain required.

Next: spatially indexed shared sectors, stable frame ownership, transfer between nearby players, entity/projectile replication, persistent structures, and explicit migration. Avoid creating a second incompatible coordinate system.
