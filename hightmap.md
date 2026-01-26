# Schematic to Heightmap Converter

## Installation & Setup

```bash
# Create virtual environment
python -m venv venv

# Activate (Linux/Mac)
source venv/bin/activate
# Activate (Windows)
venv\Scripts\activate

# Install dependencies
pip install nbtschematic matplotlib numpy
```

## Command Line Arguments

```bash
python script.py --file <schematic> [options]
```

### Required Flags:
- `--file, -f`: Path to .schematic file

### Optional Flags:
- `--version, -v`: Minecraft version (`1.7` or `1.8`, default: `1.8`)
- `--coords, -c`: player chunk coords `X Y Z` (default: `0 0 0`)
    - **Important**: X and Z are the **chunk coordinates** of the player chunk, Y is block coordinate of the bottom of the schematic
- `--name, -n`: Output JSON filename prefix (default: `customSetup`)
- `--plot, -p`: Plots a 3d render of the schematic heightmap.

### Examples:
```bash
# Basic usage
python script.py --file structure.schematic

# Specify coordinates and version
python script.py --file base.schematic --coords -20 64 -20 --version 1.7

# Custom output name
python script.py --file town.schematic --name flyingMachine --coords 100 70 100
```

## Schematic Requirements

### 1. **Size & Alignment**
- Must be **15 chunks square** (240×240 blocks)
- The **player's chunk** (where player stands) should be at the **exact center**
    - Center block coordinates: `(120, 120)` in the schematic
    - This ensures proper alignment when placed in-world

### 2. **Block Restrictions**
- **NO non-heightmap-affecting blocks** like:
    - Redstone dust/wire
    - Rails
    - Levers
    - Any "decorative" or "transparent" blocks
- **Only use solid blocks** that affect the heightmap:
    - Stone, dirt, wood, glass, etc.
    - Basically: anything that would stop a falling player

### 3. **Why These Restrictions?**
The program reads the **top non-air block** in each (x,z) column. If you have:
- Redstone at Y=64
- Stone at Y=63

The program sees Y=64 as the height, but Minecraft's heightmap ignores redstone, causing spawn mismatches.

### 4. **Verification**
To check your schematic:
```
# Run with --coords 0 0 0 first
python script.py --file test.schematic --coords 0 0 0

# Check the output JSON:
# - All local coordinates should be 0-15
# - Height values should match your terrain
# - SectionBase should be multiples of 16
```

## Output Files
- `heightmap_1.8.json`: For Minecraft 1.8+ (includes heightmap)
- `heightmap_1.7.json`: For Minecraft 1.7 (sectionBase only)


This Markdown file explains the key points:
1. Installation/setup commands
2. All command line flags with examples
3. **Crucial requirement**: Schematic must be 15×15 chunks with player at center
4. **Critical warning**: No non-heightmap blocks allowed (redstone, rails, etc.)
5. Simple verification steps