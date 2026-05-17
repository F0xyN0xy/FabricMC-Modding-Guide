"""
generate_textures.py — Creates placeholder 16x16 textures for the example mod.
Run this once to create the texture files, then replace them with real art.

Usage:
    pip install Pillow
    python3 generate_textures.py
"""
from PIL import Image, ImageDraw
import os

def make_block_texture(path, base_color, border_color):
    """Create a simple 16x16 block texture with a border."""
    img = Image.new("RGBA", (16, 16), base_color)
    d = ImageDraw.Draw(img)
    # Draw a 1-pixel border
    d.rectangle([0, 0, 15, 15], outline=border_color)
    # Add a small cross pattern for visual interest
    d.line([(7, 3), (7, 12)], fill=border_color)
    d.line([(3, 7), (12, 7)], fill=border_color)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    img.save(path)
    print(f"Created: {path}")

def make_item_texture(path, color, accent):
    """Create a simple 16x16 wand-style item texture."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))  # transparent
    d = ImageDraw.Draw(img)
    # Draw a diagonal wand shape
    for i in range(10):
        d.point([(i + 3, i + 1)], fill=color)
        d.point([(i + 4, i + 1)], fill=color)
    # Draw a star tip
    d.point([(4, 0)], fill=accent)
    d.point([(3, 1)], fill=accent)
    d.point([(5, 1)], fill=accent)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    img.save(path)
    print(f"Created: {path}")

BASE = "src/main/resources/assets/fabricguide/textures"
make_block_texture(
    f"{BASE}/block/custom_block.png",
    base_color=(80, 80, 140, 255),   # blue-grey
    border_color=(40, 40, 100, 255)
)
make_item_texture(
    f"{BASE}/item/custom_wand.png",
    color=(200, 160, 40, 255),       # gold
    accent=(255, 255, 120, 255)      # bright yellow tip
)
print("\nTextures generated! Replace these with your own 16x16 PNG artwork.")
