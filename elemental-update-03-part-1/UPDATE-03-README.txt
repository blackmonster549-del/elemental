Elemental — Update 03: six elemental classes

Install:
1. Back up your current repository.
2. Extract BOTH ZIP parts into the repository root and allow folders to merge.
3. Keep your existing build.gradle; this update changes only src/.
4. Build and launch the mod, then test each class book in a creative world.

Added class books:
- Pyromancer (fire)
- Hydro (water)
- Cryo (ice)
- Electro (lightning)
- Terra (earth)
- Techno (technology)

Each new class has a weapon, four armor pieces, three skill orbs and a class-specific ultimate.
The original Warrior/Ranger/Mage/Rogue enum values and books remain to preserve existing worlds and player data.
New class armor and weapon item art currently reuses existing elemental textures as placeholders; bespoke textures can be added in a later art pass.

Important: source JSON files were validated. A Gradle build could not be run in this environment because the project wrapper/settings and Gradle executable are not available here. Please run the build locally before publishing the update.
