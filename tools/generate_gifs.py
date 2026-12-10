import math
import os
from PIL import Image, ImageDraw, ImageFont

OUT_DIR = r"C:\Users\IPP\Documents\Projects\TETapp\app\src\main\assets\gifs"
os.makedirs(OUT_DIR, exist_ok=True)

# 2x supersampling for crisp anti-aliased edges and Cyrillic text
W, H = 1280, 760
OUT_W, OUT_H = 640, 380

FONT_REG = r"C:\Windows\Fonts\arial.ttf"
FONT_BOLD = r"C:\Windows\Fonts\arialbd.ttf"

def fnt(size, bold=False):
    return ImageFont.truetype(FONT_BOLD if bold else FONT_REG, size)

# Clean high-contrast light laboratory palette
BG = (247, 250, 253)
CARD = (255, 255, 255)
NAVY = (21, 52, 98)
SLATE = (71, 85, 105)
MUTED = (148, 163, 184)
GRID = (226, 232, 240)
RED = (220, 38, 38)
BLUE = (37, 99, 235)
CYAN = (8, 145, 178)
GREEN = (22, 163, 74)
ORANGE = (234, 88, 12)
AMBER = (217, 119, 6)
PURPLE = (124, 58, 237)
YELLOW = (250, 204, 21)
COPPER = (180, 100, 45)
DARK = (15, 23, 42)


def new_frame(title, subtitle=""):
    img = Image.new("RGB", (W, H), BG)
    d = ImageDraw.Draw(img)
    # Header bar
    d.rectangle([0, 0, W, 94], fill=NAVY)
    d.rectangle([0, 94, W, 102], fill=YELLOW)
    d.text((34, 16), title, fill=(255, 255, 255), font=fnt(34, True))
    if subtitle:
        d.text((34, 58), subtitle, fill=(191, 219, 254), font=fnt(22, False))
    # Border card
    d.rounded_rectangle([24, 120, W - 24, H - 24], radius=24, fill=CARD, outline=GRID, width=3)
    return img, d


def draw_arrow(d, x1, y1, x2, y2, color, width=6, head=22):
    d.line([(x1, y1), (x2, y2)], fill=color, width=width)
    ang = math.atan2(y2 - y1, x2 - x1)
    a1 = ang + math.pi * 0.82
    a2 = ang - math.pi * 0.82
    p1 = (x2 + head * math.cos(a1), y2 + head * math.sin(a1))
    p2 = (x2 + head * math.cos(a2), y2 + head * math.sin(a2))
    d.polygon([(x2, y2), p1, p2], fill=color)


def draw_resistor(d, cx, cy, length=140, height=44, fill=(254, 243, 199), outline=DARK, label=""):
    d.rectangle([cx - length // 2, cy - height // 2, cx + length // 2, cy + height // 2],
                fill=fill, outline=outline, width=4)
    if label:
        d.text((cx - 24, cy - height // 2 - 36), label, fill=DARK, font=fnt(26, True))


def draw_battery_v(d, cx, cy, label="E"):
    # + on top (long red), - on bottom (short thick blue)
    d.line([(cx - 42, cy - 14), (cx + 42, cy - 14)], fill=RED, width=6)
    d.line([(cx - 22, cy + 14), (cx + 22, cy + 14)], fill=BLUE, width=10)
    d.text((cx - 72, cy - 36), "+", fill=RED, font=fnt(30, True))
    d.text((cx - 72, cy + 4), "−", fill=BLUE, font=fnt(30, True))
    d.text((cx + 50, cy - 16), label, fill=NAVY, font=fnt(26, True))


def draw_moving_dots_path(d, pts, phase, count, color, r=10, arrow=False):
    # Compute segment lengths
    segs = []
    total = 0.0
    for i in range(len(pts) - 1):
        x1, y1 = pts[i]
        x2, y2 = pts[i + 1]
        l = math.hypot(x2 - x1, y2 - y1)
        segs.append((x1, y1, x2, y2, l))
        total += l
    if total == 0:
        return
    for k in range(count):
        dist = ((k / count) + phase) % 1.0 * total
        acc = 0.0
        for x1, y1, x2, y2, l in segs:
            if acc + l >= dist:
                t = (dist - acc) / l
                px = x1 + (x2 - x1) * t
                py = y1 + (y2 - y1) * t
                if arrow:
                    ang = math.atan2(y2 - y1, x2 - x1)
                    ax1 = px - 14 * math.cos(ang)
                    ay1 = py - 14 * math.sin(ang)
                    ax2 = px + 14 * math.cos(ang)
                    ay2 = py + 14 * math.sin(ang)
                    draw_arrow(d, ax1, ay1, ax2, ay2, color, width=5, head=16)
                else:
                    d.ellipse([px - r, py - r, px + r, py + r], fill=color, outline=(255, 255, 255), width=2)
                break
            acc += l


def save_gif(name, frames, duration=70):
    small = [f.resize((OUT_W, OUT_H), Image.Resampling.LANCZOS).convert("P", palette=Image.Palette.ADAPTIVE, colors=256) for f in frames]
    path = os.path.join(OUT_DIR, name)
    small[0].save(path, save_all=True, append_images=small[1:], duration=duration, loop=0, optimize=True)
    kb = os.path.getsize(path) / 1024
    print(f"Generated {name} ({len(frames)} frames, {kb:.1f} KB)")


# 1. Ohm's Law, Current Direction (Conventional vs Electron), and Power
def make_ohms_power():
    frames = []
    N = 28
    # Circuit loop clockwise: left battery -> top resistor -> right ammeter -> bottom wire
    cw_loop = [(160, 420), (160, 240), (760, 240), (760, 560), (160, 560), (160, 460)]
    ccw_loop = list(reversed(cw_loop))
    for i in range(N):
        t = i / N
        img, d = new_frame("Посока на тока, Закон на Ом и Мощност", "Техническа посока I (+ → −) срещу реално движение на електроните e- (− → +)")
        # Wires
        d.line([(160, 386), (160, 240), (760, 240), (760, 560), (160, 560), (160, 434)], fill=DARK, width=6)
        draw_battery_v(d, 160, 410, "U = 12 V")

        # Animated conventional current arrows & electrons (drawn under resistor/meters)
        draw_moving_dots_path(d, cw_loop, t, 8, RED, arrow=True)
        draw_moving_dots_path(d, ccw_loop, t, 14, BLUE, r=9, arrow=False)

        # Glowing resistor based on animated pulse
        glow = int(120 + 100 * (0.5 + 0.5 * math.sin(2 * math.pi * t)))
        draw_resistor(d, 460, 240, 180, 56, fill=(255, 255 - glow // 2, 180 - glow // 2), outline=RED, label="R = 6 Ω")
        d.text((406, 224), "P = 24 W", fill=DARK, font=fnt(24, True))

        # Voltmeter parallel across R
        d.line([(330, 240), (330, 345), (590, 345), (590, 240)], fill=BLUE, width=4)
        d.ellipse([425, 310, 495, 380], fill=(239, 246, 255), outline=BLUE, width=4)
        d.text((449, 327), "V", fill=BLUE, font=fnt(30, True))
        d.text((400, 386), "U = 12 V (парал.)", fill=BLUE, font=fnt(20, True))

        # Ammeter in series on right wire
        d.ellipse([725, 365, 795, 435], fill=(254, 242, 242), outline=RED, width=4)
        d.text((748, 382), "A", fill=RED, font=fnt(30, True))
        d.text((640, 444), "I = 2 A (посл.)", fill=RED, font=fnt(20, True))



        # Right-side live info panel
        d.rounded_rectangle([850, 160, 1220, 680], radius=18, fill=(248, 250, 252), outline=GRID, width=3)
        d.text((878, 182), "Ключови формули", fill=NAVY, font=fnt(28, True))
        d.text((878, 232), "I = U / R = 12 / 6 = 2 A", fill=RED, font=fnt(26, True))
        d.text((878, 276), "P = U · I = 12 · 2 = 24 W", fill=ORANGE, font=fnt(26, True))
        d.text((878, 320), "P = I² · R = 4 · 6 = 24 W", fill=SLATE, font=fnt(24, False))

        # Power meter bar
        d.text((878, 386), "Отдавана мощност P:", fill=DARK, font=fnt(23, True))
        d.rounded_rectangle([878, 422, 1188, 466], radius=10, fill=GRID)
        bar_w = int(240 + 40 * math.sin(2 * math.pi * t))
        d.rounded_rectangle([878, 422, 878 + bar_w, 466], radius=10, fill=ORANGE)
        d.text((896, 430), "24 W (2 A × 12 V)", fill=(255, 255, 255), font=fnt(22, True))

        # Legend
        draw_arrow(d, 878, 526, 938, 526, RED, width=6, head=18)
        d.text((954, 512), "Ток I (+ → −)", fill=RED, font=fnt(23, True))
        d.ellipse([898, 566, 922, 590], fill=BLUE)
        d.text((954, 565), "Електрони e- (− → +)", fill=BLUE, font=fnt(23, True))
        d.text((878, 622), "В схемите винаги ползваме", fill=SLATE, font=fnt(20, False))
        d.text((878, 646), "техническата посока I (+ → −).", fill=NAVY, font=fnt(20, True))
        frames.append(img)
    save_gif("anim_ohms_power.gif", frames, 70)


# 2. Coulomb's Law & Electric Field
def make_coulomb_field():
    frames = []
    N = 28
    for i in range(N):
        t = i / N
        img, d = new_frame("Закон на Кулон и Електрично поле E", "Силовите линии излизат от (+) и влизат в (−); F = k·|q1·q2|/r²")
        q1x, q1y = 320, 410
        q2x, q2y = 960, 410

        # Curved dipole field lines
        for curve in [-200, -110, 0, 110, 200]:
            pts = []
            for s in range(41):
                u = s / 40.0
                x = q1x + (q2x - q1x) * u
                y = q1y + curve * math.sin(math.pi * u)
                pts.append((x, y))
            d.line(pts, fill=(147, 197, 253), width=4)
            # Animated field arrow sliding along each line from + to -
            u_a = (t + (abs(curve) / 400.0)) % 0.85 + 0.08
            u_b = u_a + 0.05
            xa, ya = q1x + (q2x - q1x) * u_a, q1y + curve * math.sin(math.pi * u_a)
            xb, yb = q1x + (q2x - q1x) * u_b, q1y + curve * math.sin(math.pi * u_b)
            draw_arrow(d, xa, ya, xb, yb, ORANGE, width=5, head=18)

        # Force arrows attracting each other (pulsing)
        pulse = int(18 * math.sin(2 * math.pi * t))
        draw_arrow(d, q1x + 76, q1y, q1x + 210 + pulse, q1y, RED, width=8, head=26)
        draw_arrow(d, q2x - 76, q2y, q2x - 210 - pulse, q2y, RED, width=8, head=26)
        d.text((q1x + 125, q1y - 44), "F", fill=RED, font=fnt(30, True))
        d.text((q2x - 145, q2y - 44), "F", fill=RED, font=fnt(30, True))

        # Charges
        d.ellipse([q1x - 62, q1y - 62, q1x + 62, q1y + 62], fill=RED, outline=DARK, width=4)
        d.text((q1x - 24, q1y - 34), "+q1", fill=(255, 255, 255), font=fnt(36, True))
        d.text((q1x - 45, q1y + 76), "+2 μC", fill=RED, font=fnt(26, True))

        d.ellipse([q2x - 62, q2y - 62, q2x + 62, q2y + 62], fill=BLUE, outline=DARK, width=4)
        d.text((q2x - 26, q2y - 34), "−q2", fill=(255, 255, 255), font=fnt(36, True))
        d.text((q2x - 45, q2y + 76), "−3 μC", fill=BLUE, font=fnt(26, True))

        # Distance r
        d.line([(q1x, 595), (q2x, 595)], fill=SLATE, width=4)
        d.line([(q1x, 580), (q1x, 610)], fill=SLATE, width=4)
        d.line([(q2x, 580), (q2x, 610)], fill=SLATE, width=4)
        d.text((570, 558), "разстояние r", fill=SLATE, font=fnt(24, True))

        # Formula footer
        d.rounded_rectangle([180, 646, 1100, 712], radius=14, fill=(239, 246, 255), outline=BLUE, width=2)
        d.text((220, 663), "F = k·|q1·q2| / r²     |     E = F / q0 = U / d     |     k = 9·10^9 N·m²/C²", fill=NAVY, font=fnt(26, True))
        frames.append(img)
    save_gif("anim_coulomb_field.gif", frames, 70)


# 3. Capacitor Charging & RC Time Constant
def make_capacitor_charge():
    frames = []
    N = 30
    for i in range(N):
        t = i / (N - 1)
        charge_frac = 1.0 - math.exp(-5.0 * t)
        img, d = new_frame("Плосък кондензатор и зареждане (τ = R·C)", "Натрупване на заряд q, поляризация на диелектрика εr и крива u_C(t)")

        # Left side: Parallel-plate capacitor
        px1, px2 = 220, 480
        py1, py2 = 200, 540
        # Dielectric block
        d.rectangle([px1 + 26, py1 + 12, px2 - 26, py2 - 12], fill=(220, 252, 231), outline=GREEN, width=3)
        d.text((290, 212), "Диелектрик εr", fill=GREEN, font=fnt(24, True))

        # Plates
        d.rectangle([px1 - 14, py1, px1 + 14, py2], fill=RED, outline=DARK, width=3)
        d.rectangle([px2 - 14, py1, px2 + 14, py2], fill=BLUE, outline=DARK, width=3)
        d.line([(80, 370), (px1 - 14, 370)], fill=DARK, width=6)
        d.line([(px2 + 14, 370), (610, 370)], fill=DARK, width=6)

        # Charges appearing proportionally to charge_frac
        n_chg = max(1, int(round(charge_frac * 5)))
        for k in range(n_chg):
            yy = py1 + 78 + k * 54
            d.text((px1 - 44, yy - 14), "+", fill=RED, font=fnt(30, True))
            d.text((px2 + 24, yy - 14), "−", fill=BLUE, font=fnt(30, True))
            # Electric field arrow inside
            draw_arrow(d, px1 + 42, yy, px2 - 42, yy, ORANGE, width=4, head=16)

        # Moving current arrows entering plate (slowing down as it charges)
        if charge_frac < 0.96:
            offset = (i * 18) % 100
            draw_arrow(d, 85 + offset // 2, 338, 145 + offset // 2, 338, RED, width=5, head=16)
            d.text((90, 294), f"I = {(1 - charge_frac)*100:.0f}%", fill=RED, font=fnt(22, True))
        else:
            d.text((90, 294), "I ≈ 0 (зареден)", fill=GREEN, font=fnt(22, True))

        d.text((235, 560), "C = ε0·εr·S / d   |   W = C·U² / 2", fill=NAVY, font=fnt(24, True))
        d.text((235, 600), f"Заряд: {charge_frac*100:.0f}%   Енергия W: {charge_frac*charge_frac*100:.0f}%", fill=ORANGE, font=fnt(24, True))

        # Right side: RC Charging Curve u_C(t) = U*(1 - e^(-t/tau))
        gx, gy, gw, gh = 690, 540, 500, 320
        d.line([(gx, gy), (gx + gw, gy)], fill=DARK, width=4)
        d.line([(gx, gy), (gx, gy - gh)], fill=DARK, width=4)
        d.text((gx - 54, gy - gh - 12), "u_C", fill=NAVY, font=fnt(24, True))
        d.text((gx + gw + 12, gy - 12), "t", fill=NAVY, font=fnt(24, True))
        # Target U line
        d.line([(gx, gy - gh + 30), (gx + gw, gy - gh + 30)], fill=RED, width=3)
        d.text((gx + gw - 100, gy - gh + 2), "U (100%)", fill=RED, font=fnt(20, True))
        # 1 tau marker (63.2%)
        x_tau = gx + int(gw * 0.2)
        y_tau = gy - int((gh - 30) * 0.632)
        d.line([(x_tau, gy), (x_tau, y_tau)], fill=MUTED, width=2)
        d.line([(gx, y_tau), (x_tau, y_tau)], fill=MUTED, width=2)
        d.text((x_tau - 14, gy + 10), "1τ", fill=BLUE, font=fnt(22, True))
        d.text((gx + 10, y_tau - 26), "63,2%", fill=BLUE, font=fnt(20, True))
        d.text((gx + gw - 36, gy + 10), "5τ", fill=GREEN, font=fnt(22, True))

        # Draw curve up to current frame
        pts = []
        steps = max(2, int(t * 60))
        for s in range(steps + 1):
            u = s / 60.0
            val = 1.0 - math.exp(-5.0 * u)
            pts.append((gx + u * gw, gy - val * (gh - 30)))
        if len(pts) >= 2:
            d.line(pts, fill=BLUE, width=6)
            lx, ly = pts[-1]
            d.ellipse([lx - 10, ly - 10, lx + 10, ly + 10], fill=RED, outline=(255, 255, 255), width=2)

        d.text((700, 600), "Времеконстанта τ = R · C", fill=NAVY, font=fnt(26, True))
        d.text((700, 638), "За 5τ кондензаторът е на 99,3% зареден.", fill=SLATE, font=fnt(22, False))
        frames.append(img)
    save_gif("anim_capacitor_charge.gif", frames, 80)


# 4. Series vs Parallel Resistors
def make_series_parallel():
    frames = []
    N = 28
    for i in range(N):
        t = i / N
        img, d = new_frame("Последователно и Паралелно свързване", "Последователно: I = const, U = U1 + U2  |  Паралелно: U = const, I = I1 + I2")
        # Divider
        d.line([(640, 145), (640, 705)], fill=GRID, width=4)

        # LEFT: SERIES
        d.text((130, 148), "Последователно (R = R1 + R2)", fill=NAVY, font=fnt(28, True))
        s_loop = [(90, 400), (90, 260), (570, 260), (570, 520), (90, 520), (90, 440)]
        d.line([(90, 386), (90, 260), (570, 260), (570, 520), (90, 520), (90, 434)], fill=DARK, width=5)
        draw_battery_v(d, 90, 410, "12V")
        draw_resistor(d, 250, 260, 120, 46, fill=(254, 243, 199), label="R1=2Ω")
        draw_resistor(d, 440, 260, 120, 46, fill=(254, 226, 226), label="R2=4Ω")
        d.text((215, 294), "U1 = 4 V", fill=BLUE, font=fnt(22, True))
        d.text((405, 294), "U2 = 8 V", fill=BLUE, font=fnt(22, True))
        draw_moving_dots_path(d, s_loop, t, 8, RED, arrow=True)
        d.rounded_rectangle([70, 565, 595, 690], radius=14, fill=(248, 250, 252), outline=GRID, width=2)
        d.text((92, 580), "Токът I е ЕДНАКЪВ навсякъде: I = 2 A", fill=RED, font=fnt(23, True))
        d.text((92, 616), "R_общ = 2 + 4 = 6 Ω (расте)", fill=DARK, font=fnt(22, False))
        d.text((92, 648), "U1 + U2 = 4 + 8 = 12 V", fill=BLUE, font=fnt(22, True))

        # RIGHT: PARALLEL
        d.text((715, 148), "Паралелно (1/R = 1/R1 + 1/R2)", fill=NAVY, font=fnt(28, True))
        d.line([(715, 386), (715, 250), (1165, 250)], fill=DARK, width=5)
        d.line([(715, 434), (715, 520), (1165, 520)], fill=DARK, width=5)
        d.line([(945, 250), (945, 520)], fill=DARK, width=5)
        d.line([(1165, 250), (1165, 520)], fill=DARK, width=5)
        draw_battery_v(d, 715, 410, "12V")
        # Vertical resistors
        d.rectangle([921, 320, 969, 450], fill=(220, 252, 231), outline=DARK, width=4)
        d.text((832, 355), "R1=4Ω", fill=DARK, font=fnt(22, True))
        d.text((832, 387), "I1=3A", fill=GREEN, font=fnt(22, True))

        d.rectangle([1141, 320, 1189, 450], fill=(219, 234, 254), outline=DARK, width=4)
        d.text((1040, 355), "R2=12Ω", fill=DARK, font=fnt(22, True))
        d.text((1040, 387), "I2=1A", fill=BLUE, font=fnt(22, True))

        # Main branch (fast, 4A)
        draw_moving_dots_path(d, [(715, 360), (715, 250), (945, 250)], (t * 2) % 1.0, 4, RED, arrow=True)
        # Branch 1 (3A, faster)
        draw_moving_dots_path(d, [(945, 250), (945, 520)], (t * 1.5) % 1.0, 3, GREEN, arrow=True)
        # Branch 2 (1A, slower)
        draw_moving_dots_path(d, [(945, 250), (1165, 250), (1165, 520), (945, 520)], (t * 0.5) % 1.0, 3, BLUE, arrow=True)
        # Return main
        draw_moving_dots_path(d, [(945, 520), (715, 520), (715, 445)], (t * 2) % 1.0, 4, RED, arrow=True)

        d.rounded_rectangle([685, 565, 1215, 690], radius=14, fill=(248, 250, 252), outline=GRID, width=2)
        d.text((706, 580), "Напрежението U = 12 V е ЕДНАКВО", fill=BLUE, font=fnt(23, True))
        d.text((706, 616), "R_общ = 4·12 / (4+12) = 3 Ω (намалява!)", fill=DARK, font=fnt(22, False))
        d.text((706, 648), "Токът се дели: I = I1 + I2 = 3 + 1 = 4 A", fill=RED, font=fnt(22, True))
        frames.append(img)
    save_gif("anim_series_parallel_dc.gif", frames, 70)


# 5. Kirchhoff's Laws (Node + Two Loops)
def make_kirchhoff():
    frames = []
    N = 28
    for i in range(N):
        t = i / N
        img, d = new_frame("Закони на Кирхоф (Възел и Контури)", "I закон: ΣI_вх = ΣI_изх (възел A)  |  II закон: ΣE = Σ(I·R) (контури I и II)")

        # Two-loop schematic (shifted cleanly left of Equations card)
        xL, xM, xR = 165, 500, 835
        yT, yB = 220, 560
        d.line([(xL, yT), (xR, yT)], fill=DARK, width=6)
        d.line([(xL, yB), (xR, yB)], fill=DARK, width=6)
        d.line([(xL, yT), (xL, yB)], fill=DARK, width=6)
        d.line([(xM, yT), (xM, yB)], fill=DARK, width=6)
        d.line([(xR, yT), (xR, yB)], fill=DARK, width=6)

        # Nodes A and B
        d.ellipse([xM - 12, yT - 12, xM + 12, yT + 12], fill=NAVY)
        d.ellipse([xM - 12, yB - 12, xM + 12, yB + 12], fill=NAVY)
        d.text((xM - 56, yT - 48), "Възел A", fill=NAVY, font=fnt(26, True))
        d.text((xM - 56, yB + 18), "Възел B", fill=NAVY, font=fnt(26, True))

        # Batteries & Resistors
        draw_battery_v(d, xL, 300, "E1=12V")
        d.rectangle([xL - 22, 415, xL + 22, 505], fill=(254, 243, 199), outline=DARK, width=4)
        d.text((xL - 92, 444), "R1=2Ω", fill=DARK, font=fnt(22, True))

        d.rectangle([xM - 22, 340, xM + 22, 445], fill=(254, 226, 226), outline=DARK, width=4)
        d.text((xM + 32, 376), "R2=1Ω", fill=DARK, font=fnt(22, True))

        draw_battery_v(d, xR, 300, "E2=6V")
        d.rectangle([xR - 22, 415, xR + 22, 505], fill=(219, 234, 254), outline=DARK, width=4)
        d.text((xR + 32, 444), "R3=2Ω", fill=DARK, font=fnt(22, True))

        # Animated branch currents I1 (green -> A), I3 (orange -> A), I2 (red down from A)
        draw_moving_dots_path(d, [(xL, yB), (xL, yT), (xM, yT)], t, 5, GREEN, arrow=True)
        draw_moving_dots_path(d, [(xR, yB), (xR, yT), (xM, yT)], t, 4, ORANGE, arrow=True)
        draw_moving_dots_path(d, [(xM, yT), (xM, yB)], (t * 1.4) % 1.0, 4, RED, arrow=True)

        # Loop rotation indicators
        cx1, cy1 = (xL + xM) // 2, (yT + yB) // 2
        cx2, cy2 = (xM + xR) // 2, (yT + yB) // 2
        r_lp = 58
        ang = t * 360
        d.arc([cx1 - r_lp, cy1 - r_lp, cx1 + r_lp, cy1 + r_lp], ang, ang + 260, fill=GREEN, width=5)
        d.text((cx1 - 44, cy1 - 14), "Контур I", fill=GREEN, font=fnt(22, True))
        d.arc([cx2 - r_lp, cy2 - r_lp, cx2 + r_lp, cy2 + r_lp], -ang, -ang + 260, fill=ORANGE, width=5)
        d.text((cx2 - 48, cy2 - 14), "Контур II", fill=ORANGE, font=fnt(22, True))

        # Labels for currents
        d.text((275, 180), "I1 = 3,75 A →", fill=GREEN, font=fnt(24, True))
        d.text((610, 180), "← I3 = 0,75 A", fill=ORANGE, font=fnt(24, True))
        d.text((525, 260), "↓ I2 = 4,5 A", fill=RED, font=fnt(24, True))

        # Right side equations box
        d.rounded_rectangle([995, 150, 1236, 680], radius=16, fill=(248, 250, 252), outline=GRID, width=3)
        d.text((1015, 175), "Уравнения:", fill=NAVY, font=fnt(26, True))
        d.text((1015, 228), "Възел A:", fill=DARK, font=fnt(22, True))
        d.text((1015, 258), "I1 + I3 = I2", fill=RED, font=fnt(24, True))
        d.text((1015, 290), "3,75+0,75=4,5A", fill=SLATE, font=fnt(19, False))
        d.text((1015, 344), "Контур I:", fill=GREEN, font=fnt(22, True))
        d.text((1015, 374), "E1 = I1R1 + I2R2", fill=DARK, font=fnt(21, True))
        d.text((1015, 434), "Контур II:", fill=ORANGE, font=fnt(22, True))
        d.text((1015, 464), "E2 = I3R3 + I2R2", fill=DARK, font=fnt(21, True))
        d.rounded_rectangle([1010, 520, 1222, 658], radius=12, fill=(254, 243, 199), outline=AMBER, width=2)
        d.text((1022, 534), "Ако I излезе (−):", fill=AMBER, font=fnt(20, True))
        d.text((1022, 566), "не е грешка!", fill=DARK, font=fnt(20, True))
        d.text((1022, 594), "Посоката е", fill=SLATE, font=fnt(19, False))
        d.text((1022, 620), "обратна.", fill=SLATE, font=fnt(19, False))

        frames.append(img)
    save_gif("anim_kirchhoff_laws.gif", frames, 70)


# 6. Joule-Lenz Thermal Effect & Power
def make_joule_power():
    frames = []
    N = 28
    for i in range(N):
        t = i / N
        heat = 0.3 + 0.7 * (0.5 - 0.5 * math.cos(2 * math.pi * t))
        img, d = new_frame("Мощност и топлина — Закон на Джаул–Ленц", "Сблъсъците на електроните с атомите загряват проводника: Q = I²·R·t")

        # Conductor tube getting warmer (copper -> red-orange)
        r_col = int(200 + 55 * heat)
        g_col = int(170 - 110 * heat)
        b_col = int(140 - 100 * heat)
        d.rounded_rectangle([100, 260, 820, 500], radius=36, fill=(r_col, g_col, b_col), outline=DARK, width=5)
        d.text((120, 212), "Проводник с ток I (увеличаване на I → Q расте с I²!)", fill=NAVY, font=fnt(25, True))

        # Vibrating lattice ions (+)
        vib = 3 + 9 * heat
        for row in [320, 380, 440]:
            for col in range(180, 770, 95):
                dx = vib * math.sin(2 * math.pi * t * 3 + col + row)
                dy = vib * math.cos(2 * math.pi * t * 3 + col * 2)
                d.ellipse([col + dx - 18, row + dy - 18, col + dx + 18, row + dy + 18],
                          fill=(254, 240, 138), outline=ORANGE, width=3)
                d.text((col + dx - 8, row + dy - 14), "+", fill=RED, font=fnt(22, True))

        # Fast-moving electrons colliding & flowing left->right
        for k in range(12):
            ex = 120 + ((k * 65 + int(t * 700)) % 680)
            ey = 300 + (k % 3) * 65 + int(16 * math.sin(ex * 0.05 + k))
            d.ellipse([ex - 10, ey - 10, ex + 10, ey + 10], fill=BLUE, outline=(255, 255, 255), width=2)

        # Rising heat waves
        for hx in [220, 380, 540, 700]:
            pts = []
            for s in range(12):
                yy = 250 - s * 9 - int((t * 35) % 35)
                xx = hx + int(12 * math.sin(s * 0.8 + t * 6.28))
                if yy > 140:
                    pts.append((xx, yy))
            if len(pts) >= 2:
                d.line(pts, fill=RED if heat > 0.6 else ORANGE, width=4)

        # Right panel: live thermometer & I vs P=I^2*R meter
        d.rounded_rectangle([870, 165, 1220, 680], radius=18, fill=(248, 250, 252), outline=GRID, width=3)
        cur_I = 1.0 + 3.0 * heat
        cur_P = cur_I * cur_I * 10.0  # R = 10 Ohm
        d.text((895, 188), "При R = 10 Ω:", fill=NAVY, font=fnt(26, True))
        d.text((895, 236), f"Ток I = {cur_I:.1f} A", fill=BLUE, font=fnt(28, True))
        d.text((895, 282), f"Мощност P = {cur_P:.0f} W", fill=RED, font=fnt(28, True))

        # Bar for I
        d.text((895, 344), "Ток I:", fill=SLATE, font=fnt(21, True))
        d.rounded_rectangle([895, 374, 1190, 408], radius=8, fill=GRID)
        d.rounded_rectangle([895, 374, 895 + int(295 * (cur_I / 4.0)), 408], radius=8, fill=BLUE)

        # Bar for P = I^2 R (quadratically faster!)
        d.text((895, 428), "Топлина P = I²·R:", fill=SLATE, font=fnt(21, True))
        d.rounded_rectangle([895, 458, 1190, 492], radius=8, fill=GRID)
        d.rounded_rectangle([895, 458, 895 + int(295 * (cur_P / 160.0)), 492], radius=8, fill=RED)

        d.text((895, 530), "2× по-голям ток →", fill=DARK, font=fnt(23, True))
        d.text((895, 562), "4× повече топлина!", fill=RED, font=fnt(25, True))
        d.text((895, 614), "Q = I² · R · t  [J]", fill=NAVY, font=fnt(26, True))
        frames.append(img)
    save_gif("anim_joule_power.gif", frames, 75)


# 7. Electrolysis (Faraday's Laws)
def make_electrolysis():
    frames = []
    N = 28
    for i in range(N):
        t = i / N
        img, d = new_frame("Електролиза — Закони на Фарадей", "Катионите (+) се отлагат върху катода (−), анионите (−) отиват към анода (+)")

        # Top battery & wires
        d.line([(360, 260), (360, 175), (595, 175)], fill=DARK, width=6)
        d.line([(685, 175), (920, 175), (920, 260)], fill=DARK, width=6)
        d.line([(605, 145), (605, 205)], fill=RED, width=7)
        d.line([(635, 160), (635, 190)], fill=BLUE, width=11)
        d.text((575, 134), "+", fill=RED, font=fnt(28, True))
        d.text((646, 134), "−", fill=BLUE, font=fnt(28, True))
        d.text((560, 208), "Източник DC", fill=NAVY, font=fnt(22, True))

        # Tank with blue CuSO4 electrolyte
        d.rectangle([200, 290, 1080, 620], fill=(224, 242, 254), outline=NAVY, width=5)
        d.text((515, 298), "Електролит (CuSO4)", fill=CYAN, font=fnt(24, True))

        # Anode (+) left, Cathode (-) right
        d.rectangle([340, 255, 380, 560], fill=RED, outline=DARK, width=3)
        d.text((220, 252), "Анод (+)", fill=RED, font=fnt(26, True))

        # Growing copper layer on cathode
        plate_w = int(6 + 18 * t)
        d.rectangle([900 - plate_w, 310, 940 + plate_w, 560], fill=COPPER, outline=ORANGE, width=2)
        d.rectangle([900, 255, 940, 560], fill=BLUE, outline=DARK, width=3)
        d.text((956, 252), "Катод (−)", fill=BLUE, font=fnt(26, True))
        d.text((956, 380), "Отложена", fill=COPPER, font=fnt(22, True))
        d.text((956, 408), "мед Cu", fill=COPPER, font=fnt(22, True))

        # Cations Cu2+ moving left -> right toward cathode
        for k in range(5):
            cx = 420 + ((k * 90 + int(t * 440)) % 440)
            cy = 370 + (k % 2) * 55
            d.ellipse([cx - 22, cy - 22, cx + 22, cy + 22], fill=COPPER, outline=DARK, width=2)
            d.text((cx - 17, cy - 12), "Cu²+", fill=(255, 255, 255), font=fnt(18, True))
        draw_arrow(d, 520, 344, 740, 344, COPPER, width=5, head=18)
        d.text((550, 316), "катиони (+) →", fill=COPPER, font=fnt(21, True))

        # Anions SO4 2- moving right -> left toward anode
        for k in range(5):
            ax = 860 - ((k * 90 + int(t * 440)) % 440)
            ay = 505 + (k % 2) * 45
            d.ellipse([ax - 22, ay - 22, ax + 22, ay + 22], fill=RED, outline=DARK, width=2)
            d.text((ax - 12, ay - 13), "−", fill=(255, 255, 255), font=fnt(26, True))
        draw_arrow(d, 740, 480, 520, 480, RED, width=5, head=18)
        d.text((555, 452), "← аниони (−)", fill=RED, font=fnt(21, True))

        d.rounded_rectangle([180, 646, 1100, 712], radius=14, fill=(248, 250, 252), outline=BLUE, width=2)
        d.text((225, 663), "m = k · I · t    |    k = M / (z · F)    |    F = 96 485 C/mol", fill=NAVY, font=fnt(26, True))
        frames.append(img)
    save_gif("anim_electrolysis.gif", frames, 75)


# 8. Semiconductor p-n Junction (Forward vs Reverse Bias)
def make_pn_junction():
    frames = []
    N = 32
    for i in range(N):
        forward = i < N // 2
        t = (i % (N // 2)) / (N // 2)
        img, d = new_frame("Полупроводников p–n преход (Диод / LED)", "В права посока пропуска ток (LED свети); в обратна — запира тока")

        # Banner indicating bias mode
        if forward:
            d.rounded_rectangle([210, 140, 1070, 195], radius=14, fill=(220, 252, 231), outline=GREEN, width=3)
            d.text((295, 152), "ПРАВА ПОСОКА: p към (+), n към (−) → ТОК ТЕЧЕ!", fill=GREEN, font=fnt(25, True))
        else:
            d.rounded_rectangle([210, 140, 1070, 195], radius=14, fill=(254, 226, 226), outline=RED, width=3)
            d.text((280, 152), "ОБРАТНА ПОСОКА: p към (−), n към (+) → ТОК = 0", fill=RED, font=fnt(25, True))

        # p-region & n-region blocks
        d.rectangle([240, 260, 640, 500], fill=(254, 226, 226), outline=DARK, width=4)
        d.rectangle([640, 260, 1040, 500], fill=(219, 234, 254), outline=DARK, width=4)
        d.text((270, 272), "p-тип (дупки +)", fill=RED, font=fnt(24, True))
        d.text((765, 272), "n-тип (електрони −)", fill=BLUE, font=fnt(24, True))

        # Depletion zone
        dep = 22 if forward else 130
        d.rectangle([640 - dep, 264, 640 + dep, 496], fill=(241, 245, 249), outline=SLATE, width=2)
        d.text((575, 512), "Обеднен слой" + (" (тесен)" if forward else " (широк!)"), fill=SLATE, font=fnt(22, True))

        # Carriers moving
        if forward:
            for k in range(6):
                hx = 280 + ((k * 65 + int(t * 360)) % 360)
                hy = 330 + (k % 3) * 52
                d.ellipse([hx - 14, hy - 14, hx + 14, hy + 14], fill=RED, outline=(255, 255, 255), width=2)
                d.text((hx - 7, hy - 13), "+", fill=(255, 255, 255), font=fnt(22, True))

                ex = 1000 - ((k * 65 + int(t * 360)) % 360)
                ey = 330 + ((k + 1) % 3) * 52
                d.ellipse([ex - 14, ey - 14, ex + 14, ey + 14], fill=BLUE, outline=(255, 255, 255), width=2)
                d.text((ex - 6, ey - 14), "−", fill=(255, 255, 255), font=fnt(22, True))
            # Glowing LED rays at junction
            for ang_deg in range(0, 360, 45):
                a = math.radians(ang_deg + t * 30)
                r1, r2 = 34, 68 + 14 * math.sin(t * 6.28)
                d.line([(640 + r1 * math.cos(a), 380 + r1 * math.sin(a)),
                        (640 + r2 * math.cos(a), 380 + r2 * math.sin(a))], fill=AMBER, width=5)
            draw_arrow(d, 110, 380, 225, 380, RED, width=8, head=22)
            draw_arrow(d, 1055, 380, 1170, 380, RED, width=8, head=22)
            d.text((115, 336), "I > 0", fill=RED, font=fnt(26, True))
            d.text((1070, 336), "I > 0", fill=RED, font=fnt(26, True))
        else:
            # Carriers pulled away to edges
            pull = int(20 * math.sin(t * math.pi))
            for k in range(5):
                hx = 290 + (k % 2) * 45 - pull
                hy = 325 + k * 34
                d.ellipse([hx - 14, hy - 14, hx + 14, hy + 14], fill=RED)
                d.text((hx - 7, hy - 13), "+", fill=(255, 255, 255), font=fnt(22, True))
                ex = 990 - (k % 2) * 45 + pull
                ey = 325 + k * 34
                d.ellipse([ex - 14, ey - 14, ex + 14, ey + 14], fill=BLUE)
                d.text((ex - 6, ey - 14), "−", fill=(255, 255, 255), font=fnt(22, True))
            d.text((110, 364), "I = 0 A", fill=SLATE, font=fnt(26, True))
            d.text((1065, 364), "I = 0 A", fill=SLATE, font=fnt(26, True))

        d.rounded_rectangle([130, 580, 1150, 695], radius=14, fill=(248, 250, 252), outline=GRID, width=2)
        d.text((160, 598), "Силициев диод (Si): прав пад U_F ≈ 0,7 V   |   LED: U_LED ≈ 1,8–3,3 V", fill=NAVY, font=fnt(24, True))
        d.text((160, 640), "Токоограничаващ резистор за LED:  R = (U_захр − U_LED) / I_LED", fill=GREEN, font=fnt(24, True))
        frames.append(img)
    save_gif("anim_pn_junction.gif", frames, 100)


# 9. Magnetic Field & Right-Hand Rule
def make_right_hand_magnetic():
    frames = []
    N = 28
    for i in range(N):
        t = i / N
        img, d = new_frame("Магнитно поле — Правило на дясната ръка", "Ток I създава затворени магнитни линии B около проводник и в соленоид")
        d.line([(640, 145), (640, 705)], fill=GRID, width=4)

        # LEFT: Straight wire with current OUT of page (dot) -> CCW magnetic loops
        cx, cy = 330, 405
        d.text((120, 148), "Прав проводник (ток (•) към теб)", fill=NAVY, font=fnt(26, True))
        for r in [90, 155, 215]:
            d.ellipse([cx - r, cy - r, cx + r, cy + r], outline=BLUE, width=4)
            # 2 animated arrows rotating CCW
            for k in range(2):
                ang = -2 * math.pi * t + k * math.pi + r * 0.01
                ax = cx + r * math.cos(ang)
                ay = cy + r * math.sin(ang)
                tx = ax + 24 * math.sin(ang)  # CCW tangent
                ty = ay - 24 * math.cos(ang)
                draw_arrow(d, ax, ay, tx, ty, BLUE, width=5, head=18)
        # Central wire
        d.ellipse([cx - 28, cy - 28, cx + 28, cy + 28], fill=(254, 226, 226), outline=RED, width=5)
        d.ellipse([cx - 10, cy - 10, cx + 10, cy + 10], fill=RED)
        d.text((cx - 26, cy + 34), "I (•)", fill=RED, font=fnt(22, True))
        d.text((100, 646), "B = μ0·I / (2πr)   |   H = I / (2πr)", fill=NAVY, font=fnt(24, True))

        # RIGHT: Solenoid (coil) magnetic field lines N -> S
        d.text((735, 148), "Дълга бобина (соленоид)", fill=NAVY, font=fnt(26, True))
        sx1, sx2, sy = 760, 1120, 405
        # Field loops outside
        for h_off in [-155, -95, 95, 155]:
            d.arc([sx1 - 60, sy - abs(h_off), sx2 + 60, sy + abs(h_off)],
                  180 if h_off < 0 else 0, 360 if h_off < 0 else 180, fill=(147, 197, 253), width=4)
        # Straight internal flux arrows moving Left (S) -> Right (N)
        for y_line in [sy - 32, sy, sy + 32]:
            d.line([(sx1 - 70, y_line), (sx2 + 70, y_line)], fill=BLUE, width=4)
            px = sx1 - 40 + int((t * 420) % 420)
            draw_arrow(d, px, y_line, px + 34, y_line, BLUE, width=5, head=16)

        # Coil turns
        for k in range(7):
            tx = sx1 + 25 + k * 52
            d.rounded_rectangle([tx - 10, sy - 64, tx + 10, sy + 64], radius=8, fill=COPPER, outline=DARK, width=2)
        d.text((sx1 - 55, sy - 105), "S", fill=BLUE, font=fnt(34, True))
        d.text((sx2 + 28, sy - 105), "N", fill=RED, font=fnt(34, True))
        d.text((725, 646), "B = μ0·μr·(N/l)·I   |   Φ = B·S·cos α", fill=NAVY, font=fnt(24, True))
        frames.append(img)
    save_gif("anim_right_hand_magnetic.gif", frames, 70)


# 10. Ampere Force (Left-Hand Rule) - Explicitly Requested!
def make_ampere_force():
    frames = []
    N = 28
    for i in range(N):
        t = i / N
        img, d = new_frame("Сила на Ампер — Правило на лявата ръка", "F = B · I · l · sin α  (принцип на работа на електродвигателя!)")

        # Magnetic field box (B going INTO the page: blue X marks)
        d.rounded_rectangle([80, 160, 820, 620], radius=22, fill=(239, 246, 255), outline=BLUE, width=3)
        d.text((110, 174), "Магнитно поле B (× влиза в екрана)", fill=BLUE, font=fnt(25, True))
        for gx in range(145, 790, 110):
            for gy in range(250, 590, 95):
                d.line([(gx - 12, gy - 12), (gx + 12, gy + 12)], fill=(96, 165, 250), width=4)
                d.line([(gx + 12, gy - 12), (gx - 12, gy + 12)], fill=(96, 165, 250), width=4)

        # Animated conductor shifting left under Ampere force F
        shift = int(75 * (0.5 - 0.5 * math.cos(2 * math.pi * t)))
        wx = 520 - shift
        # Conductor rails (top and bottom)
        d.line([(200, 230), (680, 230)], fill=SLATE, width=6)
        d.line([(200, 550), (680, 550)], fill=SLATE, width=6)
        # Moving wire bar
        d.rounded_rectangle([wx - 22, 224, wx + 22, 556], radius=10, fill=(254, 240, 138), outline=DARK, width=4)
        # Upward current I arrows inside conductor
        for k in range(4):
            ay = 530 - ((k * 82 + int(t * 320)) % 300)
            draw_arrow(d, wx, ay, wx, ay - 38, RED, width=6, head=18)
        d.text((wx + 34, 310), "Ток I ↑", fill=RED, font=fnt(28, True))
        d.text((wx + 34, 348), "l = 0,5 m", fill=SLATE, font=fnt(22, True))

        # Big bright GREEN Ampere Force arrow pointing LEFT
        draw_arrow(d, wx - 28, 390, wx - 185, 390, GREEN, width=12, head=34)
        d.text((wx - 210, 336), "Сила на Ампер", fill=GREEN, font=fnt(24, True))
        d.text((wx - 150, 412), "F = B·I·l", fill=GREEN, font=fnt(28, True))

        # Right side: Left-Hand Rule checklist + Power/Work
        d.rounded_rectangle([855, 160, 1230, 680], radius=18, fill=(248, 250, 252), outline=GRID, width=3)
        d.text((882, 182), "Правило на", fill=NAVY, font=fnt(28, True))
        d.text((882, 216), "лявата ръка:", fill=NAVY, font=fnt(28, True))
        d.text((882, 272), "1. B влиза в дланта (×)", fill=BLUE, font=fnt(22, True))
        d.text((882, 314), "2. 4 пръста → ток I (↑)", fill=RED, font=fnt(22, True))
        d.text((882, 356), "3. Палецът → сила F (←)", fill=GREEN, font=fnt(22, True))

        d.rounded_rectangle([880, 416, 1205, 550], radius=14, fill=(220, 252, 231), outline=GREEN, width=2)
        d.text((898, 432), "F = B · I · l · sin α", fill=NAVY, font=fnt(26, True))
        d.text((898, 474), "α = 90° → F = MAX", fill=GREEN, font=fnt(22, True))
        d.text((898, 506), "α = 0°  → F = 0 N", fill=SLATE, font=fnt(22, False))

        d.text((882, 578), "Механична мощност:", fill=DARK, font=fnt(22, True))
        d.text((882, 610), "P = F · v = B·I·l·v", fill=ORANGE, font=fnt(24, True))
        d.text((882, 644), "(двигателно действие)", fill=SLATE, font=fnt(20, False))

        d.text((100, 646), "Пример: B = 0,8 T, I = 5 A, l = 0,2 m → F = 0,8 · 5 · 0,2 = 0,8 N", fill=NAVY, font=fnt(24, True))
        frames.append(img)
    save_gif("anim_ampere_force.gif", frames, 70)


# 11. Lorentz Force (Charged particles in Magnetic Field)
def make_lorentz_force():
    frames = []
    N = 28
    for i in range(N):
        t = i / N
        img, d = new_frame("Сила на Лоренц върху движещ се заряд", "F = q · v · B · sin α  —  положителният и отрицателният заряд завиват в обратни посоки")
        d.rounded_rectangle([80, 155, 1200, 620], radius=22, fill=(239, 246, 255), outline=BLUE, width=3)
        for gx in range(150, 1160, 120):
            for gy in range(215, 595, 100):
                d.line([(gx - 10, gy - 10), (gx + 10, gy + 10)], fill=(147, 197, 253), width=4)
                d.line([(gx + 10, gy - 10), (gx - 10, gy + 10)], fill=(147, 197, 253), width=4)
        d.text((108, 170), "Поле B (× влиза в екрана)", fill=BLUE, font=fnt(24, True))

        # Orbit 1: Positive charge (+q) curving CCW (center 420, 390)
        cx1, cy1, r1 = 420, 390, 130
        d.ellipse([cx1 - r1, cy1 - r1, cx1 + r1, cy1 + r1], outline=(252, 165, 165), width=4)
        ang1 = -2 * math.pi * t
        px1 = cx1 + r1 * math.cos(ang1)
        py1 = cy1 + r1 * math.sin(ang1)
        # Velocity tangent (CCW) & Force inward
        vx1, vy1 = px1 + 75 * math.sin(ang1), py1 - 75 * math.cos(ang1)
        fx1, fy1 = px1 - 70 * math.cos(ang1), py1 - 70 * math.sin(ang1)
        draw_arrow(d, px1, py1, vx1, vy1, ORANGE, width=7, head=20)
        draw_arrow(d, px1, py1, fx1, fy1, GREEN, width=7, head=20)
        d.text((vx1 + 6, vy1 - 12), "v", fill=ORANGE, font=fnt(24, True))
        d.text((fx1 - 22, fy1 - 12), "F", fill=GREEN, font=fnt(24, True))
        d.ellipse([px1 - 22, py1 - 22, px1 + 22, py1 + 22], fill=RED, outline=DARK, width=3)
        d.text((px1 - 10, py1 - 16), "+", fill=(255, 255, 255), font=fnt(28, True))
        d.text((310, 540), "Протон (+q): наляво/CCW", fill=RED, font=fnt(24, True))

        # Orbit 2: Electron (-e) curving CW (center 860, 390)
        cx2, cy2, r2 = 860, 390, 130
        d.ellipse([cx2 - r2, cy2 - r2, cx2 + r2, cy2 + r2], outline=(147, 197, 253), width=4)
        ang2 = 2 * math.pi * t
        px2 = cx2 + r2 * math.cos(ang2)
        py2 = cy2 + r2 * math.sin(ang2)
        vx2, vy2 = px2 - 75 * math.sin(ang2), py2 + 75 * math.cos(ang2)
        fx2, fy2 = px2 - 70 * math.cos(ang2), py2 - 70 * math.sin(ang2)
        draw_arrow(d, px2, py2, vx2, vy2, ORANGE, width=7, head=20)
        draw_arrow(d, px2, py2, fx2, fy2, GREEN, width=7, head=20)
        d.text((vx2 + 6, vy2 - 12), "v", fill=ORANGE, font=fnt(24, True))
        d.text((fx2 - 22, fy2 - 12), "F", fill=GREEN, font=fnt(24, True))
        d.ellipse([px2 - 22, py2 - 22, px2 + 22, py2 + 22], fill=BLUE, outline=DARK, width=3)
        d.text((px2 - 9, py2 - 17), "−", fill=(255, 255, 255), font=fnt(28, True))
        d.text((735, 540), "Електрон (−e): надясно/CW", fill=BLUE, font=fnt(24, True))

        d.text((130, 654), "Оранжево: скорост v   |   Зелено: сила на Лоренц F перп. v (винаги към центъра)", fill=NAVY, font=fnt(25, True))
        frames.append(img)
    save_gif("anim_lorentz_force.gif", frames, 70)


# 12. Faraday's Law & Lenz's Law
def make_faraday_lenz():
    frames = []
    N = 32
    for i in range(N):
        t = i / N
        # Magnet oscillates into and out of coil
        pos = math.sin(2 * math.pi * t)       # -1 .. +1
        vel = math.cos(2 * math.pi * t)       # derivative -> proportional to induced emf!
        img, d = new_frame("Електромагнитна индукция — Фарадей и Ленц", "Само ПРОМЕНЯЩ се магнитен поток Φ(t) индуцира напрежение e = −N·ΔΦ/Δt")

        mx = int(280 + 170 * pos)
        my = 360
        # Bar magnet S | N
        d.rectangle([mx - 120, my - 40, mx, my + 40], fill=BLUE, outline=DARK, width=4)
        d.rectangle([mx, my - 40, mx + 120, my + 40], fill=RED, outline=DARK, width=4)
        d.text((mx - 74, my - 20), "S", fill=(255, 255, 255), font=fnt(34, True))
        d.text((mx + 46, my - 20), "N", fill=(255, 255, 255), font=fnt(34, True))

        # Velocity vector on magnet
        if abs(vel) > 0.15:
            vx2 = mx + int(90 * vel)
            draw_arrow(d, mx, my - 68, vx2, my - 68, GREEN, width=7, head=22)
            d.text((mx - 30, my - 108), "v →" if vel > 0 else "← v", fill=GREEN, font=fnt(26, True))
        else:
            d.text((mx - 65, my - 100), "v = 0 (стои)", fill=SLATE, font=fnt(24, True))

        # Coil on the right (x=590..850)
        cx1, cx2 = 590, 840
        # Flux arrows inside coil
        flux_w = max(2, int(2 + 6 * (pos + 1) / 2))
        for fy in [my - 32, my, my + 32]:
            draw_arrow(d, mx + 125, fy, cx2 + 30, fy, CYAN, width=flux_w, head=16)

        for k in range(5):
            tx = cx1 + k * 56
            d.rounded_rectangle([tx - 14, my - 88, tx + 14, my + 88], radius=12, fill=COPPER, outline=DARK, width=3)
        d.text((cx1 + 35, my - 128), "Намотка с N навивки", fill=NAVY, font=fnt(25, True))

        # Wires from coil to galvanometer
        d.line([(cx1, my + 88), (cx1, 565), (960, 565), (960, 440)], fill=DARK, width=5)
        d.line([(cx2 - 16, my + 88), (cx2 - 16, 520), (1080, 520), (1080, 440)], fill=DARK, width=5)

        # Induced current direction arrow on wire
        if vel > 0.15:
            draw_arrow(d, 700, 565, 810, 565, RED, width=8, head=22)
            d.text((625, 580), "Индуциран ток (+)", fill=RED, font=fnt(23, True))
        elif vel < -0.15:
            draw_arrow(d, 810, 565, 700, 565, PURPLE, width=8, head=22)
            d.text((625, 580), "Индуциран ток (−)", fill=PURPLE, font=fnt(23, True))
        else:
            d.text((665, 580), "e = 0 V (няма промяна)", fill=SLATE, font=fnt(23, True))

        # Galvanometer gauge
        gx, gy = 1020, 330
        d.ellipse([gx - 110, gy - 110, gx + 110, gy + 110], fill=(248, 250, 252), outline=NAVY, width=6)
        d.text((gx - 16, gy - 88), "0", fill=DARK, font=fnt(24, True))
        d.text((gx - 84, gy - 20), "−", fill=PURPLE, font=fnt(32, True))
        d.text((gx + 68, gy - 20), "+", fill=RED, font=fnt(32, True))
        d.text((gx - 42, gy + 44), "Галв. e", fill=NAVY, font=fnt(24, True))
        needle_ang = -math.pi / 2 + vel * 1.15
        draw_arrow(d, gx, gy + 15, gx + 82 * math.cos(needle_ang), gy + 15 + 82 * math.sin(needle_ang), RED if vel >= 0 else PURPLE, width=7, head=20)

        d.rounded_rectangle([120, 645, 1160, 710], radius=14, fill=(254, 243, 199), outline=AMBER, width=2)
        d.text((160, 662), "Закон на Фарадей:  e = −N · ΔΦ / Δt   (знакът „−“ = Правило на Ленц)", fill=NAVY, font=fnt(26, True))
        frames.append(img)
    save_gif("anim_faraday_lenz.gif", frames, 70)


# 13. AC Generator & Sine Wave Synchronization
def make_ac_generator():
    frames = []
    N = 32
    for i in range(N):
        t = i / N
        ang = 2 * math.pi * t
        img, d = new_frame("Променливотоков генератор и Синусоида", "Въртенето на рамка в магнитно поле ражда u(t) = Um·sin(ωt) — 230 V / 50 Hz")

        # Left: Generator poles N (left red) & S (right blue)
        gcx, gcy = 285, 385
        d.rectangle([70, 260, 155, 510], fill=RED, outline=DARK, width=4)
        d.text((98, 362), "N", fill=(255, 255, 255), font=fnt(42, True))
        d.rectangle([415, 260, 500, 510], fill=BLUE, outline=DARK, width=4)
        d.text((444, 362), "S", fill=(255, 255, 255), font=fnt(42, True))
        # Magnetic field arrows N -> S
        for fy in [300, 385, 470]:
            draw_arrow(d, 165, fy, 405, fy, (147, 197, 253), width=4, head=16)

        # Rotating coil cross-section (two conductors at radius 85)
        r = 85
        x1, y1 = gcx + r * math.cos(ang), gcy - r * math.sin(ang)
        x2, y2 = gcx - r * math.cos(ang), gcy + r * math.sin(ang)
        d.line([(x1, y1), (x2, y2)], fill=COPPER, width=10)
        d.ellipse([x1 - 18, y1 - 18, x1 + 18, y1 + 18], fill=ORANGE, outline=DARK, width=3)
        d.ellipse([x2 - 18, y2 - 18, x2 + 18, y2 + 18], fill=GREEN, outline=DARK, width=3)
        d.text((155, 536), f"Ъгъл ωt = {int(t*360)}°", fill=NAVY, font=fnt(26, True))
        d.text((110, 578), "Em = N · B · S · ω", fill=SLATE, font=fnt(24, True))

        # Right: Synchronized Sine Wave
        gx, gy, gw, gh = 580, 390, 610, 165
        d.line([(gx, gy), (gx + gw, gy)], fill=DARK, width=4)
        d.line([(gx, gy - gh - 25), (gx, gy + gh + 25)], fill=DARK, width=4)
        d.text((gx + 10, gy - gh - 35), "u [V]", fill=NAVY, font=fnt(24, True))
        d.text((gx + gw - 30, gy + 12), "t", fill=NAVY, font=fnt(24, True))

        # RMS dashed line (U = Um / sqrt(2) = 230 V)
        y_rms = gy - int(gh * 0.707)
        for dx in range(gx, gx + gw, 24):
            d.line([(dx, y_rms), (dx + 12, y_rms)], fill=GREEN, width=3)
        d.text((gx + gw - 220, y_rms - 30), "U = 230 V (ефект.)", fill=GREEN, font=fnt(20, True))
        d.text((gx + 14, gy - gh - 2), "+Um = +325 V", fill=RED, font=fnt(20, True))
        d.text((gx + 14, gy + gh - 24), "−Um = −325 V", fill=BLUE, font=fnt(20, True))

        # Full grey reference wave
        pts_all = [(gx + s * gw / 100, gy - gh * math.sin(2 * math.pi * s / 100)) for s in range(101)]
        d.line(pts_all, fill=GRID, width=4)
        # Drawn colored wave up to current angle
        cur_x = gx + t * gw
        cur_y = gy - gh * math.sin(ang)
        pts_cur = [(gx + s * gw / 100, gy - gh * math.sin(2 * math.pi * s / 100)) for s in range(int(t * 100) + 1)]
        if len(pts_cur) >= 2:
            d.line(pts_cur, fill=BLUE, width=7)
        d.ellipse([cur_x - 13, cur_y - 13, cur_x + 13, cur_y + 13], fill=RED, outline=(255, 255, 255), width=3)
        # Vertical live value bar
        d.line([(cur_x, gy), (cur_x, cur_y)], fill=RED, width=4)

        val_v = 325.0 * math.sin(ang)
        d.rounded_rectangle([580, 620, 1190, 695], radius=14, fill=(239, 246, 255), outline=BLUE, width=2)
        d.text((610, 640), f"u(t) = {val_v:+6.0f} V   |   T = 20 ms   |   f = 50 Hz", fill=NAVY, font=fnt(26, True))
        frames.append(img)
    save_gif("anim_ac_generator.gif", frames, 65)


# 14. Transformer (Alternating Flux & Step-down)
def make_transformer():
    frames = []
    N = 28
    for i in range(N):
        t = i / N
        sinv = math.sin(2 * math.pi * t)
        img, d = new_frame("Идеален трансформатор — Взаимна индукция", "Работи САМО с променлив ток!  U1/U2 = N1/N2 = I2/I1 = k")

        # Laminated iron core (rectangular ring)
        d.rounded_rectangle([390, 210, 890, 560], radius=18, fill=(203, 213, 225), outline=DARK, width=5)
        d.rounded_rectangle([490, 300, 790, 470], radius=10, fill=CARD, outline=DARK, width=4)
        # Lamination lines (against eddy currents)
        for lx in [415, 440, 465, 815, 840, 865]:
            d.line([(lx, 216), (lx, 554)], fill=(148, 163, 184), width=2)
        d.text((528, 362), "Ламелирана", fill=SLATE, font=fnt(24, True))
        d.text((536, 392), "сърцевина", fill=SLATE, font=fnt(24, True))

        # Animated magnetic flux arrows circulating CW when sinv > 0, CCW when sinv < 0
        flux_col = CYAN if sinv >= 0 else PURPLE
        strength = int(3 + 7 * abs(sinv))
        if abs(sinv) > 0.15:
            if sinv > 0:
                draw_arrow(d, 560, 255, 720, 255, flux_col, width=strength, head=22)
                draw_arrow(d, 720, 515, 560, 515, flux_col, width=strength, head=22)
            else:
                draw_arrow(d, 720, 255, 560, 255, flux_col, width=strength, head=22)
                draw_arrow(d, 560, 515, 720, 515, flux_col, width=strength, head=22)
        d.text((575, 218), "Поток Φ(t)", fill=flux_col, font=fnt(23, True))

        # Primary winding N1 (10 turns, RED)
        for k in range(8):
            yy = 295 + k * 25
            d.line([(365, yy), (505, yy + 10)], fill=RED, width=7)
        d.line([(210, 295), (365, 295)], fill=DARK, width=5)
        d.line([(210, 480), (365, 480)], fill=DARK, width=5)
        d.ellipse([165, 345, 255, 435], fill=(254, 242, 242), outline=RED, width=4)
        d.text((196, 365), "~", fill=RED, font=fnt(48, True))
        d.text((100, 225), "Първична N1=1000", fill=RED, font=fnt(24, True))
        d.text((100, 495), "U1 = 230 V", fill=RED, font=fnt(26, True))
        d.text((100, 530), "I1 = 2 A", fill=RED, font=fnt(26, True))

        # Secondary winding N2 (4 turns, GREEN)
        for k in range(4):
            yy = 325 + k * 42
            d.line([(775, yy), (915, yy + 12)], fill=GREEN, width=8)
        d.line([(915, 325), (1070, 325)], fill=DARK, width=5)
        d.line([(915, 463), (1070, 463)], fill=DARK, width=5)
        # Load resistor
        d.rectangle([1046, 355, 1094, 435], fill=(220, 252, 231), outline=GREEN, width=4)
        d.text((925, 225), "Вторична N2=100", fill=GREEN, font=fnt(24, True))
        d.text((960, 495), "U2 = 23 V", fill=GREEN, font=fnt(26, True))
        d.text((960, 530), "I2 = 20 A", fill=GREEN, font=fnt(26, True))

        # Current pulses on leads
        if abs(sinv) > 0.15:
            if sinv > 0:
                draw_arrow(d, 260, 275, 340, 275, RED, width=6, head=18)
                draw_arrow(d, 935, 305, 1025, 305, GREEN, width=8, head=22)
            else:
                draw_arrow(d, 340, 275, 260, 275, RED, width=6, head=18)
                draw_arrow(d, 1025, 305, 935, 305, GREEN, width=8, head=22)

        d.rounded_rectangle([140, 622, 1140, 698], radius=14, fill=(248, 250, 252), outline=NAVY, width=2)
        d.text((180, 642), "k = N1/N2 = 10   |   P1 = U1·I1 = 460 W  ≈  P2 = U2·I2 = 460 W", fill=NAVY, font=fnt(26, True))
        frames.append(img)
    save_gif("anim_transformer.gif", frames, 70)


# 15. Single-Phase AC Phasors, Phase Shift & Power Triangle
def make_ac_rlc_phasors():
    frames = []
    N = 32
    phi = math.radians(37)  # cos phi = 0.8 (3-4-5 triangle!)
    for i in range(N):
        t = i / N
        ang = 2 * math.pi * t
        img, d = new_frame("Еднофазен AC: Фазово изместване и Мощности P, Q, S", "Индуктивна RL верига (cos φ = 0,8): токът I изостава от напрежението U с φ = 37°")

        # Left: Rotating Phasors
        cx, cy = 240, 390
        d.ellipse([cx - 145, cy - 145, cx + 145, cy + 145], outline=GRID, width=3)
        d.line([(cx - 160, cy), (cx + 160, cy)], fill=MUTED, width=2)
        d.line([(cx, cy - 160), (cx, cy + 160)], fill=MUTED, width=2)
        # U phasor (blue)
        ux, uy = cx + 135 * math.cos(ang), cy - 135 * math.sin(ang)
        draw_arrow(d, cx, cy, ux, uy, BLUE, width=7, head=22)
        # I phasor (red, lagging by phi)
        ix, iy = cx + 100 * math.cos(ang - phi), cy - 100 * math.sin(ang - phi)
        draw_arrow(d, cx, cy, ix, iy, RED, width=7, head=22)
        d.text((115, 162), "Въртящи се фазори", fill=NAVY, font=fnt(24, True))
        d.text((115, 560), "Синьо: U  |  Червено: I", fill=SLATE, font=fnt(22, True))
        d.text((130, 594), "I изостава с φ = 37°", fill=RED, font=fnt(22, True))

        # Middle: Sine waves u(t) and i(t)
        gx, gy, gw, gh = 450, 390, 410, 130
        d.line([(gx, gy), (gx + gw, gy)], fill=DARK, width=3)
        d.line([(gx, gy - gh - 20), (gx, gy + gh + 20)], fill=DARK, width=3)
        pts_u = [(gx + s * gw / 80, gy - gh * math.sin(2 * math.pi * s / 80 + ang)) for s in range(81)]
        pts_i = [(gx + s * gw / 80, gy - (gh * 0.72) * math.sin(2 * math.pi * s / 80 + ang - phi)) for s in range(81)]
        d.line(pts_u, fill=BLUE, width=6)
        d.line(pts_i, fill=RED, width=6)
        d.text((500, 162), "Синусоиди u(t) и i(t)", fill=NAVY, font=fnt(24, True))
        d.text((480, 560), "Z = √(R² + (X_L − X_C)²)", fill=NAVY, font=fnt(23, True))
        d.text((480, 594), "cos φ = R / Z = P / S", fill=GREEN, font=fnt(23, True))

        # Right: Power Triangle P, Q, S
        d.rounded_rectangle([900, 160, 1230, 665], radius=16, fill=(248, 250, 252), outline=GRID, width=3)
        d.text((925, 182), "Триъгълник на", fill=NAVY, font=fnt(24, True))
        d.text((925, 212), "мощностите", fill=NAVY, font=fnt(24, True))
        tx1, ty1 = 930, 430
        tx2, ty2 = 1135, 430
        tx3, ty3 = 1135, 275
        d.polygon([(tx1, ty1), (tx2, ty2), (tx3, ty3)], fill=(239, 246, 255))
        d.line([(tx1, ty1), (tx2, ty2)], fill=GREEN, width=7)
        d.line([(tx2, ty2), (tx3, ty3)], fill=RED, width=7)
        d.line([(tx1, ty1), (tx3, ty3)], fill=BLUE, width=7)
        d.text((955, 442), "P [W] (активна)", fill=GREEN, font=fnt(20, True))
        d.text((1144, 336), "Q [var]", fill=RED, font=fnt(20, True))
        d.text((955, 310), "S [VA]", fill=BLUE, font=fnt(22, True))
        d.text((972, 398), "φ", fill=ORANGE, font=fnt(24, True))

        d.text((922, 500), "P = U·I·cos φ", fill=GREEN, font=fnt(22, True))
        d.text((922, 536), "Q = U·I·sin φ", fill=RED, font=fnt(22, True))
        d.text((922, 572), "S = √(P² + Q²)", fill=BLUE, font=fnt(22, True))
        d.text((922, 614), "Цел: cos φ ≥ 0,95", fill=NAVY, font=fnt(21, True))
        frames.append(img)
    save_gif("anim_ac_rlc_phasors.gif", frames, 65)


# 16. Series vs Parallel Resonance
def make_resonance():
    frames = []
    N = 32
    for i in range(N):
        t = i / (N - 1)
        # Sweep frequency ratio u = f / f0 from 0.25 to 2.0
        u_cur = 0.25 + 1.75 * t
        img, d = new_frame("Резонанс на напреженията vs Резонанс на токовете", "При f0 = 1 / (2π·√(L·C)) → X_L = X_C: последователен = MAX ток, паралелен = MIN ток")
        d.line([(640, 145), (640, 695)], fill=GRID, width=4)

        # Helper to plot curve
        def series_I(u):
            return 1.0 / math.sqrt(0.18**2 + (u - 1.0 / u)**2) * 0.18

        def parallel_I(u):
            return math.sqrt(0.22**2 + (0.65 * (u - 1.0 / u))**2)

        # LEFT: Series Resonance
        d.text((88, 152), "Последователен RLC (напрежения)", fill=NAVY, font=fnt(25, True))
        gx1, gy1, gw, gh = 95, 530, 480, 290
        d.line([(gx1, gy1), (gx1 + gw, gy1)], fill=DARK, width=4)
        d.line([(gx1, gy1), (gx1, gy1 - gh)], fill=DARK, width=4)
        d.text((gx1 - 36, gy1 - gh), "I", fill=BLUE, font=fnt(26, True))
        d.text((gx1 + gw - 16, gy1 + 10), "f", fill=DARK, font=fnt(26, True))
        pts1 = []
        for s in range(80):
            u = 0.25 + 1.75 * (s / 79.0)
            px = gx1 + (s / 79.0) * gw
            py = gy1 - min(1.0, series_I(u)) * (gh - 20)
            pts1.append((px, py))
        d.line(pts1, fill=BLUE, width=6)
        # f0 dashed line (u = 1.0 -> frac = 0.75/1.75)
        x_f0_1 = gx1 + int((0.75 / 1.75) * gw)
        d.line([(x_f0_1, gy1), (x_f0_1, gy1 - gh + 20)], fill=RED, width=3)
        d.text((x_f0_1 - 14, gy1 + 10), "f0", fill=RED, font=fnt(26, True))
        # Current dot
        dx1 = gx1 + t * gw
        dy1 = gy1 - min(1.0, series_I(u_cur)) * (gh - 20)
        d.ellipse([dx1 - 13, dy1 - 13, dx1 + 13, dy1 + 13], fill=RED, outline=(255, 255, 255), width=3)
        d.text((95, 585), "При f = f0:  Z = R (MIN) → I = MAX!", fill=RED, font=fnt(24, True))
        d.text((95, 622), "Внимание: опасни пренапрежения на L и C!", fill=SLATE, font=fnt(21, False))

        # RIGHT: Parallel Resonance
        d.text((710, 152), "Паралелен RLC (токове)", fill=NAVY, font=fnt(25, True))
        gx2, gy2 = 705, 530
        d.line([(gx2, gy2), (gx2 + gw, gy2)], fill=DARK, width=4)
        d.line([(gx2, gy2), (gx2, gy2 - gh)], fill=DARK, width=4)
        d.text((gx2 - 36, gy2 - gh), "I", fill=PURPLE, font=fnt(26, True))
        d.text((gx2 + gw - 16, gy2 + 10), "f", fill=DARK, font=fnt(26, True))
        pts2 = []
        for s in range(80):
            u = 0.25 + 1.75 * (s / 79.0)
            px = gx2 + (s / 79.0) * gw
            val = min(1.0, parallel_I(u) / 1.15)
            py = gy2 - val * (gh - 20)
            pts2.append((px, py))
        d.line(pts2, fill=PURPLE, width=6)
        x_f0_2 = gx2 + int((0.75 / 1.75) * gw)
        d.line([(x_f0_2, gy2), (x_f0_2, gy2 - gh + 20)], fill=GREEN, width=3)
        d.text((x_f0_2 - 14, gy2 + 10), "f0", fill=GREEN, font=fnt(26, True))
        dx2 = gx2 + t * gw
        dy2 = gy2 - min(1.0, parallel_I(u_cur) / 1.15) * (gh - 20)
        d.ellipse([dx2 - 13, dy2 - 13, dx2 + 13, dy2 + 13], fill=GREEN, outline=(255, 255, 255), width=3)
        d.text((705, 585), "При f = f0:  Z = MAX → I = I_R (MIN)!", fill=GREEN, font=fnt(24, True))
        d.text((705, 622), "Основа за компенсация на cos φ и филтри.", fill=SLATE, font=fnt(21, False))

        frames.append(img)
    save_gif("anim_resonance.gif", frames, 75)


# 17. Three-Phase Sine Waves + Rotating Magnetic Field
def make_three_phase():
    frames = []
    N = 32
    for i in range(N):
        t = i / N
        ang = 2 * math.pi * t
        img, d = new_frame("Трифазен ток (120°) и Въртящо се магнитно поле", "L1 (0°), L2 (120°), L3 (240°) — 230 V фазно / 400 V линейно, 50 Hz")

        # Left: 3-phase moving sine waves
        gx, gy, gw, gh = 85, 390, 620, 155
        d.line([(gx, gy), (gx + gw, gy)], fill=DARK, width=4)
        d.line([(gx, gy - gh - 25), (gx, gy + gh + 25)], fill=DARK, width=4)
        d.text((gx + 10, gy - gh - 34), "u1, u2, u3", fill=NAVY, font=fnt(24, True))
        colors_phases = [(RED, 0.0, "L1 (0°)"), (GREEN, 2 * math.pi / 3, "L2 (120°)"), (BLUE, 4 * math.pi / 3, "L3 (240°)")]
        for col, ph, lbl in colors_phases:
            pts = [(gx + s * gw / 100, gy - gh * math.sin(2 * math.pi * s / 100 - ang - ph)) for s in range(101)]
            d.line(pts, fill=col, width=6)
        # Legend under graph
        d.text((100, 590), "● L1 (0°)", fill=RED, font=fnt(25, True))
        d.text((285, 590), "● L2 (120°)", fill=GREEN, font=fnt(25, True))
        d.text((485, 590), "● L3 (240°)", fill=BLUE, font=fnt(25, True))
        d.text((100, 642), "Във всеки момент u1 + u2 + u3 = 0 (симетрична система)", fill=NAVY, font=fnt(23, True))

        # Right: 3-Phase Motor Stator with Rotating Magnetic Vector B
        cx, cy = 995, 390
        d.ellipse([cx - 175, cy - 175, cx + 175, cy + 175], fill=(241, 245, 249), outline=NAVY, width=6)
        d.ellipse([cx - 125, cy - 125, cx + 125, cy + 125], fill=CARD, outline=SLATE, width=3)
        # Stator poles L1 (top), L2 (bottom-right), L3 (bottom-left)
        poles = [
            (0, RED, "L1", math.sin(ang)),
            (120, GREEN, "L2", math.sin(ang - 2 * math.pi / 3)),
            (240, BLUE, "L3", math.sin(ang - 4 * math.pi / 3)),
        ]
        for deg, col, lbl, val in poles:
            rad = math.radians(deg - 90)
            px = cx + 150 * math.cos(rad)
            py = cy + 150 * math.sin(rad)
            r_dot = int(16 + 10 * abs(val))
            d.ellipse([px - r_dot, py - r_dot, px + r_dot, py + r_dot], fill=col, outline=DARK, width=3)
            lx = cx + 206 * math.cos(rad) - 18
            ly = cy + 206 * math.sin(rad) - 14
            d.text((lx, ly), lbl, fill=col, font=fnt(24, True))

        # Rotating resultant magnetic field vector B_res
        bx = cx + 108 * math.cos(ang - math.pi / 2)
        by = cy + 108 * math.sin(ang - math.pi / 2)
        draw_arrow(d, cx, cy, bx, by, ORANGE, width=10, head=28)
        d.ellipse([cx - 14, cy - 14, cx + 14, cy + 14], fill=NAVY)
        d.text((825, 600), "Въртящо се магнитно поле B", fill=ORANGE, font=fnt(24, True))
        d.text((835, 642), "n1 = 60·f / p (50 Hz → 3000/1500 об/min)", fill=SLATE, font=fnt(20, False))
        frames.append(img)
    save_gif("anim_three_phase.gif", frames, 65)


# 18. Star (Y) vs Delta (Δ) Connection
def make_star_delta():
    frames = []
    N = 28
    for i in range(N):
        t = i / N
        img, d = new_frame("Трифазно свързване: „Звезда“ (Y) и „Триъгълник“ (Δ)", "Звездата вдига напрежението (√3), Триъгълникът вдига тока (√3) → P_Δ = 3 · P_Y")
        d.line([(640, 145), (640, 705)], fill=GRID, width=4)

        # LEFT: STAR (Y)
        d.text((170, 150), "Звезда (Y) — с нула N", fill=NAVY, font=fnt(28, True))
        ycx, ycy = 320, 390
        p1 = (ycx, ycy - 155)
        p2 = (ycx - 145, ycy + 95)
        p3 = (ycx + 145, ycy + 95)
        d.line([p1, (ycx, ycy)], fill=RED, width=7)
        d.line([p2, (ycx, ycy)], fill=GREEN, width=7)
        d.line([p3, (ycx, ycy)], fill=BLUE, width=7)
        # Neutral wire N
        d.line([(ycx, ycy), (ycx + 170, ycy)], fill=CYAN, width=6)
        d.ellipse([ycx - 14, ycy - 14, ycx + 14, ycy + 14], fill=CYAN, outline=DARK, width=3)
        d.text((ycx + 180, ycy - 16), "N (нула)", fill=CYAN, font=fnt(24, True))
        d.text((p1[0] - 18, p1[1] - 36), "L1", fill=RED, font=fnt(26, True))
        d.text((p2[0] - 42, p2[1] - 10), "L2", fill=GREEN, font=fnt(26, True))
        d.text((p3[0] + 12, p3[1] - 10), "L3", fill=BLUE, font=fnt(26, True))
        # Animated pulses on arms
        draw_moving_dots_path(d, [p1, (ycx, ycy)], t, 2, RED, arrow=True)
        draw_moving_dots_path(d, [p2, (ycx, ycy)], (t + 0.33) % 1.0, 2, GREEN, arrow=True)
        draw_moving_dots_path(d, [p3, (ycx, ycy)], (t + 0.66) % 1.0, 2, BLUE, arrow=True)

        d.rounded_rectangle([70, 535, 595, 690], radius=14, fill=(239, 246, 255), outline=BLUE, width=2)
        d.text((95, 554), "U_л = √3 · U_ф  (400 V / 230 V)", fill=NAVY, font=fnt(24, True))
        d.text((95, 592), "I_л = I_ф   |   I_N = 0 при симетрия", fill=DARK, font=fnt(23, False))
        d.text((95, 632), "Битови контакти, пускане на двигатели", fill=SLATE, font=fnt(21, False))

        # RIGHT: DELTA (Δ)
        d.text((775, 150), "Триъгълник (Δ) — без нула", fill=NAVY, font=fnt(28, True))
        dcx, dcy = 960, 405
        d1 = (dcx, dcy - 165)
        d2 = (dcx - 150, dcy + 85)
        d3 = (dcx + 150, dcy + 85)
        d.line([d1, d2], fill=RED, width=7)
        d.line([d2, d3], fill=GREEN, width=7)
        d.line([d3, d1], fill=BLUE, width=7)
        # Line leads
        d.line([(d1[0], d1[1] - 42), d1], fill=RED, width=6)
        d.line([(d2[0] - 45, d2[1] + 22), d2], fill=GREEN, width=6)
        d.line([(d3[0] + 45, d3[1] + 22), d3], fill=BLUE, width=6)
        d.text((d1[0] + 14, d1[1] - 42), "L1", fill=RED, font=fnt(26, True))
        d.text((d2[0] - 85, d2[1] + 10), "L2", fill=GREEN, font=fnt(26, True))
        d.text((d3[0] + 50, d3[1] + 10), "L3", fill=BLUE, font=fnt(26, True))
        # Circulating phase currents
        draw_moving_dots_path(d, [d1, d2], t, 2, RED, arrow=True)
        draw_moving_dots_path(d, [d2, d3], (t + 0.33) % 1.0, 2, GREEN, arrow=True)
        draw_moving_dots_path(d, [d3, d1], (t + 0.66) % 1.0, 2, BLUE, arrow=True)

        d.rounded_rectangle([685, 535, 1215, 690], radius=14, fill=(254, 243, 199), outline=AMBER, width=2)
        d.text((710, 554), "U_л = U_ф = 400 V", fill=NAVY, font=fnt(24, True))
        d.text((710, 592), "I_л = √3 · I_ф   |   P_Δ = 3 · P_Y !", fill=RED, font=fnt(24, True))
        d.text((710, 632), "Трифазни двигатели, мощни нагреватели", fill=SLATE, font=fnt(21, False))
        frames.append(img)
    save_gif("anim_star_delta.gif", frames, 70)


# 19. Harmonics (Fourier) + Full-Wave Bridge Rectifier (Graetz)
def make_harmonics_rectifier():
    frames = []
    N = 32
    for i in range(N):
        t = i / N
        ang = 2 * math.pi * t
        img, d = new_frame("Хармоници (Фурие) и Двуполупериодно изправяне (Грец)", "Сума от 1-ва + 3-та хармонична  |  Мост на Грец превръща AC в пулсиращ DC")
        d.line([(640, 145), (640, 705)], fill=GRID, width=4)

        # LEFT: Harmonics 1st + 3rd = Distorted Wave
        d.text((90, 150), "Ред на Фурие: 50 Hz + 150 Hz", fill=NAVY, font=fnt(26, True))
        gx, gy, gw, gh = 85, 380, 510, 145
        d.line([(gx, gy), (gx + gw, gy)], fill=DARK, width=3)
        d.line([(gx, gy - gh - 20), (gx, gy + gh + 20)], fill=DARK, width=3)
        p1 = [(gx + s * gw / 100, gy - gh * 0.85 * math.sin(2 * math.pi * s / 100 - ang)) for s in range(101)]
        p3 = [(gx + s * gw / 100, gy - gh * 0.30 * math.sin(6 * math.pi * s / 100 - 3 * ang)) for s in range(101)]
        psum = [(gx + s * gw / 100, gy - gh * (0.85 * math.sin(2 * math.pi * s / 100 - ang) + 0.30 * math.sin(6 * math.pi * s / 100 - 3 * ang))) for s in range(101)]
        d.line(p1, fill=(148, 163, 184), width=4)
        d.line(p3, fill=CYAN, width=4)
        d.line(psum, fill=RED, width=7)
        d.text((88, 560), "Сиво: 1-ва (50 Hz)   Циан: 3-та (150 Hz)", fill=SLATE, font=fnt(21, True))
        d.text((88, 594), "Червено: изкривена вълна (THD ≈ 35%)", fill=RED, font=fnt(22, True))
        d.text((88, 634), "I = √(I0² + I1² + I3² + …)  (енергетично!)", fill=NAVY, font=fnt(22, True))

        # RIGHT: Full-Wave Rectification (Graetz Bridge)
        d.text((690, 150), "Двуполупериодно изправяне (Грец)", fill=NAVY, font=fnt(26, True))
        gx2, gy2, gw2, gh2 = 695, 455, 510, 180
        d.line([(gx2, gy2), (gx2 + gw2, gy2)], fill=DARK, width=4)
        d.line([(gx2, gy2 - gh2 - 20), (gx2, gy2 + 60)], fill=DARK, width=4)
        # Original AC dashed grey
        pac = [(gx2 + s * gw2 / 100, gy2 - gh2 * 0.9 * math.sin(2 * math.pi * s / 100 - ang)) for s in range(101)]
        d.line(pac, fill=GRID, width=4)
        # Rectified |sin| in bright purple/green
        prec = [(gx2 + s * gw2 / 100, gy2 - gh2 * 0.9 * abs(math.sin(2 * math.pi * s / 100 - ang))) for s in range(101)]
        d.line(prec, fill=PURPLE, width=7)
        # Average DC line U_avg = 2*Um/pi = 0.637 * Um
        y_avg = gy2 - int(gh2 * 0.9 * 0.637)
        for dx in range(gx2, gx2 + gw2, 24):
            d.line([(dx, y_avg), (dx + 12, y_avg)], fill=GREEN, width=4)
        d.text((gx2 + 230, y_avg - 34), "U_ср = 2·Um / π ≈ 0,637·Um", fill=GREEN, font=fnt(21, True))

        # Active diode pair indicator
        pos_half = math.sin(ang) >= 0
        badge_txt = "Провеждат диоди D1 + D3 (+ полувълна)" if pos_half else "Провеждат диоди D2 + D4 (− полувълна)"
        badge_col = GREEN if pos_half else BLUE
        d.rounded_rectangle([695, 550, 1205, 605], radius=12, fill=(248, 250, 252), outline=badge_col, width=3)
        d.text((718, 564), badge_txt, fill=badge_col, font=fnt(22, True))
        d.text((695, 634), "U_еф = Um / √2   |   С филтър C → гладък DC", fill=NAVY, font=fnt(22, True))
        frames.append(img)
    save_gif("anim_harmonics_rectifier.gif", frames, 65)


# 20. Home Appliances: Boiler, Stove & Inverter Air Conditioner
def make_home_appliances():
    frames = []
    N = 28
    for i in range(N):
        t = i / N
        img, d = new_frame("Домашни уреди: Бойлер, Печка и Инверторен климатик", "Табло (L кафяв, N син, PE жълто-зелен) + ДТЗ 30 mA — реални токове, мощности и кабели")

        # Left: Home distribution panel (Ел. табло)
        d.rounded_rectangle([55, 165, 295, 650], radius=16, fill=(241, 245, 249), outline=NAVY, width=5)
        d.text((92, 180), "ЕЛ. ТАБЛО", fill=NAVY, font=fnt(28, True))
        d.text((88, 216), "230V / 400V", fill=SLATE, font=fnt(22, True))
        # Main RCD badge
        d.rounded_rectangle([78, 255, 272, 315], radius=10, fill=(254, 226, 226), outline=RED, width=3)
        d.text((95, 272), "ДТЗ 30 mA", fill=RED, font=fnt(24, True))
        # 3 breakers
        breakers = [
            (345, "B16A · 2,5mm²", ORANGE),
            (465, "C25A · 4-6mm²", RED),
            (585, "B16A · 2,5mm²", CYAN),
        ]
        for by, lbl, col in breakers:
            d.rounded_rectangle([78, by - 22, 272, by + 26], radius=8, fill=CARD, outline=col, width=3)
            d.text((88, by - 10), lbl, fill=DARK, font=fnt(21, True))

        # Wire lines from panel to 3 appliances
        appliances = [
            (345, "Бойлер 3 kW (активен товар)", "I = 13 A · cos φ = 1,0 · Задълж. ДТЗ + PE!", ORANGE, (255, 237, 213), 1.0),
            (465, "Готварска печка 7,2 kW", "1ф: 31,3 A (6mm²)  |  3ф: 3×10,4 A (2,5mm²)", RED, (254, 226, 226), 1.6),
            (585, "Инверторен климатик (12k BTU)", "P_ел = 0,9 kW (4,1 A) → Q_топл = 3,5 kW (COP≈4)", CYAN, (224, 242, 254), 0.65),
        ]
        for ay, title, sub, col, bg_c, spd in appliances:
            # Phase L (brown), Neutral N (blue), PE (green) wires
            d.line([(295, ay - 8), (540, ay - 8)], fill=(120, 53, 15), width=6)
            d.line([(295, ay + 6), (540, ay + 6)], fill=BLUE, width=4)
            d.line([(295, ay + 18), (540, ay + 18)], fill=GREEN, width=4)
            # Animated current arrows on L wire proportional to current
            draw_moving_dots_path(d, [(305, ay - 8), (535, ay - 8)], (t * spd) % 1.0, 3, col, arrow=True)
            # Appliance card
            d.rounded_rectangle([545, ay - 46, 1225, ay + 48], radius=14, fill=bg_c, outline=col, width=3)
            d.text((570, ay - 36), title, fill=NAVY, font=fnt(26, True))
            d.text((570, ay + 4), sub, fill=DARK, font=fnt(22, True))

        # Wire color legend at top-right
        d.rounded_rectangle([330, 155, 1225, 225], radius=12, fill=(248, 250, 252), outline=GRID, width=2)
        d.text((352, 176), "БДС HD 308:   ■ L Фаза (кафяв)", fill=(120, 53, 15), font=fnt(23, True))
        d.text((740, 176), "■ N Нула (син)", fill=BLUE, font=fnt(23, True))
        d.text((945, 176), "■ PE Земя (жълто-зел.)", fill=GREEN, font=fnt(23, True))

        d.text((345, 668), "Скоростта на стрелките показва големината на тока I = P / (U·cos φ)!", fill=NAVY, font=fnt(24, True))
        frames.append(img)
    save_gif("anim_home_appliances.gif", frames, 75)


# 21. Solar Panel + MPPT + LiFePO4 Battery + Inverter + AVR Panel
def make_solar_battery_avr():
    frames = []
    N = 32
    for i in range(N):
        day_mode = i < N // 2
        t = (i % (N // 2)) / (N // 2)
        img, d = new_frame("Соларна система с батерии и АВР табло (ATS)", "PV панели → MPPT → LiFePO4 батерия → Инвертор 230V → АВР табло ↔ Мрежа ЕРП")

        # Mode banner
        if day_mode:
            d.rounded_rectangle([240, 138, 1040, 190], radius=12, fill=(220, 252, 231), outline=GREEN, width=3)
            d.text((295, 150), "СЛЪНЧЕВ РЕЖИМ: PV зарежда батерията и захранва дома!", fill=GREEN, font=fnt(24, True))
        else:
            d.rounded_rectangle([240, 138, 1040, 190], radius=12, fill=(219, 234, 254), outline=BLUE, width=3)
            d.text((270, 150), "НОЩ / СЛАБА БАТЕРИЯ: АВР превключва плавно към МРЕЖАТА!", fill=BLUE, font=fnt(24, True))

        # Sun / Moon icon top-left
        if day_mode:
            d.ellipse([75, 215, 145, 285], fill=YELLOW, outline=ORANGE, width=4)
            # Animated sun rays hitting panel
            ray_off = int(12 * math.sin(2 * math.pi * t))
            draw_arrow(d, 145, 275, 185 + ray_off, 305 + ray_off // 2, ORANGE, width=5, head=14)
        else:
            d.ellipse([75, 215, 140, 280], fill=(148, 163, 184), outline=NAVY, width=3)
            d.text((88, 290), "Нощ", fill=SLATE, font=fnt(20, True))

        # 1. Solar Panel PV
        d.rounded_rectangle([95, 315, 285, 435], radius=12, fill=(30, 64, 175), outline=DARK, width=4)
        for gx in [145, 195, 245]:
            d.line([(gx, 315), (gx, 435)], fill=(147, 197, 253), width=2)
        d.line([(95, 375), (285, 375)], fill=(147, 197, 253), width=2)
        d.text((112, 444), "PV панели (DC)", fill=NAVY, font=fnt(22, True))

        # 2. Hybrid Inverter + MPPT
        d.rounded_rectangle([390, 285, 620, 455], radius=16, fill=(240, 253, 244), outline=GREEN, width=4)
        d.text((425, 305), "MPPT +", fill=GREEN, font=fnt(26, True))
        d.text((425, 338), "ИНВЕРТОР", fill=NAVY, font=fnt(26, True))
        d.text((425, 378), "DC → AC 230V", fill=SLATE, font=fnt(21, True))
        d.text((425, 408), "Чиста синусоида", fill=GREEN, font=fnt(19, True))

        # 3. LiFePO4 Battery below Inverter
        d.rounded_rectangle([390, 525, 630, 635], radius=12, fill=(254, 249, 195), outline=AMBER, width=4)
        lvl = int(50 + 40 * t) if day_mode else 18
        bar_col = GREEN if day_mode else RED
        d.rectangle([412, 578, 412 + int(196 * lvl / 100), 618], fill=bar_col)
        d.rectangle([412, 578, 608, 618], outline=DARK, width=2)
        d.text((410, 536), f"LiFePO4 48V ({lvl}%)", fill=DARK, font=fnt(20, True))

        # 4. Grid Backup (bottom-right of inverter)
        d.rounded_rectangle([720, 525, 920, 625], radius=12, fill=(239, 246, 255), outline=BLUE, width=4)
        d.text((748, 544), "МРЕЖА ЕРП", fill=BLUE, font=fnt(23, True))
        d.text((752, 580), "230 V / 50 Hz", fill=DARK, font=fnt(21, True))

        # 5. AVR Panel (ATS)
        d.rounded_rectangle([720, 285, 930, 455], radius=16, fill=(248, 250, 252), outline=NAVY, width=5)
        d.text((748, 302), "АВР ТАБЛО", fill=NAVY, font=fnt(26, True))
        d.text((765, 334), "(ATS)", fill=SLATE, font=fnt(21, True))
        # Visual switch blade inside AVR
        d.ellipse([745, 368, 763, 386], fill=GREEN)   # Solar input terminal
        d.ellipse([745, 418, 763, 436], fill=BLUE)    # Grid input terminal
        d.ellipse([892, 392, 910, 410], fill=DARK)    # Home output terminal
        if day_mode:
            d.line([(754, 377), (901, 401)], fill=GREEN, width=8)
        else:
            d.line([(754, 427), (901, 401)], fill=BLUE, width=8)

        # 6. Home Load on right
        d.rounded_rectangle([1015, 295, 1232, 450], radius=16, fill=(255, 247, 237), outline=ORANGE, width=4)
        d.text((1042, 315), "ДОМ / ТОВАР", fill=ORANGE, font=fnt(22, True))
        d.text((1042, 355), "• Бойлер", fill=DARK, font=fnt(21, False))
        d.text((1042, 383), "• Климатик", fill=DARK, font=fnt(21, False))
        d.text((1042, 411), "• Осветление", fill=DARK, font=fnt(21, False))

        # Wires & animated power flows
        d.line([(285, 375), (390, 375)], fill=DARK, width=5)
        d.line([(505, 455), (505, 525)], fill=DARK, width=5)
        d.line([(620, 377), (720, 377)], fill=DARK, width=5)
        d.line([(820, 525), (820, 455)], fill=DARK, width=5)
        d.line([(930, 401), (1015, 401)], fill=DARK, width=6)

        if day_mode:
            draw_moving_dots_path(d, [(290, 375), (385, 375)], t, 2, ORANGE, arrow=True)
            draw_moving_dots_path(d, [(505, 460), (505, 520)], t, 2, GREEN, arrow=True)
            draw_moving_dots_path(d, [(625, 377), (715, 377)], t, 2, GREEN, arrow=True)
            draw_moving_dots_path(d, [(935, 401), (1010, 401)], t, 2, GREEN, arrow=True)
        else:
            draw_moving_dots_path(d, [(820, 520), (820, 460)], t, 2, BLUE, arrow=True)
            draw_moving_dots_path(d, [(935, 401), (1010, 401)], t, 2, BLUE, arrow=True)

        d.text((120, 668), "АВР има блокировка: Соларът и Мрежата НИКОГА не се съединяват насрещно!", fill=NAVY, font=fnt(24, True))
        frames.append(img)
    save_gif("anim_solar_battery_avr.gif", frames, 95)


# 22. Backup Generator + AVR (ATS) + Utility Grid
def make_generator_avr_grid():
    frames = []
    N = 32
    for i in range(N):
        grid_ok = i < N // 2
        t = (i % (N // 2)) / (N // 2)
        img, d = new_frame("Резервен генератор с АВР табло (ATS) и Мрежа", "Автоматично превключване при спиране на тока — блокировка K1 / K2 пази мрежата и техниката")

        if grid_ok:
            d.rounded_rectangle([200, 138, 1080, 190], radius=12, fill=(220, 252, 231), outline=GREEN, width=3)
            d.text((260, 150), "НОРМАЛЕН РЕЖИМ: Мрежа 230V ОК → K1 ЗАТВОРЕН, K2 ОТВОРЕН", fill=GREEN, font=fnt(24, True))
        else:
            d.rounded_rectangle([200, 138, 1080, 190], radius=12, fill=(254, 226, 226), outline=RED, width=3)
            d.text((230, 150), "АВАРИЯ В МРЕЖАТА (0V): K1 ОТВАРЯ → ГЕНЕРАТОР СТАРТ → K2 ЗАТВАРЯ!", fill=RED, font=fnt(23, True))

        # Top-Left: Grid (Мрежа ЕРП)
        g_bg = (220, 252, 231) if grid_ok else (254, 226, 226)
        g_bd = GREEN if grid_ok else RED
        d.rounded_rectangle([75, 235, 340, 365], radius=14, fill=g_bg, outline=g_bd, width=4)
        d.text((105, 255), "МРЕЖА (ЕРП)", fill=NAVY, font=fnt(26, True))
        d.text((105, 295), "230V / 50Hz OK" if grid_ok else "АВАРИЯ: 0 V!", fill=g_bd, font=fnt(24, True))

        # Bottom-Left: Backup Generator
        gen_bg = (241, 245, 249) if grid_ok else (255, 237, 213)
        gen_bd = SLATE if grid_ok else ORANGE
        d.rounded_rectangle([75, 455, 340, 600], radius=14, fill=gen_bg, outline=gen_bd, width=4)
        d.text((100, 472), "ГЕНЕРАТОР ~", fill=NAVY, font=fnt(26, True))
        d.text((100, 512), "В готовност (0 rpm)" if grid_ok else "РАБОТИ (3000 rpm)", fill=gen_bd, font=fnt(22, True))
        d.text((100, 546), "Дизел / Бензин", fill=SLATE, font=fnt(20, False))
        # Spinning rotor indicator when generator is running
        rcx, rcy = 305, 560
        d.ellipse([rcx - 20, rcy - 20, rcx + 20, rcy + 20], outline=gen_bd, width=3)
        if not grid_ok:
            ra = 2 * math.pi * t * 2
            d.line([(rcx - 16 * math.cos(ra), rcy - 16 * math.sin(ra)),
                    (rcx + 16 * math.cos(ra), rcy + 16 * math.sin(ra))], fill=ORANGE, width=5)

        # Center: AVR Panel with Contactors K1 & K2 and Mechanical Interlock
        d.rounded_rectangle([470, 225, 860, 610], radius=18, fill=(248, 250, 252), outline=NAVY, width=5)
        d.text((535, 242), "АВР ТАБЛО (ATS)", fill=NAVY, font=fnt(27, True))

        # Contactor K1 (Grid)
        k1_col = GREEN if grid_ok else SLATE
        d.rounded_rectangle([498, 295, 830, 375], radius=10, fill=CARD, outline=k1_col, width=4)
        d.text((518, 305), "Контактор K1 (Мрежа)", fill=NAVY, font=fnt(22, True))
        d.text((518, 338), "ЗАТВОРЕН (ON)" if grid_ok else "ОТВОРЕН (OFF)", fill=k1_col, font=fnt(22, True))

        # Mechanical + Electrical Interlock badge in center
        d.rounded_rectangle([525, 395, 800, 445], radius=10, fill=(254, 243, 199), outline=AMBER, width=3)
        d.text((548, 408), "БЛОКИРОВКА K1 ≠ K2", fill=AMBER, font=fnt(20, True))

        # Contactor K2 (Generator)
        k2_col = ORANGE if not grid_ok else SLATE
        d.rounded_rectangle([498, 465, 830, 545], radius=10, fill=CARD, outline=k2_col, width=4)
        d.text((518, 475), "Контактор K2 (Генератор)", fill=NAVY, font=fnt(21, True))
        d.text((518, 508), "ОТВОРЕН (OFF)" if grid_ok else "ЗАТВОРЕН (ON)", fill=k2_col, font=fnt(22, True))
        d.text((510, 566), "Защита от обратно напрежение!", fill=RED, font=fnt(20, True))

        # Right: Protected Home / Critical Loads
        d.rounded_rectangle([965, 325, 1232, 510], radius=16, fill=(239, 246, 255), outline=NAVY, width=4)
        d.text((995, 345), "ЗАХРАНЕН ДОМ", fill=NAVY, font=fnt(23, True))
        d.text((992, 386), "• Отопление / Помпи", fill=DARK, font=fnt(19, False))
        d.text((992, 414), "• Хладилник / Сървър", fill=DARK, font=fnt(19, False))
        d.text((992, 442), "• Осветление", fill=DARK, font=fnt(19, False))
        d.text((992, 474), "230 V — БЕЗ СПИРАНЕ", fill=GREEN if grid_ok else ORANGE, font=fnt(18, True))

        # Wiring
        d.line([(340, 325), (498, 325)], fill=DARK, width=6)
        d.line([(340, 505), (498, 505)], fill=DARK, width=6)
        d.line([(830, 335), (915, 335), (915, 415), (965, 415)], fill=DARK, width=6)
        d.line([(830, 505), (915, 505), (915, 415)], fill=DARK, width=6)

        if grid_ok:
            draw_moving_dots_path(d, [(345, 325), (492, 325)], t, 2, GREEN, arrow=True)
            draw_moving_dots_path(d, [(835, 335), (915, 335), (915, 415), (960, 415)], t, 3, GREEN, arrow=True)
        else:
            draw_moving_dots_path(d, [(345, 505), (492, 505)], t, 2, ORANGE, arrow=True)
            draw_moving_dots_path(d, [(835, 505), (915, 505), (915, 415), (960, 415)], t, 3, ORANGE, arrow=True)

        d.text((115, 668), "НИКОГА не включвай генератор в контакт! Без АВР връща 20 000 V назад в трафопоста!", fill=RED, font=fnt(23, True))
        frames.append(img)
    save_gif("anim_generator_avr_grid.gif", frames, 95)


# 23. Copper Cables: Solid vs Stranded ("Knitted"/Flexible) & mm2 Cross-Sections
def make_copper_cables():
    frames = []
    N = 28
    for i in range(N):
        t = i / N
        flex = math.sin(2 * math.pi * t)
        img, d = new_frame("Медни кабели: Твърдо жило vs Многожилен („плетен“) и mm²", "Как да избереш правилното сечение S = π·d²/4 и правилния вид жило за всяка задача")
        d.line([(640, 140), (640, 505)], fill=GRID, width=4)

        # LEFT: SOLID CORE (Твърдо жило - Клас 1)
        d.text((95, 145), "Твърдо жило (Клас 1 · ПВ-А1 / СВТ)", fill=NAVY, font=fnt(25, True))
        # Cross-section circle
        scx, scy = 195, 290
        d.ellipse([scx - 62, scy - 62, scx + 62, scy + 62], fill=(120, 53, 15), outline=DARK, width=4)
        d.ellipse([scx - 42, scy - 42, scx + 42, scy + 42], fill=COPPER, outline=(254, 215, 170), width=3)
        d.text((135, 366), "1 плътно жило", fill=COPPER, font=fnt(21, True))

        # Straight rigid wire with animated current arrows
        d.rectangle([285, 272, 575, 308], fill=(120, 53, 15), outline=DARK, width=3)
        d.rectangle([575, 282, 610, 298], fill=COPPER, outline=DARK, width=2)
        draw_moving_dots_path(d, [(295, 290), (570, 290)], t, 3, YELLOW, arrow=True)
        d.text((305, 232), "Държи форма (не се огъва)", fill=SLATE, font=fnt(20, True))
        d.text((305, 326), "+ Стени, мазилка, контакти", fill=GREEN, font=fnt(21, True))
        d.text((305, 356), "+ Директно в WAGO / винт", fill=GREEN, font=fnt(21, True))
        d.text((305, 386), "× Чупи се при често огъване!", fill=RED, font=fnt(21, True))

        # RIGHT: STRANDED / FLEXIBLE (Многожилен / "плетен" - Клас 5)
        d.text((680, 145), "Многожилен / гъвкав (Клас 5 · ШВПС)", fill=NAVY, font=fnt(25, True))
        # Cross-section with many fine copper strands
        fcx, fcy = 760, 290
        d.ellipse([fcx - 62, fcy - 62, fcx + 62, fcy + 62], fill=BLUE, outline=DARK, width=4)
        d.ellipse([fcx - 45, fcy - 45, fcx + 45, fcy + 45], fill=(241, 245, 249), outline=DARK, width=2)
        # 19 copper strands packed inside
        d.ellipse([fcx - 7, fcy - 7, fcx + 7, fcy + 7], fill=COPPER, outline=DARK, width=1)
        for ring_r, cnt in [(16, 6), (31, 12)]:
            for k in range(cnt):
                a = 2 * math.pi * k / cnt
                sx, sy = fcx + ring_r * math.cos(a), fcy + ring_r * math.sin(a)
                d.ellipse([sx - 6, sy - 6, sx + 6, sy + 6], fill=COPPER, outline=DARK, width=1)
        d.text((712, 362), "Десетки", fill=COPPER, font=fnt(20, True))
        d.text((692, 386), "тънки нишки", fill=COPPER, font=fnt(20, True))

        # Flexing curved cable with crimped ferrule (гилза) at the end
        pts = []
        for s in range(25):
            u = s / 24.0
            px = 865 + u * 260
            py = 290 + 24 * flex * math.sin(math.pi * u)
            pts.append((px, py))
        d.line(pts, fill=BLUE, width=22)
        draw_moving_dots_path(d, pts, t, 3, YELLOW, arrow=True)
        # Silver crimped ferrule (кабелен накрайник / гилза)
        ex, ey = pts[-1]
        d.rectangle([ex, ey - 11, ex + 16, ey + 11], fill=RED, outline=DARK, width=2)
        d.rectangle([ex + 16, ey - 8, ex + 56, ey + 8], fill=(203, 213, 225), outline=DARK, width=2)
        d.text((1020, 232), "Гилза (накрайник)!", fill=RED, font=fnt(20, True))

        d.text((875, 344), "+ Уреди, табла, АВР, батерии", fill=GREEN, font=fnt(21, True))
        d.text((875, 374), "+ Издържа вибрации и огъване", fill=GREEN, font=fnt(21, True))
        d.text((875, 404), "! Под винт САМО с гилза!", fill=RED, font=fnt(21, True))

        # BOTTOM PANEL: Copper Cross-Sections (mm2 -> d -> Breaker -> Use)
        d.rounded_rectangle([65, 455, 1215, 695], radius=16, fill=(248, 250, 252), outline=NAVY, width=3)
        d.text((90, 468), "Стандартни медни сечения (S = π·d² / 4) и автоматични предпазители:", fill=NAVY, font=fnt(24, True))
        sizes = [
            ("1,5 mm²", "d=1,4mm", "10 A", "Осветление", 14, GREEN),
            ("2,5 mm²", "d=1,8mm", "16 A", "Контакти/Бойлер", 19, BLUE),
            ("4 mm²", "d=2,3mm", "25 A", "Фурна/Печка", 24, ORANGE),
            ("6 mm²", "d=2,8mm", "32 A", "Главен/Печка 7kW", 29, RED),
            ("10 mm²", "d=3,6mm", "50 A", "Къща/EV/Солар", 35, PURPLE),
            ("16 mm²", "d=4,5mm", "63 A", "Вход/Батерия 48V", 41, NAVY),
        ]
        for idx, (s_lbl, d_lbl, amp_lbl, use_lbl, rad, col) in enumerate(sizes):
            bx = 160 + idx * 190
            by = 562
            d.ellipse([bx - rad, by - rad, bx + rad, by + rad], fill=COPPER, outline=col, width=4)
            d.text((bx - 42, 608), s_lbl, fill=NAVY, font=fnt(21, True))
            d.text((bx - 44, 634), f"{d_lbl} · {amp_lbl}", fill=col, font=fnt(17, True))
            d.text((bx - 62, 658), use_lbl, fill=SLATE, font=fnt(16, False))

        frames.append(img)
    save_gif("anim_copper_cables.gif", frames, 75)


if __name__ == "__main__":
    make_ohms_power()
    make_coulomb_field()
    make_capacitor_charge()
    make_series_parallel()
    make_kirchhoff()
    make_joule_power()
    make_electrolysis()
    make_pn_junction()
    make_right_hand_magnetic()
    make_ampere_force()
    make_lorentz_force()
    make_faraday_lenz()
    make_ac_generator()
    make_transformer()
    make_ac_rlc_phasors()
    make_resonance()
    make_three_phase()
    make_star_delta()
    make_harmonics_rectifier()
    make_home_appliances()
    make_solar_battery_avr()
    make_generator_avr_grid()
    make_copper_cables()
    print("ALL 23 ANIMATED COLORED GIFS GENERATED SUCCESSFULLY!")

