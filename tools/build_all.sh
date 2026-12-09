#!/bin/sh
# Regenerates every generated resource of the mod.
cd "$(dirname "$0")"
python3 gen_skins.py && python3 gen_armor.py && python3 gen_items.py && python3 gen_assets.py && python3 build_content.py
