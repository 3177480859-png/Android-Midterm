import os
from PIL import Image, ImageDraw

base = r"C:\Users\Administrator\Documents\deepseek-harness\default-workspace\NotePadLite\app\src\main\res"
sizes = {"mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192}

def make(size):
    s = size * 4
    img = Image.new("RGBA", (s, s), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    # 渐变背景圆角矩形
    top = (92, 107, 192)
    bottom = (48, 63, 159)
    for y in range(s):
        t = y / (s - 1)
        color = tuple(int(top[i] + (bottom[i] - top[i]) * t) for i in range(3)) + (255,)
        d.line([(0, y), (s, y)], fill=color)
    mask = Image.new("L", (s, s), 0)
    md = ImageDraw.Draw(mask)
    md.rounded_rectangle([0, 0, s - 1, s - 1], radius=int(s * 0.22), fill=255)
    img.putalpha(mask)

    # 白色便签
    left, right = int(s * 0.26), int(s * 0.74)
    top_y, bottom_y = int(s * 0.22), int(s * 0.78)
    d.rounded_rectangle([left, top_y, right, bottom_y],
                        radius=int(s * 0.05), fill=(255, 255, 255, 255))
    # 便签横线
    line_color = (63, 81, 181, 255)
    for i in range(3):
        y = top_y + int(s * (0.16 + i * 0.11))
        d.rounded_rectangle([left + int(s * 0.07), y,
                             right - int(s * 0.07), y + max(2, int(s * 0.025))],
                            radius=int(s * 0.012), fill=line_color)
    # 右下角橙色圆点
    cx, cy, r = int(s * 0.70), int(s * 0.72), int(s * 0.10)
    d.ellipse([cx - r, cy - r, cx + r, cy + r], fill=(255, 112, 67, 255))
    return img.resize((size, size), Image.LANCZOS)

for folder, size in sizes.items():
    out_dir = os.path.join(base, "mipmap-" + folder)
    os.makedirs(out_dir, exist_ok=True)
    make(size).save(os.path.join(out_dir, "ic_launcher.png"))
print("icons generated")
