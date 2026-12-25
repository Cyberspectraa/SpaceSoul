# SpaceSoul art direction

Owner request: items must look like vanilla Minecraft and not like AI-generated illustrations.

- Item sprites are explicit 16x16 pixel art with transparent backgrounds, readable silhouettes, small deliberately chosen palettes, restrained highlights and dark coloured outlines. Texture files use nearest-neighbor pixels, not antialiasing, gradients or photographic noise.
- Use consistent top-left light and restrained colour saturation. Materials should be recognizable at inventory scale. Test on both light and dark GUI backgrounds.
- Block textures remain 16x16 and tile without prominent seams; use recognizable clusters and deliberate details, not independent random pixels where avoidable.
- No generated illustrations or high-resolution AI art for ordinary mod item/block assets. Pixel patterns may be authored directly in code, as in tools/item-sprites.json; this is not a claim of human-artist provenance. Keep original asset source and inspect sprites in-game.
- Use vanilla visual language, not copied third-party textures without permission. Audio remains sourced, not generated.
- The two existing standalone items (Soul Core and titanium ingot) have been revised in 0.3.0-alpha.1; existing block palettes are not all redrawn in this milestone.
