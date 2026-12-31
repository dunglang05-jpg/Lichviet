"""Ghép ảnh màn hình trong một thư mục thành một hàng và in ra nhật ký (base64) để xem nhanh."""
import base64, glob, sys
from PIL import Image

files = sorted(glob.glob(sys.argv[1] + "/*.png"))
W, H, COT = 300, 652, 10
hang = (len(files) + COT - 1) // COT
sheet = Image.new("RGB", (W * COT, hang * H), "white")
for i, f in enumerate(files):
    sheet.paste(Image.open(f).convert("RGB").resize((W - 6, H - 6)), (i % COT * W, i // COT * H))
sheet.save(sys.argv[2], quality=70)
print(*files, sep="\n")
print("ANH64:" + base64.b64encode(open(sys.argv[2], "rb").read()).decode())
