import argparse
import json
from nbtschematic import SchematicFile

import matplotlib.pyplot as plt
from mpl_toolkits.mplot3d import Axes3D  # needed for 3D plotting
import numpy as np

def parse_args():
    parser = argparse.ArgumentParser(description="Convert schematic to chunk heightmaps (read hightmap.md for details)")
    parser.add_argument("--file", "-f", type=str, required=True, help="Path to .schematic file")
    parser.add_argument("--version", "-v", type=str, default="1.8", choices=["1.7", "1.8"], help="Minecraft version")
    parser.add_argument("--coords", "-c", type=int, nargs=3, default=[0,0,0], metavar=("X","Y","Z"), help="Player chunk coords X Y Z")
    parser.add_argument("--name", "-n", type=str, default="customSetup", help="Output JSON file name")
    parser.add_argument("--plot", "-p", action="store_true", help="Plot 3D heightmap grid")
    return parser.parse_args()




def plot_heightmap_grid(sf, title="Heightmap 3D Grid"):
    """
    Draw a 3D grid of the schematic heightmap.
    Each (x,z) column is a vertical block up to its height.
    sf: SchematicFile object
    """
    w, h, l = sf.shape[2], sf.shape[0], sf.shape[1]  # width, height, length

    xs, zs, ys = [], [], []
    # Iterate every column (x,z)
    for x in range(w):
        for z in range(l):
            # Find top Y
            top_y = -1
            for y in reversed(range(h)):
                if sf.blocks[y, z, x] != 0:
                    top_y = y
                    break
            if top_y >= 0:
                # Add every block from y=0 to top_y for visual "filled" blocks
                for y in range(top_y + 1):
                    xs.append(x)
                    zs.append(z)
                    ys.append(y)

    xs = np.array(xs)
    zs = np.array(zs)
    ys = np.array(ys)

    fig = plt.figure(figsize=(12,9))
    ax = fig.add_subplot(111, projection='3d')

    ax.scatter(xs, zs, ys, c=ys, cmap="gist_rainbow_r", marker='s', s=30)

    ax.set_xlim(w, 0)
    ax.set_ylim(0, l)
    ax.set_zlim(0, h)
    ax.set_xlabel("X")
    ax.set_ylabel("Z")
    ax.set_zlabel("Y (Height)")
    ax.set_title(title)
    ax.view_init(elev=30, azim=-60)  # nice 3D angle

    plt.show()




def load_schematic(path):
    sf = SchematicFile.load(path)
    return sf  # keep the SchematicFile object

def compute_heightmap(sf):
    """
    Returns a dict {(x,z): y} for top non-air block in each column
    """
    w, h, l = sf.shape[2], sf.shape[0], sf.shape[1]  # width, height, length
    heightmap = {}
    for x in range(w):
        for z in range(l):
            top_y = -1
            for y in reversed(range(h)):
                if sf.blocks[y, z, x] != 0:
                    top_y = y
                    break
            heightmap[(x, z)] = top_y
    return heightmap

def highest_section_base_from_heightmap(chunk_heightmap):
    """
    Returns base Y (multiple of 16) of the highest non-empty subchunk
    for a chunk, using only the heightmap data.

    Args:
        chunk_heightmap: dict of {(local_x, local_z): world_y} for the chunk
    """
    if not chunk_heightmap:
        return 0

    # Get the maximum world Y value in this chunk
    max_y = max(chunk_heightmap.values())

    # Calculate section base (floor to nearest multiple of 16)
    section_base = (max_y // 16) * 16

    return section_base


def organize_into_chunks(heightmap, center_chunk_coords, origin_y, sf, align_block=None):
    """
    Aligns schematic to given world chunk coords.
    If align_block is provided (sx, sz), use that as alignment point instead of center.
    Returns dict: {(chunk_x, chunk_z): {(local_x, local_z): world_y}}
    """
    CHUNK_SIZE = 16

    schematic_height, schematic_length, schematic_width = sf.shape

    # Use provided alignment block or default to center
    if align_block is not None:
        align_schem_x, align_schem_z = align_block
    else:
        align_schem_x = schematic_width // 2
        align_schem_z = schematic_length // 2

    world_center_chunk_x, world_center_chunk_z = center_chunk_coords

    chunks = {}

    for (sx, sz), sy in sorted(heightmap.items()):
        if sy < 0:
            continue

        # World block coords: align specified point to world chunk * 16
        world_x = world_center_chunk_x * CHUNK_SIZE + (sx - align_schem_x)
        world_z = world_center_chunk_z * CHUNK_SIZE + (sz - align_schem_z)
        world_y = origin_y + sy

        # Compute chunk coords using floor division
        chunk_x = world_x // CHUNK_SIZE
        chunk_z = world_z // CHUNK_SIZE

        # Local coords always 0..15
        local_x = world_x - chunk_x * CHUNK_SIZE
        local_z = world_z - chunk_z * CHUNK_SIZE

        if (chunk_x, chunk_z) not in chunks:
            chunks[(chunk_x, chunk_z)] = {}
        chunks[(chunk_x, chunk_z)][(local_x, local_z)] = world_y

    return chunks

def main():
    args = parse_args()
    sf = load_schematic(args.file)
    ox, oy, oz = args.coords

    # ox, oz should be chunk coordinates, not block coordinates
    # But your function expects block coordinates for origin_x, origin_z
    # Let's clarify what these mean:
    # ox, oz are the world chunk coordinates for the center
    # We need block origin for highest_section_base calculation

    heightmap = compute_heightmap(sf)

    center_chunk = (ox, oz)  # These are chunk coordinates
    origin_y = oy  # This is world Y offset
    # If you want (112,112) to align to chunk (-20,-20)
    align_block = (112, 112)  # Add this parameter
    chunks = organize_into_chunks(heightmap, center_chunk, origin_y, sf, align_block)
    output = {}
    for (cx, cz), cols in chunks.items():
        cid = f"{cx},{cz}"

        hm = {
            f"{lx},{lz}": y
            for (lx, lz), y in cols.items()
        }

        # Calculate section base from heightmap
        section_base = highest_section_base_from_heightmap(cols)
        if args.version == "1.8": output[cid] = {"heightmap": hm,"sectionBase": section_base}
        else: output[cid] = {"sectionBase": section_base}

    final_json = {"chunks": output}
    out_name = args.name + f"_{args.version}.json"
    with open(out_name, "w") as f:
        json.dump(final_json, f, indent=2)

    print(f"Version: {args.version} | Schematic: {args.file} | Origin: ({ox},{oy},{oz}) | Chunks exported: {len(output)} → {out_name}")
    # Plot full schematic as 3D grid
    if args.plot: plot_heightmap_grid(sf, title=f"Schematic 3D Grid - Version {args.version}")
if __name__ == "__main__":
    main()
