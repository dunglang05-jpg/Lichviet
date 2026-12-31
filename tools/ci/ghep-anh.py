"""Ghép ảnh màn hình trong một thư mục thành một hàng và in ra nhật ký (base64) để xem nhanh."""
import base64, glob, sys
from PIL import Image

files = sorted(glob.glob(sys.argv[1] + "/*.png"))
W, H = 330, 716
sheet = Image.new("RGB", (W * len(files), H), "white")
for i, f in enumerate(files):
    sheet.paste(Image.open(f).convert("RGB").resize((W - 6, H)), (i * W, 0))
sheet.save(sys.argv[2], quality=75)
print(*files, sep="\n")
print("ANH64:" + base64.b64encode(open(sys.argv[2], "rb").read()).decode())
