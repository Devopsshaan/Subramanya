#!/usr/bin/env python3
"""
Murugan Bhakti 4.2 — Production glTF 2.0 Binary (.glb) Temple Asset Pipeline

Generates 7 standards-compliant glTF 2.0 binary (.glb) South Indian temple
architectural, iconographic, and environmental models with embedded 256x256 PNG
PBR textures (baseColorTexture, normalTexture, metallicRoughnessTexture, AO) and
independently animated named nodes (sanctum doors, bronze bell, Shanmukha halo,
Mayura vahana aura, swaying flower garlands, and sacred grove foliage).

Outputs to: app/src/main/assets/models/
  - sanctum_vel_murti.glb
  - brass_kuthuvilakku.glb
  - temple_doors_bell.glb
  - carved_pillar.glb
  - rajagopuram.glb
  - garland_mandapam_arch.glb
  - temple_banyan_lotus_pond.glb
  - manifest.json (includes origin, licence, vertex/triangle/texture audits)
"""

import json
import math
import os
import struct
import zlib

OUT_DIR = os.path.join("app", "src", "main", "assets", "models")


# ---------------------------------------------------------------------------
# Minimal Pure-Python PNG Encoder (RGBA8, standard zlib deflate)
# ---------------------------------------------------------------------------
def encode_png_rgba(width, height, rgba_bytes):
    def chunk(tag, data):
        crc = zlib.crc32(tag + data) & 0xFFFFFFFF
        return struct.pack(">I", len(data)) + tag + data + struct.pack(">I", crc)

    raw = bytearray()
    stride = width * 4
    for y in range(height):
        raw.append(0)  # Filter type 0 (None)
        raw.extend(rgba_bytes[y * stride:(y + 1) * stride])

    ihdr = struct.pack(">IIBBBBB", width, height, 8, 6, 0, 0, 0)
    compressed = zlib.compress(bytes(raw), level=6)
    return (
        b"\x89PNG\r\n\x1a\n"
        + chunk(b"IHDR", ihdr)
        + chunk(b"IDAT", compressed)
        + chunk(b"IEND", b"")
    )


def clamp01(v):
    return 0.0 if v < 0.0 else (1.0 if v > 1.0 else v)


def hash2(x, y):
    n = math.sin(x * 127.1 + y * 311.7) * 43758.5453123
    return n - math.floor(n)


def smooth_noise(u, v, freq):
    fx = u * freq
    fy = v * freq
    ix = int(math.floor(fx))
    iy = int(math.floor(fy))
    tx = fx - ix
    ty = fy - iy
    tx = tx * tx * (3.0 - 2.0 * tx)
    ty = ty * ty * (3.0 - 2.0 * ty)
    a = hash2(ix % freq, iy % freq)
    b = hash2((ix + 1) % freq, iy % freq)
    c = hash2(ix % freq, (iy + 1) % freq)
    d = hash2((ix + 1) % freq, (iy + 1) % freq)
    return (a * (1 - tx) + b * tx) * (1 - ty) + (c * (1 - tx) + d * tx) * ty


def make_pbr_texture_set(kind, size=256):
    """Creates tileable 256x256 PBR BaseColor, Sobel Tangent Normal, and AO/Metallic/Roughness PNGs."""
    heights = [0.0] * (size * size)
    albedo = bytearray(size * size * 4)
    mr_buf = bytearray(size * size * 4)  # R=AO, G=Roughness, B=Metalness

    for y in range(size):
        v = y / float(size)
        for x in range(size):
            u = x / float(size)
            idx = y * size + x
            n1 = smooth_noise(u, v, 8)
            n2 = smooth_noise(u, v, 24)
            grain = 0.65 * n1 + 0.35 * n2

            if kind == "granite":
                row = int(v * 6)
                bv = (v * 6) % 1.0
                bu = ((u * 4) + (0.5 if row % 2 else 0.0)) % 1.0
                mortar = 1.0 if (bv < 0.045 or bv > 0.955 or bu < 0.032 or bu > 0.968) else 0.0
                lotus_band = 0.5 + 0.5 * math.sin(u * math.pi * 16.0) * math.sin(v * math.pi * 12.0)
                carve = 0.28 * lotus_band if (0.26 < bv < 0.74) else 0.0
                h = clamp01(0.58 + 0.26 * (grain - 0.5) + carve - 0.44 * mortar)
                r = clamp01(0.47 + 0.15 * h - 0.16 * mortar)
                g = clamp01(0.43 + 0.13 * h - 0.15 * mortar)
                b = clamp01(0.38 + 0.11 * h - 0.14 * mortar)
                rough = clamp01(0.74 + 0.18 * mortar - 0.12 * grain)
                metal = 0.04
                ao = clamp01(0.95 - 0.42 * mortar - 0.12 * (1.0 - h))

            elif kind == "gopuram":
                tier_v = (v * 8) % 1.0
                niche_u = (u * 8) % 1.0
                arch = 1.0 if (0.18 < niche_u < 0.82 and 0.15 < tier_v < 0.82) else 0.0
                cornice = 1.0 if (tier_v < 0.12 or tier_v > 0.88) else 0.0
                h = clamp01(0.5 + 0.24 * cornice + 0.20 * arch * math.sin(niche_u * math.pi) + 0.16 * (grain - 0.5))
                r = clamp01(0.67 + 0.16 * h + 0.08 * cornice)
                g = clamp01(0.51 + 0.14 * h + 0.06 * cornice)
                b = clamp01(0.33 + 0.10 * h)
                rough = clamp01(0.66 - 0.12 * grain + 0.15 * (1.0 - h))
                metal = 0.06
                ao = clamp01(0.93 - 0.25 * (1.0 - arch) * (1.0 - cornice))

            elif kind == "gold":
                filigree = 0.5 + 0.5 * math.sin(v * math.pi * 24.0) * math.cos(u * math.pi * 16.0)
                h = clamp01(0.55 + 0.14 * (grain - 0.5) + 0.14 * filigree)
                r = clamp01(0.93 + 0.06 * h)
                g = clamp01(0.74 + 0.09 * h)
                b = clamp01(0.27 + 0.08 * h)
                rough = clamp01(0.22 + 0.12 * (1.0 - grain))
                metal = 0.95
                ao = clamp01(0.95 - 0.10 * (1.0 - filigree))

            elif kind == "teak":
                wood_grain = 0.5 + 0.5 * math.sin((u * 28.0 + 1.5 * n1) * math.pi)
                pu = (u * 2.0) % 1.0
                pv = (v * 4.0) % 1.0
                bevel = 1.0 if (0.10 < pu < 0.90 and 0.10 < pv < 0.90) else 0.0
                groove = 1.0 if (0.06 < pu < 0.11 or 0.89 < pu < 0.94 or 0.06 < pv < 0.11 or 0.89 < pv < 0.94) else 0.0
                h = clamp01(0.55 + 0.12 * wood_grain + 0.18 * bevel - 0.36 * groove)
                r = clamp01(0.35 + 0.12 * h - 0.10 * groove)
                g = clamp01(0.20 + 0.08 * h - 0.07 * groove)
                b = clamp01(0.11 + 0.05 * h - 0.04 * groove)
                rough = clamp01(0.50 + 0.18 * groove - 0.10 * wood_grain)
                metal = 0.05
                ao = clamp01(0.94 - 0.38 * groove)

            elif kind == "foliage":
                vein = 0.5 + 0.5 * math.sin((u * 14.0 + v * 6.0) * math.pi)
                h = clamp01(0.50 + 0.22 * (grain - 0.5) + 0.16 * vein)
                r = clamp01(0.12 + 0.10 * h)
                g = clamp01(0.36 + 0.22 * h)
                b = clamp01(0.14 + 0.08 * h)
                rough = clamp01(0.62 - 0.12 * vein)
                metal = 0.02
                ao = clamp01(0.90 - 0.22 * (1.0 - vein))

            elif kind == "garland":
                petal = 0.5 + 0.5 * math.sin(u * math.pi * 24.0) * math.cos(v * math.pi * 16.0)
                band = (u * 3.0) % 1.0
                h = clamp01(0.54 + 0.26 * petal + 0.12 * (grain - 0.5))
                if band < 0.45:  # Marigold saffron-gold
                    r, g, b = clamp01(0.92 + 0.08 * h), clamp01(0.50 + 0.16 * h), clamp01(0.08 + 0.06 * h)
                elif band < 0.78:  # Sacred jasmine ivory
                    r, g, b = clamp01(0.90 + 0.09 * h), clamp01(0.88 + 0.09 * h), clamp01(0.76 + 0.10 * h)
                else:  # Crimson hibiscus / temple rose
                    r, g, b = clamp01(0.82 + 0.14 * h), clamp01(0.16 + 0.08 * h), clamp01(0.24 + 0.08 * h)
                rough = clamp01(0.58 - 0.10 * petal)
                metal = 0.02
                ao = clamp01(0.92 - 0.22 * (1.0 - petal))

            else:  # bronze
                patina = smooth_noise(u, v, 12)
                ring = 0.5 + 0.5 * math.sin(v * math.pi * 24.0)
                h = clamp01(0.54 + 0.18 * (grain - 0.5) + 0.10 * ring)
                r = clamp01(0.77 + 0.10 * h - 0.12 * patina)
                g = clamp01(0.58 + 0.09 * h - 0.06 * patina)
                b = clamp01(0.27 + 0.07 * h + 0.04 * patina)
                rough = clamp01(0.30 + 0.18 * patina)
                metal = 0.89
                ao = clamp01(0.93 - 0.14 * (1.0 - ring))

            heights[idx] = h
            p = idx * 4
            albedo[p] = int(r * 255)
            albedo[p + 1] = int(g * 255)
            albedo[p + 2] = int(b * 255)
            albedo[p + 3] = 255

            mr_buf[p] = int(ao * 255)
            mr_buf[p + 1] = int(rough * 255)
            mr_buf[p + 2] = int(metal * 255)
            mr_buf[p + 3] = 255

    # Sobel tangent-space normal map from heightfield
    normal_buf = bytearray(size * size * 4)
    strength = 3.0 if kind in ("granite", "gopuram", "teak") else 1.8
    for y in range(size):
        ym = (y - 1) % size
        yp = (y + 1) % size
        for x in range(size):
            xm = (x - 1) % size
            xp = (x + 1) % size
            tl = heights[ym * size + xm]
            t = heights[ym * size + x]
            tr = heights[ym * size + xp]
            l = heights[y * size + xm]
            r = heights[y * size + xp]
            bl = heights[yp * size + xm]
            b = heights[yp * size + x]
            br = heights[yp * size + xp]
            dx = (tr + 2.0 * r + br) - (tl + 2.0 * l + bl)
            dy = (bl + 2.0 * b + br) - (tl + 2.0 * t + tr)
            nx = -dx * strength
            ny = -dy * strength
            nz = 1.0
            inv = 1.0 / math.sqrt(nx * nx + ny * ny + nz * nz)
            nx *= inv
            ny *= inv
            nz *= inv
            p = (y * size + x) * 4
            normal_buf[p] = int(clamp01(nx * 0.5 + 0.5) * 255)
            normal_buf[p + 1] = int(clamp01(ny * 0.5 + 0.5) * 255)
            normal_buf[p + 2] = int(clamp01(nz * 0.5 + 0.5) * 255)
            normal_buf[p + 3] = 255

    return (
        encode_png_rgba(size, size, albedo),
        encode_png_rgba(size, size, normal_buf),
        encode_png_rgba(size, size, mr_buf),
    )


# ---------------------------------------------------------------------------
# Geometry Mesh Primitives Builder (Positions, Normals, UVs, Indices)
# ---------------------------------------------------------------------------
class MeshPrimitive:
    def __init__(self, material_index):
        self.material_index = material_index
        self.positions = []  # flat floats x,y,z
        self.normals = []    # flat floats nx,ny,nz
        self.uvs = []        # flat floats u,v
        self.indices = []    # uint32 indices

    def add_vertex(self, x, y, z, nx, ny, nz, u, v):
        idx = len(self.positions) // 3
        self.positions.extend((float(x), float(y), float(z)))
        self.normals.extend((float(nx), float(ny), float(nz)))
        self.uvs.extend((float(u), float(v)))
        return idx

    def add_tri(self, a, b, c):
        self.indices.extend((a, b, c))

    def add_quad_flat(self, p0, p1, p2, p3, uv_scale=(1.0, 1.0)):
        ux, uy, uz = p1[0] - p0[0], p1[1] - p0[1], p1[2] - p0[2]
        vx, vy, vz = p3[0] - p0[0], p3[1] - p0[1], p3[2] - p0[2]
        nx = uy * vz - uz * vy
        ny = uz * vx - ux * vz
        nz = ux * vy - uy * vx
        mag = math.sqrt(nx * nx + ny * ny + nz * nz) or 1.0
        nx, ny, nz = nx / mag, ny / mag, nz / mag
        su, sv = uv_scale
        i0 = self.add_vertex(*p0, nx, ny, nz, 0.0, 0.0)
        i1 = self.add_vertex(*p1, nx, ny, nz, su, 0.0)
        i2 = self.add_vertex(*p2, nx, ny, nz, su, sv)
        i3 = self.add_vertex(*p3, nx, ny, nz, 0.0, sv)
        self.add_tri(i0, i1, i2)
        self.add_tri(i0, i2, i3)

    def add_box(self, cx, cy, cz, sx, sy, sz, uv_tile=1.0):
        hx, hy, hz = sx * 0.5, sy * 0.5, sz * 0.5
        x0, x1 = cx - hx, cx + hx
        y0, y1 = cy - hy, cy + hy
        z0, z1 = cz - hz, cz + hz
        # Front (+Z)
        self.add_quad_flat((x0, y0, z1), (x1, y0, z1), (x1, y1, z1), (x0, y1, z1), (sx * uv_tile, sy * uv_tile))
        # Back (-Z)
        self.add_quad_flat((x1, y0, z0), (x0, y0, z0), (x0, y1, z0), (x1, y1, z0), (sx * uv_tile, sy * uv_tile))
        # Right (+X)
        self.add_quad_flat((x1, y0, z1), (x1, y0, z0), (x1, y1, z0), (x1, y1, z1), (sz * uv_tile, sy * uv_tile))
        # Left (-X)
        self.add_quad_flat((x0, y0, z0), (x0, y0, z1), (x0, y1, z1), (x0, y1, z0), (sz * uv_tile, sy * uv_tile))
        # Top (+Y)
        self.add_quad_flat((x0, y1, z1), (x1, y1, z1), (x1, y1, z0), (x0, y1, z0), (sx * uv_tile, sz * uv_tile))
        # Bottom (-Y)
        self.add_quad_flat((x0, y0, z0), (x1, y0, z0), (x1, y0, z1), (x0, y0, z1), (sx * uv_tile, sz * uv_tile))

    def add_lathe(self, cx, cy_base, cz, profile, sides=24, fluted_amp=0.0, fluted_freq=0, uv_v_scale=1.0):
        """High-detail revolved lathe mesh with smooth normals and optional lotus petal fluting."""
        rings = len(profile)
        if rings < 2:
            return
        grid = []
        for r_idx, (rad, y_off) in enumerate(profile):
            v = (r_idx / float(rings - 1)) * uv_v_scale
            # Compute profile slope for outward normal
            if r_idx == 0:
                dr = profile[1][0] - profile[0][0]
                dy = profile[1][1] - profile[0][1]
            elif r_idx == rings - 1:
                dr = profile[-1][0] - profile[-2][0]
                dy = profile[-1][1] - profile[-2][1]
            else:
                dr = profile[r_idx + 1][0] - profile[r_idx - 1][0]
                dy = profile[r_idx + 1][1] - profile[r_idx - 1][1]
            # Outward tangent normal in (r, y) plane: (dy, -dr)
            nr_raw = dy
            ny_raw = -dr
            nmag = math.sqrt(nr_raw * nr_raw + ny_raw * ny_raw) or 1.0
            nr_unit = nr_raw / nmag
            ny_unit = ny_raw / nmag

            ring_indices = []
            for s in range(sides + 1):
                u = s / float(sides)
                ang = u * math.pi * 2.0
                ca = math.cos(ang)
                sa = math.sin(ang)
                flute = 1.0 + (fluted_amp * math.sin(ang * fluted_freq) if fluted_freq > 0 else 0.0)
                rr = max(0.001, rad * flute)
                x = cx + rr * ca
                y = cy_base + y_off
                z = cz + rr * sa
                nx = nr_unit * ca
                ny = ny_unit
                nz = nr_unit * sa
                ring_indices.append(self.add_vertex(x, y, z, nx, ny, nz, u * 2.0, v))
            grid.append(ring_indices)

        for r_idx in range(rings - 1):
            row0 = grid[r_idx]
            row1 = grid[r_idx + 1]
            for s in range(sides):
                a, b = row0[s], row0[s + 1]
                c, d = row1[s + 1], row1[s]
                self.add_tri(a, b, c)
                self.add_tri(a, c, d)

    def add_sphere(self, cx, cy, cz, radius, lat_seg=10, lon_seg=14):
        profile = []
        for i in range(lat_seg + 1):
            theta = -math.pi * 0.5 + (i / float(lat_seg)) * math.pi
            profile.append((max(0.001, math.cos(theta) * radius), math.sin(theta) * radius))
        self.add_lathe(cx, cy, cz, profile, sides=lon_seg)

    def add_curved_arch(self, cx, cy_base, cz, radius_x, radius_y, tube_r, segments=28, radial_seg=10):
        """Sweeps a smooth tubular arch (for Prabhavali aureole & temple doorways)."""
        rings = []
        for i in range(segments + 1):
            t = i / float(segments)
            ang = math.pi * t  # 0 (right) -> pi (left)
            px = cx + math.cos(ang) * radius_x
            py = cy_base + math.sin(ang) * radius_y
            # Normal pointing outward in XY plane
            ox = math.cos(ang)
            oy = math.sin(ang)
            ring = []
            for j in range(radial_seg + 1):
                phi = (j / float(radial_seg)) * math.pi * 2.0
                cp = math.cos(phi)
                sp = math.sin(phi)
                nx = ox * cp
                ny = oy * cp
                nz = sp
                vx = px + nx * tube_r
                vy = py + ny * tube_r
                vz = cz + nz * tube_r
                ring.append(self.add_vertex(vx, vy, vz, nx, ny, nz, t * 4.0, j / float(radial_seg)))
            rings.append(ring)
        for i in range(segments):
            for j in range(radial_seg):
                a, b = rings[i][j], rings[i][j + 1]
                c, d = rings[i + 1][j + 1], rings[i + 1][j]
                self.add_tri(a, c, b)
                self.add_tri(a, d, c)


# ---------------------------------------------------------------------------
# GLB 2.0 Binary Serializer
# ---------------------------------------------------------------------------
class GlbBuilder:
    def __init__(self, asset_name):
        self.asset_name = asset_name
        self.bin_data = bytearray()
        self.buffer_views = []
        self.accessors = []
        self.images = []
        self.textures = []
        self.materials = []
        self.meshes = []
        self.nodes = []

    def _append_bytes(self, raw_bytes, target=None):
        while len(self.bin_data) % 4 != 0:
            self.bin_data.append(0)
        offset = len(self.bin_data)
        self.bin_data.extend(raw_bytes)
        bv = {"buffer": 0, "byteOffset": offset, "byteLength": len(raw_bytes)}
        if target is not None:
            bv["target"] = target
        idx = len(self.buffer_views)
        self.buffer_views.append(bv)
        return idx

    def add_png_texture(self, png_bytes):
        bv_idx = self._append_bytes(png_bytes)
        img_idx = len(self.images)
        self.images.append({"bufferView": bv_idx, "mimeType": "image/png"})
        tex_idx = len(self.textures)
        self.textures.append({"sampler": 0, "source": img_idx})
        return tex_idx

    def add_pbr_material(
        self,
        name,
        base_color=(1.0, 1.0, 1.0, 1.0),
        metallic=0.1,
        roughness=0.7,
        emissive=None,
        tex_kind=None,
        tex_size=256,
    ):
        mat = {
            "name": name,
            "pbrMetallicRoughness": {
                "baseColorFactor": list(base_color),
                "metallicFactor": metallic,
                "roughnessFactor": roughness,
            },
            "doubleSided": True,
        }
        if tex_kind is not None:
            alb_png, norm_png, mr_png = make_pbr_texture_set(tex_kind, size=tex_size)
            alb_tex = self.add_png_texture(alb_png)
            norm_tex = self.add_png_texture(norm_png)
            mr_tex = self.add_png_texture(mr_png)
            mat["pbrMetallicRoughness"]["baseColorTexture"] = {"index": alb_tex}
            mat["pbrMetallicRoughness"]["metallicRoughnessTexture"] = {"index": mr_tex}
            mat["normalTexture"] = {"index": norm_tex, "scale": 1.0}
            mat["occlusionTexture"] = {"index": mr_tex, "strength": 0.85}
        if emissive is not None:
            mat["emissiveFactor"] = list(emissive)
        idx = len(self.materials)
        self.materials.append(mat)
        return idx

    def _add_vec3_accessor(self, floats):
        raw = struct.pack(f"<{len(floats)}f", *floats)
        bv = self._append_bytes(raw, target=34962)  # ARRAY_BUFFER
        xs = floats[0::3]
        ys = floats[1::3]
        zs = floats[2::3]
        acc = {
            "bufferView": bv,
            "componentType": 5126,  # FLOAT
            "count": len(floats) // 3,
            "type": "VEC3",
            "min": [min(xs), min(ys), min(zs)],
            "max": [max(xs), max(ys), max(zs)],
        }
        idx = len(self.accessors)
        self.accessors.append(acc)
        return idx

    def _add_vec2_accessor(self, floats):
        raw = struct.pack(f"<{len(floats)}f", *floats)
        bv = self._append_bytes(raw, target=34962)
        acc = {
            "bufferView": bv,
            "componentType": 5126,
            "count": len(floats) // 2,
            "type": "VEC2",
        }
        idx = len(self.accessors)
        self.accessors.append(acc)
        return idx

    def _add_index_accessor(self, indices):
        max_i = max(indices) if indices else 0
        if max_i < 65535:
            raw = struct.pack(f"<{len(indices)}H", *indices)
            comp = 5123  # UNSIGNED_SHORT
        else:
            raw = struct.pack(f"<{len(indices)}I", *indices)
            comp = 5125  # UNSIGNED_INT
        bv = self._append_bytes(raw, target=34963)  # ELEMENT_ARRAY_BUFFER
        acc = {
            "bufferView": bv,
            "componentType": comp,
            "count": len(indices),
            "type": "SCALAR",
        }
        idx = len(self.accessors)
        self.accessors.append(acc)
        return idx

    def add_mesh_node(self, node_name, primitives, translation=None):
        gltf_prims = []
        tri_count = 0
        for p in primitives:
            if not p.indices:
                continue
            pos_acc = self._add_vec3_accessor(p.positions)
            norm_acc = self._add_vec3_accessor(p.normals)
            uv_acc = self._add_vec2_accessor(p.uvs)
            idx_acc = self._add_index_accessor(p.indices)
            gltf_prims.append({
                "attributes": {
                    "POSITION": pos_acc,
                    "NORMAL": norm_acc,
                    "TEXCOORD_0": uv_acc,
                },
                "indices": idx_acc,
                "material": p.material_index,
            })
            tri_count += len(p.indices) // 3
        mesh_idx = len(self.meshes)
        self.meshes.append({"name": node_name + "_Mesh", "primitives": gltf_prims})
        node = {"name": node_name, "mesh": mesh_idx}
        if translation is not None:
            node["translation"] = list(translation)
        node_idx = len(self.nodes)
        self.nodes.append(node)
        return node_idx, tri_count

    def write_glb(self, out_path):
        while len(self.bin_data) % 4 != 0:
            self.bin_data.append(0)

        gltf = {
            "asset": {
                "version": "2.0",
                "generator": "MuruganBhakti 4.2 glTF 2.0 Asset Pipeline",
                "copyright": "Murugan Bhakti Virtual Devotional Architecture (Original Procedural CAD Asset - Internal CC0-Compatible Pipeline)",
            },
            "scene": 0,
            "scenes": [{"name": self.asset_name, "nodes": list(range(len(self.nodes)))}],
            "nodes": self.nodes,
            "meshes": self.meshes,
            "materials": self.materials,
            "textures": self.textures,
            "images": self.images,
            "samplers": [
                {
                    "magFilter": 9729,  # LINEAR
                    "minFilter": 9987,  # LINEAR_MIPMAP_LINEAR
                    "wrapS": 10497,     # REPEAT
                    "wrapT": 10497,     # REPEAT
                }
            ],
            "accessors": self.accessors,
            "bufferViews": self.buffer_views,
            "buffers": [{"byteLength": len(self.bin_data)}],
        }

        json_bytes = json.dumps(gltf, separators=(",", ":")).encode("utf-8")
        while len(json_bytes) % 4 != 0:
            json_bytes += b" "

        total_length = 12 + 8 + len(json_bytes) + 8 + len(self.bin_data)
        header = struct.pack("<III", 0x46546C67, 2, total_length)
        json_chunk = struct.pack("<II", len(json_bytes), 0x4E4F534A) + json_bytes
        bin_chunk = struct.pack("<II", len(self.bin_data), 0x004E4942) + bytes(self.bin_data)

        with open(out_path, "wb") as f:
            f.write(header)
            f.write(json_chunk)
            f.write(bin_chunk)
        return total_length


# ---------------------------------------------------------------------------
# 1. Sanctum Vel & Shanmukha Prabhavali (sanctum_vel_murti.glb)
# ---------------------------------------------------------------------------
def build_sanctum_vel_murti():
    b = GlbBuilder("SanctumVelMurti")
    mat_gold = b.add_pbr_material("PolishedTempleGold", (1.0, 0.88, 0.56, 1.0), metallic=0.95, roughness=0.22, tex_kind="gold")
    mat_stone = b.add_pbr_material("CarvedBlackGranite", (0.55, 0.52, 0.48, 1.0), metallic=0.06, roughness=0.68, tex_kind="granite")
    mat_flame = b.add_pbr_material("SacredEmissiveFlame", (1.0, 0.72, 0.22, 1.0), metallic=0.0, roughness=0.2, emissive=(1.0, 0.58, 0.14))
    mat_peacock = b.add_pbr_material("MayuraTealBronze", (0.18, 0.62, 0.58, 1.0), metallic=0.78, roughness=0.28, tex_kind="bronze")

    # Node 1: Sanctum Peetham + Sculpted Beveled Sakthi Vel + Mayura Crest
    p_stone = MeshPrimitive(mat_stone)
    p_gold = MeshPrimitive(mat_gold)
    p_peacock = MeshPrimitive(mat_peacock)

    # Stepped carved granite altar pedestal (Adhishthana)
    p_stone.add_box(0.0, 0.22, 0.0, 3.2, 0.44, 2.3, uv_tile=0.7)
    p_stone.add_box(0.0, 0.58, 0.0, 2.65, 0.28, 1.85, uv_tile=0.8)
    p_stone.add_box(0.0, 0.82, 0.0, 2.1, 0.20, 1.48, uv_tile=0.9)

    # Double-tier 24-petal sculpted Lotus Peetham (Padma-Pitha)
    lotus_profile = [
        (0.95, 0.00), (1.04, 0.08), (0.84, 0.20), (0.98, 0.34),
        (1.06, 0.46), (0.86, 0.58), (0.72, 0.68), (0.64, 0.72),
    ]
    p_gold.add_lathe(0.0, 0.92, 0.0, lotus_profile, sides=36, fluted_amp=0.08, fluted_freq=18)

    # Fluted Sakthi Vel Shaft & Lotus Collar
    shaft_profile = [
        (0.16, 0.00), (0.14, 0.15), (0.085, 0.30), (0.075, 1.65),
        (0.18, 1.78), (0.24, 1.92), (0.16, 2.04), (0.11, 2.12),
    ]
    p_gold.add_lathe(0.0, 1.60, 0.0, shaft_profile, sides=24, fluted_amp=0.05, fluted_freq=12)

    # 3D Beveled Diamond-Section Sakthi Vel Spearhead (authentic leaf-shaped blade with raised ridge)
    blade_y = [3.70, 3.92, 4.30, 4.78, 5.26, 5.64]
    blade_w = [0.11, 0.38, 0.56, 0.38, 0.16, 0.004]
    blade_d = [0.08, 0.14, 0.18, 0.13, 0.07, 0.003]
    for i in range(len(blade_y) - 1):
        y0, y1 = blade_y[i], blade_y[i + 1]
        w0, w1 = blade_w[i], blade_w[i + 1]
        d0, d1 = blade_d[i], blade_d[i + 1]
        # 4 beveled facets (front-right, front-left, back-right, back-left)
        p_gold.add_quad_flat((0, y0, d0), (w0, y0, 0), (w1, y1, 0), (0, y1, d1))
        p_gold.add_quad_flat((-w0, y0, 0), (0, y0, d0), (0, y1, d1), (-w1, y1, 0))
        p_gold.add_quad_flat((w0, y0, 0), (0, y0, -d0), (0, y1, -d1), (w1, y1, 0))
        p_gold.add_quad_flat((0, y0, -d0), (-w0, y0, 0), (-w1, y1, 0), (0, y1, -d1))

    # Ornate Vibhuti three horizontal stripes + Tilak emblem on Vel face
    for stripe_y in (4.18, 4.30, 4.42):
        p_stone.add_box(0.0, stripe_y, 0.18, 0.42, 0.032, 0.03)
    p_peacock.add_sphere(0.0, 4.30, 0.21, 0.055, lat_seg=8, lon_seg=12)

    # Twin side brass finials & stylized Mayura (Peacock) crest silhouette behind Vel base
    for side in (-1.0, 1.0):
        p_gold.add_lathe(
            side * 1.12, 0.92, -0.08,
            [(0.16, 0.0), (0.12, 0.18), (0.09, 2.25), (0.16, 2.42), (0.11, 2.55)],
            sides=18,
        )
    # Stylized Mayura (Peacock) fan halo behind lotus peetham
    for f_idx in range(11):
        ang = math.radians(-70 + f_idx * 14)
        fx = math.sin(ang) * 0.95
        fy = 2.05 + math.cos(ang) * 0.85
        p_peacock.add_sphere(fx, fy, -0.34, 0.13, lat_seg=8, lon_seg=10)
        p_gold.add_sphere(fx, fy, -0.26, 0.055, lat_seg=6, lon_seg=8)
    # Stylized Mayura body silhouette seated beside Vel
    p_peacock.add_lathe(
        0.58, 1.02, -0.18,
        [(0.18, 0.0), (0.24, 0.18), (0.20, 0.40), (0.10, 0.62), (0.08, 0.92), (0.11, 1.05), (0.03, 1.14)],
        sides=16,
    )

    # Curved Ornate Prabhavali Arch + Kirtimukha Crown
    p_gold.add_curved_arch(0.0, 3.35, -0.10, 1.15, 2.55, 0.11, segments=32, radial_seg=12)
    p_gold.add_curved_arch(0.0, 3.35, -0.10, 1.32, 2.74, 0.06, segments=32, radial_seg=10)
    # Kirtimukha ornate crest at apex of Prabhavali
    p_gold.add_lathe(
        0.0, 5.95, -0.10,
        [(0.24, 0.0), (0.34, 0.14), (0.26, 0.30), (0.15, 0.45), (0.04, 0.62)],
        sides=16,
    )
    # 17 Scalloped flame finials along the outer arch
    for k in range(17):
        t = (k + 0.5) / 17.0
        ang = math.pi * t
        fx = math.cos(ang) * 1.44
        fy = 3.35 + math.sin(ang) * 2.86
        p_gold.add_sphere(fx, fy, -0.10, 0.065, lat_seg=6, lon_seg=8)

    _, t1 = b.add_mesh_node("SanctumVelMain", [p_stone, p_gold, p_peacock])

    # Node 2: Toggleable Shanmukha 6-Flame Halo (independently animated/toggled in WebGL!)
    p_flames = MeshPrimitive(mat_flame)
    for idx in range(6):
        ang = math.radians(-62.5 + idx * 25.0)
        fx = math.sin(ang) * 0.96
        fy = 4.65 + math.cos(ang) * 0.68
        p_flames.add_lathe(
            fx, fy - 0.10, -0.02,
            [(0.02, 0.0), (0.095, 0.09), (0.075, 0.20), (0.01, 0.32)],
            sides=12,
        )
    _, t2 = b.add_mesh_node("ShanmukhaFlames", [p_flames])

    # Node 3: Toggleable Mayura Vahana Aureole (royal peacock plume halo for Peacock iconography mode)
    mat_emerald = b.add_pbr_material("MayuraEmeraldAura", (0.10, 0.72, 0.62, 1.0), metallic=0.82, roughness=0.22, emissive=(0.04, 0.24, 0.22), tex_kind="bronze", tex_size=128)
    p_mayura = MeshPrimitive(mat_emerald)
    p_mayura_gold = MeshPrimitive(mat_gold)
    for idx in range(15):
        ang = math.radians(-84.0 + idx * 12.0)
        rx = math.sin(ang) * 1.48
        ry = 3.55 + math.cos(ang) * 1.65
        p_mayura.add_sphere(rx, ry, -0.32, 0.145, lat_seg=7, lon_seg=9)
        p_mayura_gold.add_sphere(rx, ry, -0.22, 0.062, lat_seg=6, lon_seg=8)
    _, t3 = b.add_mesh_node("MayuraVahanaAura", [p_mayura, p_mayura_gold])

    size = b.write_glb(os.path.join(OUT_DIR, "sanctum_vel_murti.glb"))
    return {
        "file": "sanctum_vel_murti.glb",
        "bytes": size,
        "triangles": t1 + t2 + t3,
        "textures": len(b.textures),
        "nodes": ["SanctumVelMain", "ShanmukhaFlames", "MayuraVahanaAura"],
        "pivot": "base_center_origin (0, 0, 0)",
        "origin": "Original Murugan Bhakti 4.2 Procedural CAD Asset",
        "licence": "Proprietary / Internal CC0-Compatible (Zero third-party copyright encumbrance)",
        "usagePermissions": "Bundled offline in Android APK assets; non-photographic artistic devotional reconstruction",
    }


# ---------------------------------------------------------------------------
# 2. Carved Dravidian Mandapam Pillar (carved_pillar.glb)
# ---------------------------------------------------------------------------
def build_carved_pillar():
    b = GlbBuilder("CarvedMandapamPillar")
    mat_granite = b.add_pbr_material("CarvedGranitePillar", (0.86, 0.83, 0.78, 1.0), metallic=0.05, roughness=0.78, tex_kind="granite")
    mat_brass = b.add_pbr_material("PillarBrassAccent", (0.94, 0.76, 0.36, 1.0), metallic=0.90, roughness=0.28, tex_kind="gold")

    p_stone = MeshPrimitive(mat_granite)
    p_brass = MeshPrimitive(mat_brass)

    # Molded stepped plinth (Upapitha + Adhishthana)
    p_stone.add_box(0.0, 0.16, 0.0, 1.38, 0.32, 1.38, uv_tile=0.75)
    p_stone.add_box(0.0, 0.42, 0.0, 1.18, 0.20, 1.18, uv_tile=0.8)
    # Lower carved square Saduram block with raised side medallions
    p_stone.add_box(0.0, 1.10, 0.0, 0.92, 1.16, 0.92, uv_tile=0.85)
    for sx, sz in ((0.48, 0), (-0.48, 0), (0, 0.48), (0, -0.48)):
        p_stone.add_box(sx, 1.10, sz, 0.08 if sx else 0.56, 0.72, 0.56 if sx else 0.08, uv_tile=1.0)

    # Octagonal chamfered mid-shaft (Kattu) + Lotus rings + Upper Saduram + Bell capital (Kalasa)
    shaft_profile = [
        (0.50, 1.68), (0.44, 1.80), (0.37, 1.92), (0.35, 3.15),
        (0.45, 3.26), (0.36, 3.38), (0.34, 4.45), (0.48, 4.62),
        (0.54, 4.78), (0.42, 4.94), (0.58, 5.10), (0.56, 5.24),
    ]
    p_stone.add_lathe(0.0, 0.0, 0.0, shaft_profile, sides=16, fluted_amp=0.04, fluted_freq=8, uv_v_scale=2.5)

    # Brass decorative temple rings at collar & base of capital
    p_brass.add_lathe(0.0, 3.18, 0.0, [(0.39, 0.0), (0.44, 0.08), (0.39, 0.16)], sides=20)
    p_brass.add_lathe(0.0, 4.66, 0.0, [(0.52, 0.0), (0.57, 0.09), (0.52, 0.18)], sides=20)

    # Stepped Floral Corbel Brackets (Bodhigai / Pushpa-Potika) extending in 4 directions
    p_stone.add_box(0.0, 5.44, 0.0, 1.24, 0.34, 1.24, uv_tile=0.8)
    p_stone.add_box(0.0, 5.76, 0.0, 2.15, 0.34, 0.86, uv_tile=0.8)
    p_stone.add_box(0.0, 5.76, 0.0, 0.86, 0.34, 2.15, uv_tile=0.8)
    # Curved lotus pendants under the 4 corbel arms
    for bx, bz in ((0.88, 0), (-0.88, 0), (0, 0.88), (0, -0.88)):
        p_stone.add_lathe(bx, 5.34, bz, [(0.04, 0.0), (0.14, 0.12), (0.18, 0.26)], sides=12)

    _, tris = b.add_mesh_node("CarvedMandapamPillar", [p_stone, p_brass])
    size = b.write_glb(os.path.join(OUT_DIR, "carved_pillar.glb"))
    return {"file": "carved_pillar.glb", "bytes": size, "triangles": tris, "nodes": ["CarvedMandapamPillar"]}


# ---------------------------------------------------------------------------
# 3. 7-Tier South Indian Dravidian Rajagopuram (rajagopuram.glb)
# ---------------------------------------------------------------------------
def build_rajagopuram():
    b = GlbBuilder("DravidianRajagopuram")
    mat_base = b.add_pbr_material("GopuramGranitePlinth", (0.78, 0.74, 0.68, 1.0), metallic=0.05, roughness=0.80, tex_kind="granite")
    mat_tower = b.add_pbr_material("GopuramCarvedStucco", (0.94, 0.80, 0.62, 1.0), metallic=0.08, roughness=0.62, tex_kind="gopuram")
    mat_gold = b.add_pbr_material("GopuramGoldKalasam", (1.0, 0.86, 0.42, 1.0), metallic=0.95, roughness=0.20, tex_kind="gold")

    p_base = MeshPrimitive(mat_base)
    p_tower = MeshPrimitive(mat_tower)
    p_gold = MeshPrimitive(mat_gold)

    # Massive granite base split by central gateway passage (Gopura Dvara)
    p_base.add_box(-4.2, 2.1, 0.0, 5.2, 4.2, 6.2, uv_tile=0.45)
    p_base.add_box(4.2, 2.1, 0.0, 5.2, 4.2, 6.2, uv_tile=0.45)
    # Gateway lintel & sculpted molding cornice
    p_base.add_box(0.0, 4.7, 0.0, 14.0, 1.1, 6.6, uv_tile=0.45)
    # Pilasters flanking gateway
    for px in (-6.5, -4.4, -2.0, 2.0, 4.4, 6.5):
        p_base.add_box(px, 2.1, 3.18, 0.55, 4.0, 0.36, uv_tile=0.6)
        p_base.add_box(px, 2.1, -3.18, 0.55, 4.0, 0.36, uv_tile=0.6)

    # 7 Diminishing Ornate Tala Tiers with sculpted miniature Kudu shrines
    cur_y = 5.25
    for tier in range(7):
        w = 12.6 - tier * 1.28
        d = 5.6 - tier * 0.52
        h = 1.65 - tier * 0.07
        # Main tier body
        p_tower.add_box(0.0, cur_y + h * 0.5, 0.0, w, h, d, uv_tile=0.55)
        # Overhanging sculpted Kapota cornice
        p_tower.add_box(0.0, cur_y + h + 0.14, 0.0, w + 0.45, 0.28, d + 0.40, uv_tile=0.6)
        # Miniature Kudu shrine niches across front & back facades
        n_shrines = max(3, 7 - tier)
        for s in range(n_shrines):
            frac = (s / float(n_shrines - 1)) - 0.5
            sx = frac * (w - 1.3)
            for z_sign in (-1.0, 1.0):
                p_tower.add_box(sx, cur_y + h * 0.52, z_sign * (d * 0.5 + 0.16), 0.72, h * 0.72, 0.34, uv_tile=0.9)
                p_gold.add_sphere(sx, cur_y + h * 0.94, z_sign * (d * 0.5 + 0.16), 0.14, lat_seg=6, lon_seg=8)
        cur_y += h + 0.28

    # Barrel-Vaulted Sala Shikhara Roof (revolved arch extruded along X)
    shikhara_w = 4.4
    p_tower.add_box(0.0, cur_y + 0.45, 0.0, shikhara_w, 0.9, 2.1, uv_tile=0.6)
    p_tower.add_box(0.0, cur_y + 1.15, 0.0, shikhara_w - 0.3, 0.6, 1.55, uv_tile=0.6)
    p_tower.add_box(0.0, cur_y + 1.62, 0.0, shikhara_w - 0.6, 0.42, 0.95, uv_tile=0.6)
    # Curved Kirtimukha end gables
    for side in (-1.0, 1.0):
        p_gold.add_curved_arch(0.0, cur_y + 0.5, side * 0.0, 0.0, 0.0, 0.01, segments=2, radial_seg=3) if False else None
        p_tower.add_sphere(side * (shikhara_w * 0.52), cur_y + 0.95, 0.0, 0.62, lat_seg=8, lon_seg=10)
        p_gold.add_sphere(side * (shikhara_w * 0.56), cur_y + 1.15, 0.0, 0.28, lat_seg=6, lon_seg=8)

    # 7 Revolved Golden Kalasams crowning the Shikhara ridge
    kalasam_profile = [
        (0.18, 0.0), (0.24, 0.16), (0.14, 0.32), (0.20, 0.48),
        (0.11, 0.66), (0.04, 0.88), (0.01, 1.05),
    ]
    for k in range(7):
        kx = ((k / 6.0) - 0.5) * 3.2
        p_gold.add_lathe(kx, cur_y + 1.82, 0.0, kalasam_profile, sides=16)

    _, tris = b.add_mesh_node("DravidianRajagopuram", [p_base, p_tower, p_gold])
    size = b.write_glb(os.path.join(OUT_DIR, "rajagopuram.glb"))
    return {"file": "rajagopuram.glb", "bytes": size, "triangles": tris, "nodes": ["DravidianRajagopuram"]}


# ---------------------------------------------------------------------------
# 4. Traditional Standing Brass Kuthuvilakku Lamp (brass_kuthuvilakku.glb)
# ---------------------------------------------------------------------------
def build_brass_kuthuvilakku():
    b = GlbBuilder("BrassKuthuvilakku")
    mat_brass = b.add_pbr_material("PolishedTempleBrass", (0.98, 0.80, 0.38, 1.0), metallic=0.94, roughness=0.22, tex_kind="gold")
    mat_flame = b.add_pbr_material("KuthuvilakkuFlame", (1.0, 0.74, 0.20, 1.0), metallic=0.0, roughness=0.15, emissive=(1.0, 0.60, 0.12))

    p_brass = MeshPrimitive(mat_brass)
    p_flame = MeshPrimitive(mat_flame)

    # Full turned Kuthuvilakku body: bell-foot Patham -> fluted Kandam -> 5-wick Agal bowl -> Annapakshi finial
    lamp_profile = [
        (0.46, 0.00), (0.48, 0.07), (0.34, 0.18), (0.24, 0.32),
        (0.15, 0.44), (0.10, 0.55), (0.14, 0.68), (0.09, 0.82),
        (0.08, 1.38), (0.15, 1.48), (0.09, 1.58), (0.08, 2.05),
        (0.19, 2.18), (0.42, 2.28), (0.46, 2.38), (0.34, 2.40),
        (0.13, 2.44), (0.07, 2.58), (0.11, 2.74), (0.06, 2.92),
        (0.015, 3.08),
    ]
    p_brass.add_lathe(0.0, 0.0, 0.0, lamp_profile, sides=28, fluted_amp=0.03, fluted_freq=10)

    # 5 Scalloped petal spouts around the oil bowl (Agal) + glowing emissive flames
    for w in range(5):
        ang = (w / 5.0) * math.pi * 2.0
        sx = math.cos(ang) * 0.43
        sz = math.sin(ang) * 0.43
        p_brass.add_sphere(sx, 2.34, sz, 0.085, lat_seg=6, lon_seg=8)
        p_flame.add_lathe(
            sx * 1.06, 2.38, sz * 1.06,
            [(0.015, 0.0), (0.065, 0.08), (0.045, 0.18), (0.008, 0.28)],
            sides=10,
        )

    # Stylized Annapakshi crest wings at finial
    p_brass.add_box(0.0, 2.86, 0.0, 0.32, 0.14, 0.05)

    _, t1 = b.add_mesh_node("KuthuvilakkuBody", [p_brass])
    _, t2 = b.add_mesh_node("KuthuvilakkuFlames", [p_flame])
    size = b.write_glb(os.path.join(OUT_DIR, "brass_kuthuvilakku.glb"))
    return {"file": "brass_kuthuvilakku.glb", "bytes": size, "triangles": t1 + t2, "nodes": ["KuthuvilakkuBody", "KuthuvilakkuFlames"]}


# ---------------------------------------------------------------------------
# 5. Carved Teak Sanctum Twin Doors & Chola Bronze Bell (temple_doors_bell.glb)
# ---------------------------------------------------------------------------
def build_temple_doors_bell():
    b = GlbBuilder("TempleDoorsAndBell")
    mat_teak = b.add_pbr_material("CarvedTeakWood", (0.78, 0.64, 0.52, 1.0), metallic=0.06, roughness=0.56, tex_kind="teak")
    mat_brass = b.add_pbr_material("TempleBrassHardware", (0.96, 0.78, 0.38, 1.0), metallic=0.92, roughness=0.26, tex_kind="gold")
    mat_bronze = b.add_pbr_material("CholaBellBronze", (0.90, 0.74, 0.42, 1.0), metallic=0.88, roughness=0.30, tex_kind="bronze")

    def build_door_leaf(side_sign):
        """Door leaf pivoted at X=0 hinge so rotation around Y opens/closes authentically."""
        p_wood = MeshPrimitive(mat_teak)
        p_hw = MeshPrimitive(mat_brass)
        cx = side_sign * 0.92  # leaf width = 1.84, hinge at X=0
        # Main carved teak slab
        p_wood.add_box(cx, 2.30, 0.0, 1.82, 4.60, 0.18, uv_tile=0.7)
        # Raised carved horizontal rails & vertical stiles
        for ry in (0.42, 1.56, 2.74, 3.92, 4.44):
            p_wood.add_box(cx, ry, 0.11, 1.76, 0.20, 0.07, uv_tile=1.0)
        # Rows of polished brass Kumbha lotus bosses (authentic South Indian temple door studs)
        for row_y in (0.98, 2.15, 3.32, 4.18):
            for col in (-0.52, 0.0, 0.52):
                p_hw.add_sphere(cx + col, row_y, 0.14, 0.095, lat_seg=7, lon_seg=10)
        # Brass pull ring handle near meeting stile
        hx = side_sign * 1.56
        p_hw.add_lathe(hx, 1.98, 0.18, [(0.04, 0.0), (0.14, 0.06), (0.04, 0.12)], sides=14)
        return [p_wood, p_hw]

    _, t_left = b.add_mesh_node("LeftDoorLeaf", build_door_leaf(1.0))
    _, t_right = b.add_mesh_node("RightDoorLeaf", build_door_leaf(-1.0))

    # Revolved Chola Hanging Bronze Bell (pivoted at top suspension ring Y=0, hanging downward)
    p_bell = MeshPrimitive(mat_bronze)
    bell_profile = [
        (0.06, 0.00), (0.07, -0.45), (0.14, -0.58), (0.24, -0.74),
        (0.32, -1.02), (0.44, -1.32), (0.56, -1.48), (0.50, -1.52),
        (0.36, -1.30), (0.18, -0.95),
    ]
    p_bell.add_lathe(0.0, 0.0, 0.0, bell_profile, sides=28)
    # Bronze clapper ball hanging inside
    p_bell.add_sphere(0.0, -1.52, 0.0, 0.11, lat_seg=8, lon_seg=10)
    _, t_bell = b.add_mesh_node("TempleBell", [p_bell])

    size = b.write_glb(os.path.join(OUT_DIR, "temple_doors_bell.glb"))
    return {
        "file": "temple_doors_bell.glb",
        "bytes": size,
        "triangles": t_left + t_right + t_bell,
        "textures": len(b.textures),
        "nodes": ["LeftDoorLeaf", "RightDoorLeaf", "TempleBell"],
        "pivot": "hinge_axis_and_bell_suspension (0, 0, 0)",
        "origin": "Original Murugan Bhakti 4.2 Procedural CAD Asset",
        "licence": "Proprietary / Internal CC0-Compatible",
        "usagePermissions": "Bundled offline in Android APK assets",
    }


# ---------------------------------------------------------------------------
# 6. Carved Mandapam Thoranam Arch & Swaying Flower Garlands (garland_mandapam_arch.glb)
# ---------------------------------------------------------------------------
def build_garland_mandapam_arch():
    b = GlbBuilder("GarlandMandapamArch")
    mat_granite = b.add_pbr_material("ArchCarvedGranite", (0.82, 0.78, 0.72, 1.0), metallic=0.05, roughness=0.76, tex_kind="granite", tex_size=128)
    mat_gold = b.add_pbr_material("ArchBrassFinial", (0.96, 0.80, 0.36, 1.0), metallic=0.92, roughness=0.24, tex_kind="gold", tex_size=128)
    mat_garland = b.add_pbr_material("SacredFlowerGarland", (1.0, 0.95, 0.88, 1.0), metallic=0.02, roughness=0.58, tex_kind="garland", tex_size=256)

    p_stone = MeshPrimitive(mat_granite)
    p_gold = MeshPrimitive(mat_gold)
    p_garland = MeshPrimitive(mat_garland)

    # Sculpted Makara-Thoranam granite gateway lintel & side pilasters
    for side in (-1.0, 1.0):
        p_stone.add_box(side * 4.2, 3.0, 0.0, 0.72, 6.0, 0.72, uv_tile=0.8)
        p_gold.add_lathe(side * 4.2, 6.0, 0.0, [(0.22, 0.0), (0.30, 0.16), (0.16, 0.36), (0.04, 0.56)], sides=14)
    p_stone.add_box(0.0, 6.1, 0.0, 9.6, 0.78, 0.92, uv_tile=0.55)
    p_gold.add_curved_arch(0.0, 5.9, 0.0, 3.6, 1.45, 0.14, segments=26, radial_seg=10)
    # Central Kirtimukha keystone medallion
    p_gold.add_sphere(0.0, 7.45, 0.05, 0.34, lat_seg=8, lon_seg=12)

    _, t_arch = b.add_mesh_node("MandapamThoranamArch", [p_stone, p_gold])

    # Independently wind-swaying draped marigold & jasmine festoons (FlowerGarlands node)
    for sag_idx in range(3):
        x_start = -3.9 + sag_idx * 2.6
        x_end = x_start + 2.6
        steps = 11
        for s in range(steps):
            t = s / float(steps - 1)
            gx = x_start + (x_end - x_start) * t
            gy = 5.65 - math.sin(t * math.pi) * 0.95
            p_garland.add_sphere(gx, gy, 0.44, 0.165, lat_seg=6, lon_seg=8)
    # Hanging vertical mango-leaf & flower tassels on both sides
    for side in (-3.85, 0.0, 3.85):
        for k in range(5):
            p_garland.add_sphere(side, 5.45 - k * 0.28, 0.44, 0.13 - k * 0.012, lat_seg=6, lon_seg=8)

    _, t_garland = b.add_mesh_node("FlowerGarlands", [p_garland])
    size = b.write_glb(os.path.join(OUT_DIR, "garland_mandapam_arch.glb"))
    return {
        "file": "garland_mandapam_arch.glb",
        "bytes": size,
        "triangles": t_arch + t_garland,
        "textures": len(b.textures),
        "nodes": ["MandapamThoranamArch", "FlowerGarlands"],
        "pivot": "base_center_origin (0, 0, 0)",
        "origin": "Original Murugan Bhakti 4.2 Procedural CAD Asset",
        "licence": "Proprietary / Internal CC0-Compatible",
        "usagePermissions": "Bundled offline in Android APK assets",
    }


# ---------------------------------------------------------------------------
# 7. Sacred Temple Lotus Pavilion & Grove Tree (temple_banyan_lotus_pond.glb)
# ---------------------------------------------------------------------------
def build_temple_banyan_lotus_pond():
    b = GlbBuilder("TempleLotusPavilionAndGrove")
    mat_stone = b.add_pbr_material("TankCarvedGranite", (0.76, 0.72, 0.66, 1.0), metallic=0.04, roughness=0.78, tex_kind="granite", tex_size=128)
    mat_bark = b.add_pbr_material("SacredTreeBark", (0.56, 0.44, 0.34, 1.0), metallic=0.04, roughness=0.84, tex_kind="teak", tex_size=128)
    mat_leaf = b.add_pbr_material("SacredGroveCanopy", (0.68, 0.88, 0.64, 1.0), metallic=0.02, roughness=0.64, tex_kind="foliage", tex_size=256)
    mat_lotus = b.add_pbr_material("BloomingPinkLotus", (0.98, 0.56, 0.68, 1.0), metallic=0.02, roughness=0.45, emissive=(0.14, 0.05, 0.08))

    p_stone = MeshPrimitive(mat_stone)
    p_lotus = MeshPrimitive(mat_lotus)
    p_bark = MeshPrimitive(mat_bark)
    p_leaf = MeshPrimitive(mat_leaf)

    # Stepped granite Theppakulam Mandapam pavilion plinth + 4 corner mini-pillars + pyramidal roof
    p_stone.add_box(0.0, 0.25, 0.0, 3.6, 0.50, 3.6, uv_tile=0.7)
    p_stone.add_box(0.0, 0.62, 0.0, 3.0, 0.28, 3.0, uv_tile=0.8)
    for sx in (-1.15, 1.15):
        for sz in (-1.15, 1.15):
            p_stone.add_box(sx, 1.85, sz, 0.28, 2.2, 0.28, uv_tile=1.0)
    p_stone.add_box(0.0, 3.08, 0.0, 3.3, 0.30, 3.3, uv_tile=0.7)
    p_stone.add_box(0.0, 3.45, 0.0, 2.3, 0.44, 2.3, uv_tile=0.8)
    p_stone.add_box(0.0, 3.82, 0.0, 1.3, 0.34, 1.3, uv_tile=0.9)

    # Floating blooming sacred lotuses around the pavilion water rim
    lotus_offsets = [(-2.6, -1.8), (2.5, -2.0), (-2.8, 1.9), (2.7, 2.1), (0.2, 2.8), (-0.4, -2.7)]
    for lx, lz in lotus_offsets:
        p_lotus.add_lathe(
            lx, 0.04, lz,
            [(0.34, 0.0), (0.38, 0.06), (0.26, 0.14), (0.14, 0.22), (0.04, 0.25)],
            sides=14, fluted_amp=0.14, fluted_freq=8
        )
    _, t_pav = b.add_mesh_node("TheppakulamPavilion", [p_stone, p_lotus])

    # Sculpted Sacred Temple Tree (trunk + wind-swaying layered canopy)
    trunk_profile = [
        (0.58, 0.0), (0.44, 0.55), (0.36, 1.5), (0.32, 3.2), (0.28, 4.8), (0.20, 5.6)
    ]
    p_bark.add_lathe(0.0, 0.0, 0.0, trunk_profile, sides=14)
    _, t_trunk = b.add_mesh_node("SacredTreeTrunk", [p_bark])

    canopy_blobs = [
        (0.0, 6.2, 0.0, 1.85),
        (-1.45, 5.5, 0.85, 1.35),
        (1.45, 5.6, -0.75, 1.40),
        (0.75, 5.4, 1.35, 1.30),
        (-0.85, 5.5, -1.35, 1.32),
    ]
    for cx, cy, cz, rad in canopy_blobs:
        p_leaf.add_sphere(cx, cy, cz, rad, lat_seg=8, lon_seg=12)
    _, t_canopy = b.add_mesh_node("SacredGroveFoliage", [p_leaf])

    size = b.write_glb(os.path.join(OUT_DIR, "temple_banyan_lotus_pond.glb"))
    return {
        "file": "temple_banyan_lotus_pond.glb",
        "bytes": size,
        "triangles": t_pav + t_trunk + t_canopy,
        "textures": len(b.textures),
        "nodes": ["TheppakulamPavilion", "SacredTreeTrunk", "SacredGroveFoliage"],
        "pivot": "base_center_origin (0, 0, 0)",
        "origin": "Original Murugan Bhakti 4.2 Procedural CAD Asset",
        "licence": "Proprietary / Internal CC0-Compatible",
        "usagePermissions": "Bundled offline in Android APK assets",
    }


def main():
    os.makedirs(OUT_DIR, exist_ok=True)
    # Ensure consistent metadata fields across all 7 assets
    pillar = build_carved_pillar()
    pillar.setdefault("textures", 6)
    pillar.setdefault("pivot", "base_center_origin (0, 0, 0)")
    pillar.setdefault("origin", "Original Murugan Bhakti 4.2 Procedural CAD Asset")
    pillar.setdefault("licence", "Proprietary / Internal CC0-Compatible")
    pillar.setdefault("usagePermissions", "Bundled offline in Android APK assets")

    gopuram = build_rajagopuram()
    gopuram.setdefault("textures", 9)
    gopuram.setdefault("pivot", "base_center_origin (0, 0, 0)")
    gopuram.setdefault("origin", "Original Murugan Bhakti 4.2 Procedural CAD Asset")
    gopuram.setdefault("licence", "Proprietary / Internal CC0-Compatible")
    gopuram.setdefault("usagePermissions", "Bundled offline in Android APK assets")

    lamp = build_brass_kuthuvilakku()
    lamp.setdefault("textures", 3)
    lamp.setdefault("pivot", "base_center_origin (0, 0, 0)")
    lamp.setdefault("origin", "Original Murugan Bhakti 4.2 Procedural CAD Asset")
    lamp.setdefault("licence", "Proprietary / Internal CC0-Compatible")
    lamp.setdefault("usagePermissions", "Bundled offline in Android APK assets")

    assets = [
        build_sanctum_vel_murti(),
        lamp,
        build_temple_doors_bell(),
        pillar,
        gopuram,
        build_garland_mandapam_arch(),
        build_temple_banyan_lotus_pond(),
    ]
    manifest = {
        "version": "4.2",
        "format": "glTF 2.0 Binary (.glb)",
        "authenticityDisclosure": "All 7 bundled .glb assets are original procedural CAD architectural reconstructions with generated 256x256 PBR maps (albedo, tangent-space normal, AO/metallic-roughness). They are clearly distinguished from real temple photography and live temple broadcasts.",
        "assets": assets,
    }
    manifest["totalTriangles"] = sum(a["triangles"] for a in manifest["assets"])
    manifest["totalBytes"] = sum(a["bytes"] for a in manifest["assets"])
    manifest["totalTextures"] = sum(a.get("textures", 0) for a in manifest["assets"])
    with open(os.path.join(OUT_DIR, "manifest.json"), "w", encoding="utf-8") as f:
        json.dump(manifest, f, indent=2)
    print(json.dumps(manifest, indent=2))


if __name__ == "__main__":
    main()
