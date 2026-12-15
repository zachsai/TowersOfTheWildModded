import socket, struct, zlib, gzip, io, os, re, math

# ---------------- RCON ----------------
class Rcon:
    def __init__(self, host, port, password, timeout=900):
        self.s = socket.create_connection((host, port), timeout=timeout)
        self.rid = 0
        self._send(3, password)
        rid, typ, body = self._recv()
        if rid == -1:
            raise RuntimeError("rcon auth failed")

    def _send(self, typ, body):
        self.rid += 1
        data = struct.pack('<ii', self.rid, typ) + body.encode('utf-8') + b'\x00\x00'
        self.s.sendall(struct.pack('<i', len(data)) + data)

    def _recvn(self, n):
        b = b''
        while len(b) < n:
            c = self.s.recv(n - len(b))
            if not c:
                raise EOFError
            b += c
        return b

    def _recv(self):
        ln = struct.unpack('<i', self._recvn(4))[0]
        d = self._recvn(ln)
        rid, typ = struct.unpack('<ii', d[:8])
        return rid, typ, d[8:-2].decode('utf-8', 'replace')

    def cmd(self, c):
        self._send(2, c)
        rid, typ, body = self._recv()
        return body


# ---------------- NBT ----------------
def _nbt_payload(f, t):
    if t == 1: return struct.unpack('>b', f.read(1))[0]
    if t == 2: return struct.unpack('>h', f.read(2))[0]
    if t == 3: return struct.unpack('>i', f.read(4))[0]
    if t == 4: return struct.unpack('>q', f.read(8))[0]
    if t == 5: return struct.unpack('>f', f.read(4))[0]
    if t == 6: return struct.unpack('>d', f.read(8))[0]
    if t == 7:
        n = struct.unpack('>i', f.read(4))[0]; return f.read(n)
    if t == 8:
        n = struct.unpack('>H', f.read(2))[0]; return f.read(n).decode('utf-8', 'replace')
    if t == 9:
        et = f.read(1)[0]; n = struct.unpack('>i', f.read(4))[0]
        return [_nbt_payload(f, et) for _ in range(n)]
    if t == 10:
        d = {}
        while True:
            et = f.read(1)[0]
            if et == 0: return d
            nl = struct.unpack('>H', f.read(2))[0]; name = f.read(nl).decode('utf-8', 'replace')
            d[name] = _nbt_payload(f, et)
    if t == 11:
        n = struct.unpack('>i', f.read(4))[0]; return list(struct.unpack('>%di' % n, f.read(4 * n)))
    if t == 12:
        n = struct.unpack('>i', f.read(4))[0]; return list(struct.unpack('>%dq' % n, f.read(8 * n)))
    raise ValueError('bad tag %d' % t)

def read_nbt(data):
    f = io.BytesIO(data)
    t = f.read(1)[0]
    nl = struct.unpack('>H', f.read(2))[0]; f.read(nl)
    return _nbt_payload(f, t)

def read_chunk(world, cx, cz):
    p = os.path.join(world, 'region', 'r.%d.%d.mca' % (cx >> 5, cz >> 5))
    if not os.path.exists(p): return None
    with open(p, 'rb') as fh:
        idx = 4 * ((cx & 31) + (cz & 31) * 32)
        fh.seek(idx); loc = struct.unpack('>I', fh.read(4))[0]
        off, cnt = loc >> 8, loc & 0xff
        if off == 0: return None
        fh.seek(off * 4096)
        ln, comp = struct.unpack('>iB', fh.read(5))
        raw = fh.read(ln - 1)
    if comp == 2: raw = zlib.decompress(raw)
    elif comp == 1: raw = gzip.decompress(raw)
    return read_nbt(raw)

def _unpack(longs, bits, idx):
    per = 64 // bits
    v = longs[idx // per] & 0xFFFFFFFFFFFFFFFF
    return (v >> ((idx % per) * bits)) & ((1 << bits) - 1)

def surface_y(chunk, x, z, min_y=-64):
    hm = chunk.get('Heightmaps', {}).get('WORLD_SURFACE')
    if not hm: return None
    return _unpack(hm, 9, (z & 15) * 16 + (x & 15)) + min_y

def biome_at(chunk, x, y, z):
    sy = y >> 4
    for s in chunk.get('sections', []):
        if s.get('Y') == sy:
            b = s.get('biomes')
            if not b: return None
            pal = b['palette']
            if len(pal) == 1: return pal[0]
            bits = max(1, math.ceil(math.log2(len(pal))))
            i = (((y >> 2) & 3) << 4) | (((z >> 2) & 3) << 2) | ((x >> 2) & 3)
            return pal[_unpack(b['data'], bits, i)]
    return None

def starts(chunk):
    st = chunk.get('structures', {}).get('starts', {})
    out = {}
    for k, v in st.items():
        if v.get('id', '') != 'INVALID':
            out[k] = v
    return out


# ---------------- random_spread candidates (Java LCG) ----------------
MASK = (1 << 48) - 1
class JRand:
    def __init__(self, seed): self.seed = (seed ^ 0x5DEECE66D) & MASK
    def next(self, bits):
        self.seed = (self.seed * 0x5DEECE66D + 0xB) & MASK
        r = self.seed >> (48 - bits)
        if r & (1 << (bits - 1)): r -= (1 << bits)
        return r
    def nextInt(self, bound):
        if bound & -bound == bound:
            return (bound * (self.next(31) & 0x7fffffff)) >> 31
        while True:
            bits = self.next(31) & 0x7fffffff
            val = bits % bound
            if bits - val + (bound - 1) < (1 << 31): return val

def _l(v):
    v &= 0xFFFFFFFFFFFFFFFF
    return v - (1 << 64) if v >= (1 << 63) else v

def candidate(seed, gx, gz, spacing=45, separation=25, salt=1685777):
    s = _l(gx * 341873128712 + gz * 132897987541 + seed + salt)
    r = JRand(s & 0xFFFFFFFFFFFFFFFF)
    k = spacing - separation
    return gx * spacing + r.nextInt(k), gz * spacing + r.nextInt(k)

def parse_locate(reply):
    m = re.search(r'\[(-?\d+), (~|-?\d+), (-?\d+)\] \((\d+) blocks? away\)', reply)
    if not m: return None
    y = None if m.group(2) == '~' else int(m.group(2))
    return int(m.group(1)), y, int(m.group(3)), int(m.group(4))
