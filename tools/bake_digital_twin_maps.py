#!/usr/bin/env python3
"""
VATAN Digital Twin Map Baker (v4.5)
----------------------------------
Downloads public-domain real-world Earth data:
  1. AWS Mapzen / NASA SRTM + GEBCO Terrarium elevation tiles (real meters!)
  2. Natural Earth 1:50m GeoJSON vectors (land, lakes, rivers, modern country borders)

And bakes offline runtime assets into src/main/resources/geo/:
  - ottoman_dem.bin.gz      (180x140 real DEM, lon 11..51E, lat 13..47N)
  - hakkari_dem.bin.gz      (160x110 high-res SRTM DEM, lon 42.0..44.9E, lat 36.75..38.05N)
  - ottoman_ch1_1553.png    (16th c. Ottoman Golden Age parchment relief + 1553 borders)
  - ottoman_ch2_1878.png    (19th c. Yıldız Palace dark cartography + Baghdad & Hejaz railways)
  - ottoman_ch3_1914.png    (1914 Harbiye Nezareti staff operations map + WWI fronts)
  - ottoman_ch4_1920.png    (1920 Eastern Front Misak-ı Millî & supply lines)
  - hakkari_ch5_1993.png    (1993 tactical topographic mountain map, TR-IQ-IR border & NE 1:10m rivers)

No runtime internet access is required by the game.
"""

import gzip
import io
import json
import math
import os
import pathlib
import struct
import urllib.request
from concurrent.futures import ThreadPoolExecutor

import numpy as np
from PIL import Image, ImageDraw, ImageFont

REPO_ROOT = pathlib.Path(__file__).resolve().parent.parent
OUT_DIR = REPO_ROOT / "src" / "main" / "resources" / "geo"
CACHE_DIR = pathlib.Path(__file__).resolve().parent / ".geo_cache"

NE_BASE = "https://raw.githubusercontent.com/nvkelso/natural-earth-vector/master/geojson"
TERRARIUM_URL = "https://s3.amazonaws.com/elevation-tiles-prod/terrarium/{z}/{x}/{y}.png"

# Geographic bounds (WGS84) — MUST match DigitalTwinTerrainLoader / WarMapLayout exactly
OTTOMAN_BOUNDS = (11.0, 51.0, 13.0, 47.0)       # minLon, maxLon, minLat, maxLat
HAKKARI_BOUNDS = (42.0, 44.9, 36.75, 38.05)     # minLon, maxLon, minLat, maxLat


def download_cached(url: str, rel_name: str) -> pathlib.Path:
    CACHE_DIR.mkdir(parents=True, exist_ok=True)
    dest = CACHE_DIR / rel_name
    if dest.exists() and dest.stat().st_size > 100:
        return dest
    dest.parent.mkdir(parents=True, exist_ok=True)
    req = urllib.request.Request(url, headers={"User-Agent": "VatanDigitalTwinBaker/4.5"})
    with urllib.request.urlopen(req, timeout=30) as resp:
        data = resp.read()
    dest.write_bytes(data)
    return dest


def lonlat_to_tile_px(lon: float, lat: float, z: int):
    n = 1 << z
    x = (lon + 180.0) / 360.0 * n * 256.0
    lat_rad = math.radians(max(-85.0, min(85.0, lat)))
    y = (1.0 - math.log(math.tan(lat_rad) + 1.0 / math.cos(lat_rad)) / math.pi) / 2.0 * n * 256.0
    return x, y


def fetch_terrarium_mosaic(bounds, z: int):
    min_lon, max_lon, min_lat, max_lat = bounds
    x0, y0 = lonlat_to_tile_px(min_lon, max_lat, z)
    x1, y1 = lonlat_to_tile_px(max_lon, min_lat, z)

    tx0, tx1 = int(x0 // 256), int(x1 // 256)
    ty0, ty1 = int(y0 // 256), int(y1 // 256)
    tiles = [(tx, ty) for ty in range(ty0, ty1 + 1) for tx in range(tx0, tx1 + 1)]
    print(f"Fetching {len(tiles)} Terrarium tiles at zoom {z}...")

    def _get(pair):
        tx, ty = pair
        p = download_cached(TERRARIUM_URL.format(z=z, x=tx, y=ty), f"terrarium/{z}/{tx}_{ty}.png")
        img = np.asarray(Image.open(p).convert("RGB"), dtype=np.float32)
        elev = (img[:, :, 0] * 256.0 + img[:, :, 1] + img[:, :, 2] / 256.0) - 32768.0
        return tx, ty, elev

    mosaic = np.zeros(((ty1 - ty0 + 1) * 256, (tx1 - tx0 + 1) * 256), dtype=np.float32)
    with ThreadPoolExecutor(max_workers=8) as ex:
        for tx, ty, elev in ex.map(_get, tiles):
            ry = (ty - ty0) * 256
            rx = (tx - tx0) * 256
            mosaic[ry:ry + 256, rx:rx + 256] = elev

    return mosaic, tx0, ty0


def sample_equirect_dem(bounds, z: int, cols: int, rows: int) -> np.ndarray:
    """Samples Mercator Terrarium mosaic onto an exact WGS84 equirectangular grid (row 0 = maxLat / North)."""
    min_lon, max_lon, min_lat, max_lat = bounds
    mosaic, tx0, ty0 = fetch_terrarium_mosaic(bounds, z)
    mh, mw = mosaic.shape

    lons = np.linspace(min_lon, max_lon, cols)
    lats = np.linspace(max_lat, min_lat, rows)

    n = 1 << z
    px_x = (lons + 180.0) / 360.0 * n * 256.0 - tx0 * 256.0
    lat_rad = np.radians(np.clip(lats, -85.0, 85.0))
    px_y = (1.0 - np.log(np.tan(lat_rad) + 1.0 / np.cos(lat_rad)) / np.pi) / 2.0 * n * 256.0 - ty0 * 256.0

    # Bilinear interpolation
    ix = np.clip(np.floor(px_x).astype(np.int32), 0, mw - 2)
    iy = np.clip(np.floor(px_y).astype(np.int32), 0, mh - 2)
    fx = (px_x - ix).astype(np.float32)[None, :]
    fy = (px_y - iy).astype(np.float32)[:, None]

    e00 = mosaic[iy[:, None], ix[None, :]]
    e10 = mosaic[iy[:, None], ix[None, :] + 1]
    e01 = mosaic[iy[:, None] + 1, ix[None, :]]
    e11 = mosaic[iy[:, None] + 1, ix[None, :] + 1]

    e0 = e00 + (e10 - e00) * fx
    e1 = e01 + (e11 - e01) * fx
    elev = e0 + (e1 - e0) * fy
    return np.clip(elev, -5000.0, 6000.0)


def write_dem_bin_gz(path: pathlib.Path, bounds, elev: np.ndarray):
    rows, cols = elev.shape
    min_lon, max_lon, min_lat, max_lat = bounds
    max_elev = float(np.max(elev))
    # Big-Endian header matching Java DataInputStream
    header = struct.pack(">iiiiddddf", 0x5641544E, 1, cols, rows, min_lon, max_lon, min_lat, max_lat, max_elev)
    vals = np.rint(elev).astype(">i2").tobytes()
    with gzip.open(path, "wb", compresslevel=9) as f:
        f.write(header)
        f.write(vals)
    print(f"Wrote {path.name}: {cols}x{rows}, elev [{elev.min():.0f}m..{elev.max():.0f}m], {path.stat().st_size:,} bytes")


def compute_hillshade(elev: np.ndarray, azimuth_deg=315.0, altitude_deg=38.0, z_factor=0.0022) -> np.ndarray:
    land = np.maximum(elev, 0.0) * z_factor
    gy, gx = np.gradient(land)
    slope = np.pi / 2.0 - np.arctan(np.sqrt(gx * gx + gy * gy))
    aspect = np.arctan2(-gx, gy)
    az = math.radians(azimuth_deg)
    alt = math.radians(altitude_deg)
    shade = np.sin(alt) * np.sin(slope) + np.cos(alt) * np.cos(slope) * np.cos(az - aspect)
    return np.clip(shade * 1.18 + 0.14, 0.30, 1.28)


def project_pt(lon, lat, bounds, w, h):
    min_lon, max_lon, min_lat, max_lat = bounds
    x = (lon - min_lon) / (max_lon - min_lon) * (w - 1)
    y = (max_lat - lat) / (max_lat - min_lat) * (h - 1)
    return x, y


def in_bounds(geom_coords, bounds, pad=2.0):
    min_lon, max_lon, min_lat, max_lat = bounds
    # Quick bounding check using flattened samples
    def _scan(obj):
        if isinstance(obj[0], (int, float)):
            return (min_lon - pad <= obj[0] <= max_lon + pad) and (min_lat - pad <= obj[1] <= max_lat + pad)
        return any(_scan(sub) for sub in obj)
    return _scan(geom_coords)


def draw_geojson_lines(draw: ImageDraw.ImageDraw, gj: dict, bounds, w: int, h: int, color, width=1, dash=False):
    def _draw_line(coords):
        pts = [project_pt(p[0], p[1], bounds, w, h) for p in coords]
        if len(pts) < 2:
            return
        if not dash:
            draw.line(pts, fill=color, width=width, joint="curve")
        else:
            for i in range(0, len(pts) - 1, 2):
                draw.line([pts[i], pts[i + 1]], fill=color, width=width)

    for feat in gj.get("features", []):
        geom = feat.get("geometry")
        if not geom:
            continue
        gtype = geom.get("type")
        coords = geom.get("coordinates")
        if not coords:
            continue
        if gtype == "LineString":
            _draw_line(coords)
        elif gtype == "MultiLineString":
            for ls in coords:
                _draw_line(ls)
        elif gtype == "Polygon":
            for ring in coords:
                _draw_line(ring)
        elif gtype == "MultiPolygon":
            for poly in coords:
                for ring in poly:
                    _draw_line(ring)


def lerp_palette(t: np.ndarray, stops):
    """stops: sorted list of (pos, (r, g, b))"""
    out = np.zeros((*t.shape, 3), dtype=np.float32)
    t_clip = np.clip(t, stops[0][0], stops[-1][0])
    for i in range(len(stops) - 1):
        p0, c0 = stops[i]
        p1, c1 = stops[i + 1]
        mask = (t_clip >= p0) & (t_clip <= p1)
        if not np.any(mask):
            continue
        u = (t_clip[mask] - p0) / max(1e-6, p1 - p0)
        for ch in range(3):
            out[mask, ch] = c0[ch] + (c1[ch] - c0[ch]) * u
    return out


def build_water_mask(land_gj: dict, lakes_gj: dict, bounds, w: int, h: int) -> np.ndarray:
    """True = land, False = sea/lake — rasterized from real Natural Earth 1:50m polygons!"""
    mask_img = Image.new("L", (w, h), 0)
    md = ImageDraw.Draw(mask_img)

    def _fill_poly(rings, val):
        if not rings:
            return
        outer = [project_pt(p[0], p[1], bounds, w, h) for p in rings[0]]
        if len(outer) >= 3:
            md.polygon(outer, fill=val)
        for hole in rings[1:]:
            hpts = [project_pt(p[0], p[1], bounds, w, h) for p in hole]
            if len(hpts) >= 3:
                md.polygon(hpts, fill=0 if val == 255 else 255)

    for feat in land_gj.get("features", []):
        g = feat.get("geometry")
        if not g:
            continue
        if g["type"] == "Polygon":
            _fill_poly(g["coordinates"], 255)
        elif g["type"] == "MultiPolygon":
            for poly in g["coordinates"]:
                _fill_poly(poly, 255)

    # Carve major real lakes (Van Gölü, Tuz Gölü, Beyşehir, Eğirdir, Caspian Sea, Dead Sea)
    for feat in lakes_gj.get("features", []):
        g = feat.get("geometry")
        if not g:
            continue
        if g["type"] == "Polygon":
            _fill_poly(g["coordinates"], 0)
        elif g["type"] == "MultiPolygon":
            for poly in g["coordinates"]:
                _fill_poly(poly, 0)

    return np.asarray(mask_img) > 127


def render_map_texture(
    out_path: pathlib.Path,
    elev: np.ndarray,
    is_land: np.ndarray,
    bounds,
    land_gj: dict,
    lakes_gj: dict,
    rivers_gj: dict,
    countries_gj: dict,
    theme_cfg: dict,
    historical_overlays: list,
):
    h, w = elev.shape
    shade = compute_hillshade(elev, z_factor=theme_cfg["z_factor"])

    # Normalize sea & land independently
    sea_t = np.clip((elev + 2600.0) / 2600.0, 0.0, 1.0)
    land_max = theme_cfg["land_max_m"]
    land_t = np.clip(elev / land_max, 0.0, 1.0)

    sea_rgb = lerp_palette(sea_t, theme_cfg["sea_stops"])
    land_rgb = lerp_palette(land_t, theme_cfg["land_stops"])

    rgb = np.where(is_land[:, :, None], land_rgb * shade[:, :, None], sea_rgb)

    # Crisp topographic contour lines on land
    step = theme_cfg["contour_step_m"]
    mod = np.abs((elev / step) - np.round(elev / step))
    contour = is_land & (elev > 150) & (mod < 0.045)
    c_col = np.array(theme_cfg["contour_color"], dtype=np.float32)
    rgb[contour] = rgb[contour] * 0.72 + c_col * 0.28

    # Vignette for antique war-table polish
    yy, xx = np.mgrid[0:h, 0:w]
    nx = np.abs((xx / (w - 1)) * 2.0 - 1.0)
    ny = np.abs((yy / (h - 1)) * 2.0 - 1.0)
    edge = np.maximum(nx, ny)
    vig = np.where(edge > 0.84, 1.0 - ((edge - 0.84) / 0.16) * 0.34, 1.0).astype(np.float32)
    rgb = np.clip(rgb * vig[:, :, None], 0, 255).astype(np.uint8)

    img = Image.fromarray(rgb, mode="RGB").convert("RGBA")
    overlay = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    draw = ImageDraw.Draw(overlay)

    # Graticule (real WGS84 lat/lon lines)
    min_lon, max_lon, min_lat, max_lat = bounds
    gstep = theme_cfg["graticule_deg"]
    gcol = theme_cfg["graticule_color"]
    lon_start = math.ceil(min_lon / gstep) * gstep
    lat_start = math.ceil(min_lat / gstep) * gstep
    lon = lon_start
    while lon <= max_lon:
        x0, y0 = project_pt(lon, max_lat, bounds, w, h)
        x1, y1 = project_pt(lon, min_lat, bounds, w, h)
        draw.line([(x0, y0), (x1, y1)], fill=gcol, width=1)
        lon += gstep
    lat = lat_start
    while lat <= max_lat:
        x0, y0 = project_pt(min_lon, lat, bounds, w, h)
        x1, y1 = project_pt(max_lon, lat, bounds, w, h)
        draw.line([(x0, y0), (x1, y1)], fill=gcol, width=1)
        lat += gstep

    # Rivers (Natural Earth 1:50m)
    draw_geojson_lines(draw, rivers_gj, bounds, w, h, theme_cfg["river_color"], width=theme_cfg["river_width"])

    # Coastlines & lake shores
    draw_geojson_lines(draw, land_gj, bounds, w, h, theme_cfg["coast_color"], width=theme_cfg["coast_width"])
    draw_geojson_lines(draw, lakes_gj, bounds, w, h, theme_cfg["coast_color"], width=1)

    # Country borders (for Ch5 modern TR-IQ-IR border & subtle reference in others)
    if theme_cfg.get("draw_modern_borders"):
        draw_geojson_lines(draw, countries_gj, bounds, w, h, theme_cfg["border_color"], width=theme_cfg["border_width"])

    # Historical overlays (railways, front lines, historical empire borders)
    for ov in historical_overlays:
        pts = [project_pt(lo, la, bounds, w, h) for lo, la in ov["coords"]]
        if len(pts) >= 2:
            if ov.get("dash"):
                for i in range(len(pts) - 1):
                    p0, p1 = pts[i], pts[i + 1]
                    dist = math.hypot(p1[0] - p0[0], p1[1] - p0[1])
                    segs = max(1, int(dist / 10))
                    for s in range(0, segs, 2):
                        t0, t1 = s / segs, min(1.0, (s + 1) / segs)
                        sx0 = p0[0] + (p1[0] - p0[0]) * t0
                        sy0 = p0[1] + (p1[1] - p0[1]) * t0
                        sx1 = p0[0] + (p1[0] - p0[0]) * t1
                        sy1 = p0[1] + (p1[1] - p0[1]) * t1
                        draw.line([(sx0, sy0), (sx1, sy1)], fill=ov["color"], width=ov.get("width", 2))
            else:
                draw.line(pts, fill=ov["color"], width=ov.get("width", 3), joint="curve")

    composed = Image.alpha_composite(img, overlay).convert("RGB")
    composed.save(out_path, format="PNG", optimize=True)
    print(f"Wrote {out_path.name}: {w}x{h}, {out_path.stat().st_size:,} bytes")


# Real historical route / railway / front coordinates (WGS84 lon, lat)
BAGHDAD_RAILWAY = [
    (29.02, 40.99), (30.52, 39.77), (32.48, 37.87), (34.63, 37.54),
    (35.32, 37.00), (36.16, 37.00), (37.13, 36.20), (38.79, 36.86),
    (41.22, 37.07), (43.13, 36.34), (44.36, 33.31)
]
BAGHDAD_RAILWAY_BUILT_1914 = [
    (29.02, 40.99), (30.52, 39.77), (32.48, 37.87), (34.63, 37.54),
]
BAGHDAD_RAILWAY_PLANNED_1914 = [
    (34.63, 37.54), (35.32, 37.00), (36.16, 37.00), (37.13, 36.20),
    (38.79, 36.86), (41.22, 37.07), (43.13, 36.34), (44.36, 33.31)
]
HEJAZ_RAILWAY = [
    (36.29, 33.51), (35.93, 31.95), (35.73, 30.19), (36.03, 29.33),
    (36.57, 28.39), (37.92, 26.80), (39.61, 24.47)
]
OTTOMAN_1553_FRONTIER = [
    (16.0, 45.8), (19.0, 46.8), (22.5, 46.0), (26.0, 45.5), (29.5, 46.2),
    (33.5, 46.5), (37.0, 45.4), (40.5, 43.0), (43.8, 41.0), (45.2, 37.5),
    (46.8, 34.0), (48.0, 30.4), (45.0, 28.5), (41.5, 22.0), (43.2, 14.0)
]
# Split into Thrace and Eastern Anatolia/Mesopotamia so no line crosses the Black Sea!
OTTOMAN_1878_THRACE_FRONTIER = [
    (18.5, 42.4), (20.8, 42.8), (23.0, 42.2), (25.6, 41.9), (27.8, 42.1)
]
OTTOMAN_1878_EAST_FRONTIER = [
    (41.55, 41.45), (41.65, 40.70), (42.20, 40.35), (43.55, 40.10), (44.75, 39.70),
    (44.80, 37.30), (46.80, 34.00), (48.00, 30.40), (44.50, 29.00), (41.50, 22.00), (43.20, 14.50)
]
OTTOMAN_1914_THRACE_FRONTIER = [
    (26.1, 41.8), (27.9, 41.9)
]
OTTOMAN_1914_EAST_FRONTIER = [
    (41.55, 41.45), (41.65, 40.70), (42.20, 40.35), (43.55, 40.10), (44.75, 39.70),
    (44.80, 37.30), (46.80, 34.00), (48.00, 30.40), (43.50, 29.00), (41.50, 22.00), (43.20, 14.50)
]
EASTERN_FRONT_1920 = [
    (32.85, 39.93), (35.83, 40.65), (39.72, 41.00), (41.27, 39.90),
    (42.59, 40.33), (43.09, 40.60), (43.84, 40.79)
]


def draw_cartographic_labels(img: Image.Image, labels: list, bounds, w: int, h: int):
    font_candidates = [
        r"C:\Windows\Fonts\palai.ttf",
        r"C:\Windows\Fonts\georgiai.ttf",
        r"C:\Windows\Fonts\timesi.ttf",
        "/usr/share/fonts/truetype/dejavu/DejaVuSerif-Italic.ttf",
        "/usr/share/fonts/truetype/liberation/LiberationSerif-Italic.ttf",
        "/System/Library/Fonts/Supplemental/Georgia Italic.ttf",
    ]
    font_path = next((p for p in font_candidates if os.path.exists(p)), None)
    bold_candidates = [
        r"C:\Windows\Fonts\palab.ttf",
        r"C:\Windows\Fonts\georgiab.ttf",
        r"C:\Windows\Fonts\timesbd.ttf",
        "/usr/share/fonts/truetype/dejavu/DejaVuSerif-Bold.ttf",
        "/usr/share/fonts/truetype/liberation/LiberationSerif-Bold.ttf",
        "/System/Library/Fonts/Supplemental/Georgia Bold.ttf",
    ]
    bold_path = next((p for p in bold_candidates if os.path.exists(p)), font_path)
    draw = ImageDraw.Draw(img)

    for item in labels:
        lon, lat, text, size, color, tracked, bold = item
        fp = bold_path if bold else font_path
        try:
            font = ImageFont.truetype(fp, size) if fp else ImageFont.load_default()
        except Exception:
            font = ImageFont.load_default()
        display = " ".join(text) if tracked else text
        cx, cy = project_pt(lon, lat, bounds, w, h)
        bbox = draw.textbbox((0, 0), display, font=font)
        tw, th = bbox[2] - bbox[0], bbox[3] - bbox[1]
        x, y = cx - tw / 2.0, cy - th / 2.0
        # Soft dark cartographic halo for crisp readability over relief terrain
        halo = (10, 12, 16, 175)
        for ox, oy in ((-1, -1), (1, -1), (-1, 1), (1, 1), (0, 2)):
            draw.text((x + ox, y + oy), display, font=font, fill=halo)
        draw.text((x, y), display, font=font, fill=color)


def main():
    OUT_DIR.mkdir(parents=True, exist_ok=True)
    print("=== Loading Natural Earth 1:50m GeoJSON + 1:10m Rivers ===")
    land_gj = json.loads(download_cached(f"{NE_BASE}/ne_50m_land.geojson", "ne_50m_land.geojson").read_text(encoding="utf-8"))
    lakes_gj = json.loads(download_cached(f"{NE_BASE}/ne_50m_lakes.geojson", "ne_50m_lakes.geojson").read_text(encoding="utf-8"))
    rivers_gj = json.loads(download_cached(f"{NE_BASE}/ne_10m_rivers_lake_centerlines.geojson", "ne_10m_rivers.geojson").read_text(encoding="utf-8"))
    countries_gj = json.loads(download_cached(f"{NE_BASE}/ne_50m_admin_0_countries.geojson", "ne_50m_countries.geojson").read_text(encoding="utf-8"))

    print("\n=== Baking OTTOMAN_GRAND Real Satellite DEM (Zoom 5) ===")
    ottoman_dem = sample_equirect_dem(OTTOMAN_BOUNDS, z=5, cols=180, rows=140)
    write_dem_bin_gz(OUT_DIR / "ottoman_dem.bin.gz", OTTOMAN_BOUNDS, ottoman_dem)

    print("\n=== Baking OTTOMAN_GRAND Texture DEM (Zoom 6, 1280x960) ===")
    ott_tex_dem = sample_equirect_dem(OTTOMAN_BOUNDS, z=6, cols=1280, rows=960)
    ott_land = build_water_mask(land_gj, lakes_gj, OTTOMAN_BOUNDS, 1280, 960)
    # Ocean-only mask (keeps inland plateau lakes like Van 1,648m, Tuz 905m, Urmiye 1,275m at real elevation!)
    ott_continent = build_water_mask(land_gj, {"features": []}, OTTOMAN_BOUNDS, 1280, 960)

    # Zero out ONLY ocean/sea pixels inside DEM mesh where Natural Earth confirms sea (keep Caspian <= 0 naturally)
    ott_mask_small = np.asarray(Image.fromarray((ott_continent * 255).astype(np.uint8)).resize((180, 140), Image.Resampling.BILINEAR)) > 120
    ottoman_dem_clean = np.where(ott_mask_small, np.maximum(ottoman_dem, 10.0), np.minimum(ottoman_dem, 0.0))
    # Restore Caspian Sea depression (real elevation ~ -28m)
    ottoman_dem_clean = np.where(ottoman_dem < -10.0, np.minimum(ottoman_dem, 0.0), ottoman_dem_clean)
    write_dem_bin_gz(OUT_DIR / "ottoman_dem.bin.gz", OTTOMAN_BOUNDS, ottoman_dem_clean)

    # 1. Chapter 1: 1553 Golden Age Parchment
    render_map_texture(
        OUT_DIR / "ottoman_ch1_1553.png", ott_tex_dem, ott_land, OTTOMAN_BOUNDS,
        land_gj, lakes_gj, rivers_gj, countries_gj,
        {
            "z_factor": 0.0022,
            "land_max_m": 3200.0,
            "contour_step_m": 450.0,
            "contour_color": (85, 62, 34),
            "sea_stops": [(0.0, (22, 48, 72)), (0.7, (38, 76, 102)), (1.0, (70, 112, 130))],
            "land_stops": [(0.0, (186, 160, 108)), (0.28, (132, 136, 86)), (0.58, (148, 112, 70)), (0.85, (124, 88, 60)), (1.0, (236, 224, 200))],
            "graticule_deg": 5,
            "graticule_color": (212, 168, 67, 55),
            "river_color": (56, 104, 132, 210),
            "river_width": 2,
            "coast_color": (68, 48, 28, 220),
            "coast_width": 2,
            "draw_modern_borders": False,
        },
        [{"coords": OTTOMAN_1553_FRONTIER, "color": (218, 165, 32, 225), "width": 3, "dash": True}],
    )

    # 2. Chapter 2: 1878 Yıldız Palace Night Atlas + Baghdad & Hejaz Railways
    render_map_texture(
        OUT_DIR / "ottoman_ch2_1878.png", ott_tex_dem, ott_land, OTTOMAN_BOUNDS,
        land_gj, lakes_gj, rivers_gj, countries_gj,
        {
            "z_factor": 0.0024,
            "land_max_m": 3200.0,
            "contour_step_m": 450.0,
            "contour_color": (72, 66, 56),
            "sea_stops": [(0.0, (14, 28, 48)), (0.7, (24, 48, 74)), (1.0, (44, 76, 102))],
            "land_stops": [(0.0, (158, 146, 118)), (0.28, (108, 118, 92)), (0.58, (112, 96, 78)), (0.85, (92, 82, 74)), (1.0, (218, 214, 208))],
            "graticule_deg": 5,
            "graticule_color": (200, 160, 88, 50),
            "river_color": (62, 104, 136, 200),
            "river_width": 2,
            "coast_color": (198, 162, 96, 195),
            "coast_width": 2,
            "draw_modern_borders": False,
            "border_color": (200, 170, 105, 95),
            "border_width": 1,
        },
        [
            {"coords": OTTOMAN_1878_THRACE_FRONTIER, "color": (212, 175, 55, 220), "width": 3, "dash": True},
            {"coords": OTTOMAN_1878_EAST_FRONTIER, "color": (212, 175, 55, 220), "width": 3, "dash": True},
            {"coords": BAGHDAD_RAILWAY, "color": (255, 196, 86, 235), "width": 3, "dash": True},
            {"coords": HEJAZ_RAILWAY, "color": (126, 230, 166, 235), "width": 3, "dash": False},
        ],
    )

    # 3. Chapter 3: 1914 Harbiye Nezareti Operations Map
    render_map_texture(
        OUT_DIR / "ottoman_ch3_1914.png", ott_tex_dem, ott_land, OTTOMAN_BOUNDS,
        land_gj, lakes_gj, rivers_gj, countries_gj,
        {
            "z_factor": 0.0026,
            "land_max_m": 3200.0,
            "contour_step_m": 400.0,
            "contour_color": (62, 42, 34),
            "sea_stops": [(0.0, (14, 26, 38)), (0.7, (24, 44, 62)), (1.0, (44, 70, 88))],
            "land_stops": [(0.0, (168, 144, 110)), (0.28, (112, 106, 76)), (0.58, (124, 86, 62)), (0.85, (104, 68, 52)), (1.0, (226, 212, 198))],
            "graticule_deg": 5,
            "graticule_color": (217, 91, 67, 52),
            "river_color": (56, 98, 122, 200),
            "river_width": 2,
            "coast_color": (56, 36, 28, 220),
            "coast_width": 2,
            "draw_modern_borders": False,
            "border_color": (220, 160, 120, 95),
            "border_width": 1,
        },
        [
            {"coords": OTTOMAN_1914_THRACE_FRONTIER, "color": (228, 88, 62, 230), "width": 3, "dash": True},
            {"coords": OTTOMAN_1914_EAST_FRONTIER, "color": (228, 88, 62, 230), "width": 3, "dash": True},
            {"coords": BAGHDAD_RAILWAY_BUILT_1914, "color": (245, 210, 130, 215), "width": 2, "dash": False},
            {"coords": BAGHDAD_RAILWAY_PLANNED_1914, "color": (245, 210, 130, 165), "width": 2, "dash": True},
        ],
    )

    # 4. Chapter 4: 1920 Eastern Front / Misak-ı Millî
    render_map_texture(
        OUT_DIR / "ottoman_ch4_1920.png", ott_tex_dem, ott_land, OTTOMAN_BOUNDS,
        land_gj, lakes_gj, rivers_gj, countries_gj,
        {
            "z_factor": 0.0026,
            "land_max_m": 3200.0,
            "contour_step_m": 400.0,
            "contour_color": (58, 68, 76),
            "sea_stops": [(0.0, (16, 34, 54)), (0.7, (28, 56, 82)), (1.0, (54, 92, 118))],
            "land_stops": [(0.0, (176, 184, 186)), (0.28, (112, 132, 112)), (0.58, (124, 128, 132)), (0.82, (164, 172, 180)), (1.0, (242, 246, 250))],
            "graticule_deg": 5,
            "graticule_color": (95, 168, 211, 56),
            "river_color": (60, 118, 158, 215),
            "river_width": 2,
            "coast_color": (42, 62, 78, 225),
            "coast_width": 2,
            "draw_modern_borders": False,
            "border_color": (240, 244, 248, 145),
            "border_width": 2,
        },
        [{"coords": EASTERN_FRONT_1920, "color": (95, 198, 255, 240), "width": 4, "dash": False}],
    )

    print("\n=== Baking HAKKARI_MOUNTAINS High-Res SRTM DEM (Zoom 8) ===")
    hak_dem = sample_equirect_dem(HAKKARI_BOUNDS, z=8, cols=160, rows=110)
    write_dem_bin_gz(OUT_DIR / "hakkari_dem.bin.gz", HAKKARI_BOUNDS, hak_dem)

    print("\n=== Baking HAKKARI_MOUNTAINS Tactical Topographic Texture (1280x880) ===")
    hak_tex_dem = sample_equirect_dem(HAKKARI_BOUNDS, z=8, cols=1280, rows=880)
    hak_land = np.ones((880, 1280), dtype=bool)
    # Remove synthetic straight line overlays — use authentic Natural Earth 1:10m rivers!
    render_map_texture(
        OUT_DIR / "hakkari_ch5_1993.png", hak_tex_dem, hak_land, HAKKARI_BOUNDS,
        land_gj, lakes_gj, rivers_gj, countries_gj,
        {
            "z_factor": 0.0068,
            "land_max_m": 4150.0,
            "contour_step_m": 200.0,
            "contour_color": (38, 64, 52),
            "sea_stops": [(0.0, (14, 34, 38)), (1.0, (24, 62, 68))],
            "land_stops": [(0.0, (52, 86, 68)), (0.30, (66, 98, 72)), (0.55, (108, 114, 88)), (0.76, (148, 144, 134)), (0.90, (214, 224, 226)), (1.0, (246, 252, 255))],
            "graticule_deg": 0.5,
            "graticule_color": (86, 197, 150, 58),
            "river_color": (70, 188, 232, 235),
            "river_width": 3,
            "coast_color": (86, 197, 150, 190),
            "coast_width": 2,
            "draw_modern_borders": True,
            "border_color": (255, 110, 88, 230),
            "border_width": 3,
        },
        [],
    )

    # Apply museum-grade serif calligraphic cartographic labels onto all 5 maps
    ottoman_labels = [
        (34.2, 43.3, "KARADENİZ", 20, (164, 206, 226, 210), True, False),
        (25.2, 34.0, "AKDENİZ", 22, (164, 206, 226, 210), True, False),
        (25.1, 38.2, "EGE", 14, (164, 206, 226, 195), True, False),
        (37.2, 22.8, "KIZILDENİZ", 15, (164, 206, 226, 195), True, False),
        (49.4, 41.2, "HAZAR", 14, (164, 206, 226, 195), True, False),
        (49.0, 29.0, "BASRA KÖRFEZİ", 11, (164, 206, 226, 190), True, False),
        (42.9, 38.6, "Van Gölü", 12, (186, 224, 240, 220), False, False),
        (33.2, 35.1, "KIBRIS", 13, (242, 228, 196, 225), False, True),
        (24.9, 35.2, "GİRİT", 12, (242, 228, 196, 220), False, True),
        (34.4, 45.2, "KIRIM", 14, (242, 228, 196, 220), True, True),
        (44.3, 39.7, "Ağrı Dağı 5.137m", 12, (248, 240, 222, 215), False, False),
        (33.8, 37.1, "Toroslar", 14, (238, 222, 190, 195), False, False),
        (44.2, 42.9, "Kafkas Dağları", 15, (238, 222, 190, 200), False, False),
    ]
    ch2_extra = [
        (37.2, 36.8, "Bağdat Demiryolu (1903+)", 12, (255, 208, 110, 235), False, True),
        (37.4, 29.2, "Hicaz Demiryolu (1900–1908)", 12, (140, 238, 178, 235), False, True),
    ]
    for fname, extra in [
        ("ottoman_ch1_1553.png", []),
        ("ottoman_ch2_1878.png", ch2_extra),
        ("ottoman_ch3_1914.png", []),
        ("ottoman_ch4_1920.png", []),
    ]:
        p = OUT_DIR / fname
        im = Image.open(p).convert("RGBA")
        lbl_layer = Image.new("RGBA", im.size, (0, 0, 0, 0))
        draw_cartographic_labels(lbl_layer, ottoman_labels + extra, OTTOMAN_BOUNDS, im.width, im.height)
        Image.alpha_composite(im, lbl_layer).convert("RGB").save(p, format="PNG", optimize=True)

    hakkari_labels = [
        (44.00, 37.43, "CİLO / ULUDORUK (4.135m)", 18, (236, 250, 244, 235), False, True),
        (44.29, 37.60, "YÜKSEKOVA OVASI", 17, (226, 245, 236, 220), True, False),
        (44.18, 37.30, "İKİYAKA", 17, (248, 224, 196, 225), False, True),
        (44.22, 37.09, "BALKAYA (2.487m)", 16, (248, 224, 196, 225), False, True),
        (43.05, 37.61, "KATO DAĞI", 18, (236, 250, 244, 225), False, True),
        (42.17, 37.53, "GABAR", 17, (236, 250, 244, 220), False, True),
        (43.40, 37.02, "TÜRKİYE – IRAK SINIRI", 15, (255, 168, 150, 225), True, True),
    ]
    hp = OUT_DIR / "hakkari_ch5_1993.png"
    him = Image.open(hp).convert("RGBA")
    hlbl = Image.new("RGBA", him.size, (0, 0, 0, 0))
    draw_cartographic_labels(hlbl, hakkari_labels, HAKKARI_BOUNDS, him.width, him.height)
    Image.alpha_composite(him, hlbl).convert("RGB").save(hp, format="PNG", optimize=True)
    print("Applied calligraphic cartographic labels to all 5 maps.")

    total = sum(p.stat().st_size for p in OUT_DIR.iterdir() if p.is_file())
    print(f"\nDONE! Total digital twin geo assets: {total:,} bytes ({total / (1024 * 1024):.2f} MB)")


if __name__ == "__main__":
    main()
