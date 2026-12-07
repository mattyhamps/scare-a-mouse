# The old art scripts (archived)

**`web/src/main/webapp/room-art.json` is the source of the room drawings now.** These scripts made it, floor by
floor, and are kept only as a record. Nothing in the build or the tests runs them. New room art gets a fresh,
clean script instead of another link in this chain.

## How the drawings were first made

Every room's back wall and piece of furniture is a small flat SVG drawing: flat shapes, the light half of each
object on the left and a darker half on the right, and one soft shadow under anything that stands on the floor.
The drawings were written as Python that prints SVG, a few rooms at a time. Each new floor's script was shown as
screenshots, adjusted, and then an `export_*.py` script copied its drawings into room-art.json.

## How the scripts depend on each other

Each `genNN.py` reuses the helpers and palette of the one before it, but not by importing it: it reads the earlier
file as text, cuts out a slice at known strings, and runs that slice. So `gen26.py` (the Towers and roof) needs the
whole chain back to `gen.py`:

- `gen.py` to `gen11.py`: the first drawings, where the style and palette were worked out. `gen.py`, `gen2.py`
  and `gen3.py` read each other; the rest each read one or two of the scripts before them. Five
  scripts that nothing read (`gen8.py`, `gen10.py`, `gen11.py`, `gen13.py` and `gen_bright.py`) were removed.
- `gen12.py` to `gen21.py`: one script per round of drawings, each running the one before it (`gen12.py` takes
  slices of `gen4.py` to `gen9.py`). The floors up to the Second floor were exported from these:
  `export_outside.py` and `export_cellars.py` use `gen19.py` (and `gen14.py`), `export_upper.py` uses `gen21.py`.
- `gen22.py` and `gen23.py`: the Third floor. `gen24.py`: the Fourth floor. `gen25.py`: the Royal floor (it also
  writes `royal_tiles.json`, the board walls in the page's stylesheet). `gen26.py`: the Towers and roof.
- `export_outside.py`, `export_cellars.py`, `export_upper.py`, `export_third.py`, `export_fourth.py`,
  `export_royal.py` and `export_towers.py` copy each floor's drawings into room-art.json.

Some early scripts also write mockups to a folder outside the repo (`/home/claude/...`) when run on their own.

## Running them

They still run, from this folder, with Python 3.12 or newer and no extra packages (the f-strings need 3.12). For
example `python3 gen26.py && python3 export_towers.py` rebuilds the Towers and roof in room-art.json, and the result
is the same file, character for character.
