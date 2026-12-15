#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""占位贴图生成器：白底 + 物品名（64×64 PNG）。

作者 2026-12-15 定：以后物品图标放到最后统一做，现阶段一律用「物品名 + 白底」的占位图，
不要花时间做正式像素画/生成图。

用法（在仓库根目录）：
    python design/placeholder_icon.py <物品id> <显示名> [--en <英文名>]
例如：
    python design/placeholder_icon.py divine_apple 神性苹果

输出：
    src/main/resources/assets/yansrelics/textures/item/<物品id>.png

已存在的同名文件会被覆盖；要换正式图标时直接覆盖同名文件即可。
"""
import os
import sys
from PIL import Image, ImageDraw, ImageFont

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT_DIR = os.path.join(ROOT, "src", "main", "resources", "assets", "yansrelics", "textures", "item")
SIZE = 64


def pick_font():
    for path in (r"C:\Windows\Fonts\msyh.ttc", r"C:\Windows\Fonts\simhei.ttf",
                 "/usr/share/fonts/truetype/wqy/wqy-zenhei.ttc"):
        if os.path.exists(path):
            return path
    return None


def wrap(text, font, max_width):
    lines, cur = [], ""
    for ch in text:
        if font.getlength(cur + ch) <= max_width:
            cur += ch
        else:
            if cur:
                lines.append(cur)
            cur = ch
    if cur:
        lines.append(cur)
    return lines


def make(item_id, name):
    img = Image.new("RGBA", (SIZE, SIZE), (255, 255, 255, 255))
    draw = ImageDraw.Draw(img)
    font_path = pick_font()
    # 从大到小找能放下的字号
    for size in range(22, 8, -1):
        font = ImageFont.truetype(font_path, size) if font_path else ImageFont.load_default()
        lines = wrap(name, font, SIZE - 8)
        line_h = size + 3
        total_h = line_h * len(lines)
        if total_h <= SIZE - 6 and all(font.getlength(l) <= SIZE - 4 for l in lines):
            break
    y = (SIZE - total_h) // 2
    for line in lines:
        w = font.getlength(line)
        draw.text(((SIZE - w) / 2, y), line, font=font, fill=(30, 30, 30, 255))
        y += line_h
    os.makedirs(OUT_DIR, exist_ok=True)
    path = os.path.join(OUT_DIR, item_id + ".png")
    img.save(path)
    print("wrote", path)
    return path


def main():
    args = [a for a in sys.argv[1:]]
    if len(args) < 2:
        print(__doc__)
        sys.exit(1)
    item_id, name = args[0], args[1]
    make(item_id, name)


if __name__ == "__main__":
    main()
