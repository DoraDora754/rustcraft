"""Generates placeholder textures, models, blockstates and lang files. Pure Python (no PIL)."""
import os, struct, zlib, random, json

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources", "assets", "rustcraft")
ITEM_TEX = os.path.join(ROOT, "textures", "items")
BLOCK_TEX = os.path.join(ROOT, "textures", "blocks")

def png(path, pix, w=16, h=16):
    raw = b"".join(b"\x00" + b"".join(struct.pack("4B", *pix[y * w + x]) for x in range(w)) for y in range(h))
    def chunk(t, d):
        c = struct.pack(">I", len(d)) + t + d
        return c + struct.pack(">I", zlib.crc32(t + d) & 0xffffffff)
    data = b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">IIBBBBB", w, h, 8, 6, 0, 0, 0)) \
        + chunk(b"IDAT", zlib.compress(raw)) + chunk(b"IEND", b"")
    os.makedirs(os.path.dirname(path), exist_ok=True)
    open(path, "wb").write(data)

class C:
    def __init__(self): self.p = [(0, 0, 0, 0)] * 256
    def set(self, x, y, c):
        if 0 <= x < 16 and 0 <= y < 16: self.p[y * 16 + x] = c + (255,) if len(c) == 3 else c
    def rect(self, x0, y0, x1, y1, c):
        for y in range(y0, y1 + 1):
            for x in range(x0, x1 + 1): self.set(x, y, c)
    def line(self, x0, y0, x1, y1, c, t=1):
        dx, dy = abs(x1 - x0), -abs(y1 - y0); sx = 1 if x0 < x1 else -1; sy = 1 if y0 < y1 else -1
        err = dx + dy
        while True:
            self.set(x0, y0, c)
            if t > 1: self.set(x0 + 1, y0, c); self.set(x0, y0 + 1, c)
            if x0 == x1 and y0 == y1: break
            e2 = 2 * err
            if e2 >= dy: err += dy; x0 += sx
            if e2 <= dx: err += dx; y0 += sy
    def disc(self, cx, cy, r, c):
        for y in range(16):
            for x in range(16):
                if (x - cx) ** 2 + (y - cy) ** 2 <= r * r: self.set(x, y, c)
    def pts(self, lst, c):
        for x, y in lst: self.set(x, y, c)

GRAY=(130,130,135); DGRAY=(80,80,86); LGRAY=(175,175,180); BROWN=(120,82,45); DBROWN=(80,52,28)
YEL=(220,200,60); DYEL=(170,150,30); BRASS=(200,160,60); BLACK=(35,35,38); ORANGE=(205,100,40)
BLUE=(47,139,196); BEIGE=(215,200,160); STEEL=(150,160,175)

def stone_pile(c, base):
    random.seed(1)
    for cx, cy, r in [(5,10,3),(10,11,3),(8,6,3)]:
        c.disc(cx, cy, r, base)
    c.pts([(4,9),(9,10),(7,5)], LGRAY); c.pts([(6,12),(11,13),(9,8)], DGRAY)

def tool(c, head_col, kind):
    c.line(2, 14, 10, 6, BROWN, 1); c.line(3, 14, 11, 6, DBROWN)
    if kind == "pick":
        c.line(5, 2, 14, 11, head_col, 2); c.line(5, 2, 4, 3, head_col)
    else:
        for y, (a, b) in zip(range(3, 8), [(9,12),(8,13),(8,13),(9,12),(10,11)]):
            c.rect(a, y, b, y, head_col)

def gun(c, kind):
    if kind == "ak":
        c.line(14, 2, 8, 8, BLACK); c.line(13, 3, 9, 7, DGRAY)
        c.line(11, 5, 8, 8, BROWN, 2)
        c.line(8, 8, 6, 10, DGRAY, 2)
        c.line(7, 9, 5, 13, BLACK, 2)
        c.line(5, 10, 2, 13, BROWN, 2)
    elif kind == "smg":
        c.line(13, 3, 8, 8, BLACK); c.line(12, 4, 9, 7, DGRAY)
        c.line(9, 7, 6, 10, BROWN, 2)
        c.disc(9, 10, 2, DGRAY); c.set(9, 10, BLACK)
        c.line(6, 10, 3, 13, BROWN, 2)
        c.line(7, 9, 6, 12, BLACK)
    else:
        c.line(15, 1, 6, 10, BLACK); c.line(14, 2, 7, 9, DGRAY)
        c.line(10, 4, 12, 2, STEEL, 2)
        c.line(8, 8, 5, 11, BROWN, 2)
        c.line(5, 11, 1, 14, BROWN, 2)
        c.line(7, 9, 7, 12, BLACK)

ITEMS = {}
def item(name, fn, handheld=False): ITEMS[name] = (fn, handheld)

item("stones", lambda c: stone_pile(c, GRAY))
def cloth(c):
    c.rect(3, 4, 12, 11, BEIGE); c.rect(3, 4, 12, 5, (235,222,185)); c.rect(3, 10, 12, 11, (180,165,125))
    c.line(3, 7, 12, 7, (190,175,135))
item("cloth", cloth)
def ore(c, spec):
    stone_pile(c, DGRAY)
    for x, y in [(5,9),(10,10),(8,6),(7,11),(11,8)]: c.set(x, y, spec)
item("metal_ore", lambda c: ore(c, ORANGE))
item("sulfur_ore", lambda c: ore(c, YEL))
def frags(c, col, dark):
    for cx, cy in [(5,10),(10,9),(8,5),(11,12)]:
        c.rect(cx-1, cy-1, cx+1, cy+1, col); c.set(cx-1, cy+1, dark); c.set(cx+1, cy+1, dark)
item("metal_fragments", lambda c: frags(c, STEEL, DGRAY))
item("sulfur", lambda c: frags(c, YEL, DYEL))
def powder(c):
    c.disc(8, 11, 4, (60,60,64)); c.disc(8, 8, 3, (75,75,80)); c.disc(8, 6, 2, (90,90,95))
item("gunpowder", powder)
def scrap(c):
    c.disc(8, 8, 5, ORANGE); c.disc(8, 8, 2, (0,0,0,0))
    for x, y in [(8,2),(8,14),(2,8),(14,8)]: c.rect(x-1, y-1, x+1, y+1, ORANGE)
item("scrap", scrap)
def bullets(c, tall):
    for i, x in enumerate([4, 7, 10]):
        top = 3 if tall else 6
        c.rect(x, top + 3, x + 1, 13, BRASS); c.rect(x, top, x + 1, top + 2, (180,100,60) if tall else (150,150,150))
item("rifle_ammo", lambda c: bullets(c, True))
item("pistol_ammo", lambda c: bullets(c, False))
def rock(c):
    c.disc(8, 9, 5, GRAY); c.pts([(6,7),(7,6),(10,8)], LGRAY); c.pts([(10,12),(7,13),(11,11)], DGRAY)
item("rock", rock, True)
item("stone_hatchet", lambda c: tool(c, GRAY, "axe"), True)
item("stone_pickaxe", lambda c: tool(c, GRAY, "pick"), True)
item("metal_hatchet", lambda c: tool(c, STEEL, "axe"), True)
item("metal_pickaxe", lambda c: tool(c, STEEL, "pick"), True)
def canteen(c):
    c.rect(6, 2, 9, 3, DGRAY); c.rect(5, 4, 10, 13, BLUE); c.rect(5, 4, 6, 13, (90,175,225)); c.rect(5, 12, 10, 13, (30,100,150))
item("canteen", canteen)
item("ak47", lambda c: gun(c, "ak"), True)
item("thompson", lambda c: gun(c, "smg"), True)
item("bolt_rifle", lambda c: gun(c, "bolt"), True)

NODES = {"stone_node": GRAY, "metal_node": ORANGE, "sulfur_node": YEL}

def node_tex(name, spec):
    random.seed(name)
    pix = []
    for y in range(16):
        for x in range(16):
            v = random.randint(-14, 14); b = 105 + v
            pix.append((b, b, b + 4, 255))
    if name != "stone_node":
        for _ in range(26):
            i = random.randrange(256); r, g, b = spec; k = random.randint(-20, 20)
            pix[i] = (max(0,min(255,r+k)), max(0,min(255,g+k)), max(0,min(255,b+k)), 255)
    return pix

def wj(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    json.dump(obj, open(path, "w"), indent=2)

for name, (fn, handheld) in ITEMS.items():
    c = C(); fn(c)
    png(os.path.join(ITEM_TEX, name + ".png"), c.p)
    wj(os.path.join(ROOT, "models", "item", name + ".json"),
       {"parent": "item/handheld" if handheld else "item/generated", "textures": {"layer0": "rustcraft:items/" + name}})

for name, spec in NODES.items():
    png(os.path.join(BLOCK_TEX, name + ".png"), node_tex(name, spec))
    wj(os.path.join(ROOT, "blockstates", name + ".json"), {"variants": {"normal": {"model": "rustcraft:" + name}}})
    wj(os.path.join(ROOT, "models", "block", name + ".json"), {"parent": "block/cube_all", "textures": {"all": "rustcraft:blocks/" + name}})
    wj(os.path.join(ROOT, "models", "item", name + ".json"), {"parent": "rustcraft:block/" + name})

EN = """itemGroup.rustcraft=RustCraft
item.rustcraft.stones.name=Stones
item.rustcraft.cloth.name=Cloth
item.rustcraft.metal_ore.name=Metal Ore
item.rustcraft.sulfur_ore.name=Sulfur Ore
item.rustcraft.metal_fragments.name=Metal Fragments
item.rustcraft.sulfur.name=Sulfur
item.rustcraft.gunpowder.name=Gun Powder
item.rustcraft.scrap.name=Scrap
item.rustcraft.rifle_ammo.name=5.56 Rifle Ammo
item.rustcraft.pistol_ammo.name=Pistol Bullet
item.rustcraft.rock.name=Rock
item.rustcraft.stone_hatchet.name=Stone Hatchet
item.rustcraft.stone_pickaxe.name=Stone Pickaxe
item.rustcraft.metal_hatchet.name=Hatchet
item.rustcraft.metal_pickaxe.name=Pickaxe
item.rustcraft.canteen.name=Canteen
item.rustcraft.ak47.name=Assault Rifle
item.rustcraft.thompson.name=Thompson
item.rustcraft.bolt_rifle.name=Bolt Action Rifle
tile.rustcraft.stone_node.name=Stone Node
tile.rustcraft.metal_node.name=Metal Node
tile.rustcraft.sulfur_node.name=Sulfur Node
key.rustcraft.reload=Reload
key.categories.rustcraft=RustCraft
rustcraft.hud.health=HEALTH
rustcraft.hud.food=FOOD
rustcraft.hud.water=WATER
rustcraft.hud.reloading=RELOADING
rustcraft.gui.equipment=EQUIPMENT
rustcraft.gui.inventory=INVENTORY
rustcraft.gui.belt=BELT
rustcraft.gui.crafting=CRAFTING
rustcraft.tooltip.ammo=Ammo: %s / %s
rustcraft.tooltip.damage=Damage: %s
rustcraft.tooltip.water=Water: %s / %s
"""
RU = """itemGroup.rustcraft=RustCraft
item.rustcraft.stones.name=Камни
item.rustcraft.cloth.name=Ткань
item.rustcraft.metal_ore.name=Металлическая руда
item.rustcraft.sulfur_ore.name=Серная руда
item.rustcraft.metal_fragments.name=Металлические фрагменты
item.rustcraft.sulfur.name=Сера
item.rustcraft.gunpowder.name=Порох
item.rustcraft.scrap.name=Металлолом
item.rustcraft.rifle_ammo.name=Патроны 5.56
item.rustcraft.pistol_ammo.name=Пистолетные патроны
item.rustcraft.rock.name=Камень
item.rustcraft.stone_hatchet.name=Каменный топор
item.rustcraft.stone_pickaxe.name=Каменная кирка
item.rustcraft.metal_hatchet.name=Топор
item.rustcraft.metal_pickaxe.name=Кирка
item.rustcraft.canteen.name=Фляга
item.rustcraft.ak47.name=Штурмовая винтовка (Калаш)
item.rustcraft.thompson.name=Томпсон
item.rustcraft.bolt_rifle.name=Болтовая винтовка
tile.rustcraft.stone_node.name=Каменная залежь
tile.rustcraft.metal_node.name=Металлическая залежь
tile.rustcraft.sulfur_node.name=Серная залежь
key.rustcraft.reload=Перезарядка
key.categories.rustcraft=RustCraft
rustcraft.hud.health=ЗДОРОВЬЕ
rustcraft.hud.food=ЕДА
rustcraft.hud.water=ВОДА
rustcraft.hud.reloading=ПЕРЕЗАРЯДКА
rustcraft.gui.equipment=ЭКИПИРОВКА
rustcraft.gui.inventory=ИНВЕНТАРЬ
rustcraft.gui.belt=ПОЯС
rustcraft.gui.crafting=КРАФТ
rustcraft.tooltip.ammo=Патроны: %s / %s
rustcraft.tooltip.damage=Урон: %s
rustcraft.tooltip.water=Вода: %s / %s
"""
os.makedirs(os.path.join(ROOT, "lang"), exist_ok=True)
open(os.path.join(ROOT, "lang", "en_us.lang"), "w", encoding="utf-8").write(EN)
open(os.path.join(ROOT, "lang", "ru_ru.lang"), "w", encoding="utf-8").write(RU)

# preview sheet (not part of the mod)
sheet = [(40, 40, 40, 255)] * (16 * 8 * 16 * 3)
names = list(ITEMS)
for i, n in enumerate(names):
    c = C(); ITEMS[n][0](c)
    ox, oy = (i % 8) * 16, (i // 8) * 16
    for y in range(16):
        for x in range(16):
            if c.p[y*16+x][3]: sheet[(oy+y) * 128 + ox + x] = c.p[y*16+x]
png("/home/claude/preview.png", sheet[:128*48], 128, 48)
print("generated", len(ITEMS), "items,", len(NODES), "nodes")
