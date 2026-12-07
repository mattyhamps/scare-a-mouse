# Turns the frames gif.js saved into an animated GIF.
# Usage: python tools/screens/frames-to-gif.py tools/screens/out/gif-99 docs/chain.gif [WIDTH]
import glob
import sys

from PIL import Image

src, dest = sys.argv[1], sys.argv[2]
width = int(sys.argv[3]) if len(sys.argv) > 3 else 320
frames = []
for f in sorted(glob.glob(f'{src}/*.png')):
    im = Image.open(f).convert('RGB')
    im = im.resize((width, round(im.height * width / im.width)), Image.LANCZOS)
    frames.append(im.quantize(colors=128, method=Image.Quantize.MEDIANCUT, dither=Image.Dither.NONE))
frames[0].save(dest, save_all=True, append_images=frames[1:], duration=90, loop=0, optimize=True)
print(f'{len(frames)} frames -> {dest}')
