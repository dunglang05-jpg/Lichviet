"""So ảnh màn hình bản cũ và bản mới: in % điểm ảnh khác nhau, ghép ảnh nhỏ để xem nhanh."""
import base64, glob, os, sys
from PIL import Image, ImageChops

cu, moi, ra = sys.argv[1:4]
names = sorted(os.path.basename(f) for f in glob.glob(cu + "/*.png"))
W, H = 260, 578
sheet = Image.new("RGB", (W * len(names), 2 * H + 6), "white")
for i, f in enumerate(names):
    a, b = (Image.open(os.path.join(d, f)).convert("RGB") for d in (cu, moi))
    top = a.height * 6 // 100  # bỏ thanh trạng thái (đồng hồ)
    d = ImageChops.difference(a.crop((0, top, *a.size)), b.crop((0, top, *b.size))).convert("L").point(lambda v: 255 if v > 12 else 0)
    print(f"{f}: khác {100 * d.histogram()[255] / (d.width * d.height):.3f}% vùng {d.getbbox()}")
    sheet.paste(a.resize((W - 4, H)), (i * W, 0))
    sheet.paste(b.resize((W - 4, H)), (i * W, H + 6))
sheet.save(ra, quality=70)
print("ANH64:" + base64.b64encode(open(ra, "rb").read()).decode())
