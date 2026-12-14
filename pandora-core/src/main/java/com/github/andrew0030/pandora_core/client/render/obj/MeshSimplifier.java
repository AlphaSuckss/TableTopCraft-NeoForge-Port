package com.github.andrew0030.pandora_core.client.render.obj;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.world.phys.Vec2;
import org.joml.Vector3f;

import java.util.PriorityQueue;

/**
 * Port addition: makes lower detail copies of an {@link ObjModel} for distance LODs. Quadric error edge collapse
 * (Garland and Heckbert), with outline edges held in place, collapses that would flip or squash a face refused, and
 * normals rebuilt per face corner so sharp edges stay sharp. Texture coordinates are not kept: every vertex gets (0, 0),
 * which suits models drawn with a flat colour.
 */
public final class MeshSimplifier {
	private static final double BOUNDARY_WEIGHT = 20.0;
	private static final double MIN_FLIP_DOT = 0.25;
	private static final float CREASE_COS = (float) Math.cos(Math.toRadians(40));

	private MeshSimplifier() {
	}

	/**
	 * @param ratio        the share of the triangles to keep, 0 to 1
	 * @param minTriangles never simplify below this many triangles
	 * @return the simplified model, or the model itself if it is already small enough or can't be simplified
	 */
	public static ObjModel simplify(ObjModel model, float ratio, int minTriangles) {
		int target = Math.max(minTriangles, Math.round(model.faces().length * ratio));
		if (target >= model.faces().length) return model;
		return new Work(model).run(target);
	}

	private static final class Work {
		final double[] pos;      // x, y, z per vertex
		final double[] quadric;  // 10 per vertex: a2 ab ac ad b2 bc bd c2 cd d2
		final int[] tris;        // 3 per triangle
		final boolean[] deadTri;
		final boolean[] deadVert;
		final int[] version;
		final IntArrayList[] adj; // triangles around each vertex
		int aliveTris;

		Work(ObjModel model) {
			// Weld corners that share a position, so the mesh is connected across normal and UV seams.
			java.util.HashMap<PosKey, Integer> ids = new java.util.HashMap<>();
			Vector3f[] v = model.v();
			int[] remap = new int[v.length];
			double[] p = new double[v.length * 3];
			int n = 0;
			for (int i = 0; i < v.length; i++) {
				PosKey key = key(v[i]);
				int id = ids.getOrDefault(key, -1);
				if (id < 0) {
					id = n++;
					ids.put(key, id);
					p[id * 3] = v[i].x();
					p[id * 3 + 1] = v[i].y();
					p[id * 3 + 2] = v[i].z();
				}
				remap[i] = id;
			}
			pos = java.util.Arrays.copyOf(p, n * 3);

			ObjModel.Face[] faces = model.faces();
			int[] t = new int[faces.length * 3];
			int m = 0;
			for (ObjModel.Face f : faces) {
				int a = remap[f.v1() - 1], b = remap[f.v2() - 1], c = remap[f.v3() - 1];
				if (a == b || b == c || a == c) continue;
				t[m * 3] = a;
				t[m * 3 + 1] = b;
				t[m * 3 + 2] = c;
				m++;
			}
			tris = java.util.Arrays.copyOf(t, m * 3);
			aliveTris = m;
			deadTri = new boolean[m];
			deadVert = new boolean[n];
			version = new int[n];
			adj = new IntArrayList[n];
			for (int i = 0; i < n; i++) adj[i] = new IntArrayList(6);
			for (int i = 0; i < m; i++) for (int k = 0; k < 3; k++) adj[tris[i * 3 + k]].add(i);

			quadric = new double[n * 10];
			double[] nrm = new double[3];
			for (int i = 0; i < m; i++) {
				double area = faceNormal(tris[i * 3], tris[i * 3 + 1], tris[i * 3 + 2], -1, 0, 0, 0, nrm);
				if (area <= 1e-12) continue;
				int a = tris[i * 3];
				double d = -(nrm[0] * pos[a * 3] + nrm[1] * pos[a * 3 + 1] + nrm[2] * pos[a * 3 + 2]);
				for (int k = 0; k < 3; k++) addPlane(tris[i * 3 + k], nrm[0], nrm[1], nrm[2], d, area);
			}

			// Edges with one triangle are outline edges: a plane through each, standing on its triangle, keeps it in place.
			Long2IntOpenHashMap edgeUse = new Long2IntOpenHashMap();
			for (int i = 0; i < m; i++)
				for (int k = 0; k < 3; k++)
					edgeUse.addTo(edgeKey(tris[i * 3 + k], tris[i * 3 + (k + 1) % 3]), 1);
			for (int i = 0; i < m; i++) {
				double area = faceNormal(tris[i * 3], tris[i * 3 + 1], tris[i * 3 + 2], -1, 0, 0, 0, nrm);
				if (area <= 1e-12) continue;
				for (int k = 0; k < 3; k++) {
					int a = tris[i * 3 + k], b = tris[i * 3 + (k + 1) % 3];
					if (edgeUse.get(edgeKey(a, b)) != 1) continue;
					double ex = pos[b * 3] - pos[a * 3], ey = pos[b * 3 + 1] - pos[a * 3 + 1], ez = pos[b * 3 + 2] - pos[a * 3 + 2];
					double px = ey * nrm[2] - ez * nrm[1], py = ez * nrm[0] - ex * nrm[2], pz = ex * nrm[1] - ey * nrm[0];
					double len = Math.sqrt(px * px + py * py + pz * pz);
					if (len <= 1e-12) continue;
					px /= len;
					py /= len;
					pz /= len;
					double d = -(px * pos[a * 3] + py * pos[a * 3 + 1] + pz * pos[a * 3 + 2]);
					double w = BOUNDARY_WEIGHT * (ex * ex + ey * ey + ez * ez);
					addPlane(a, px, py, pz, d, w);
					addPlane(b, px, py, pz, d, w);
				}
			}
		}

		ObjModel run(int target) {
			PriorityQueue<Edge> queue = new PriorityQueue<>();
			int m = tris.length / 3;
			// Every edge once, whatever direction its triangles wind it in (open and badly wound meshes included).
			LongOpenHashSet queued = new LongOpenHashSet();
			for (int i = 0; i < m; i++)
				for (int k = 0; k < 3; k++) {
					int a = tris[i * 3 + k], b = tris[i * 3 + (k + 1) % 3];
					if (a != b && queued.add(edgeKey(a, b))) queue.add(a < b ? edge(a, b) : edge(b, a));
				}

			while (aliveTris > target && !queue.isEmpty()) {
				Edge e = queue.poll();
				if (deadVert[e.a] || deadVert[e.b] || version[e.a] != e.va || version[e.b] != e.vb) continue;
				if (!collapse(e)) continue;
				IntOpenHashSet around = new IntOpenHashSet();
				for (int ti : adj[e.a]) if (!deadTri[ti]) for (int k = 0; k < 3; k++) around.add(tris[ti * 3 + k]);
				around.remove(e.a);
				for (int o : around) queue.add(o < e.a ? edge(o, e.a) : edge(e.a, o));
			}
			return build();
		}

		boolean collapse(Edge e) {
			int a = e.a, b = e.b;
			// Link condition: the vertices next to both ends must be exactly the far corners of the shared triangles,
			// otherwise the collapse pinches the surface.
			IntOpenHashSet na = new IntOpenHashSet(), nb = new IntOpenHashSet();
			int shared = 0;
			for (int ti : adj[a]) {
				if (deadTri[ti]) continue;
				boolean hasB = false;
				for (int k = 0; k < 3; k++) {
					int x = tris[ti * 3 + k];
					na.add(x);
					if (x == b) hasB = true;
				}
				if (hasB) shared++;
			}
			for (int ti : adj[b]) if (!deadTri[ti]) for (int k = 0; k < 3; k++) nb.add(tris[ti * 3 + k]);
			na.remove(a);
			na.remove(b);
			nb.remove(a);
			nb.remove(b);
			int common = 0;
			for (int x : na) if (nb.contains(x)) common++;
			if (common != shared) return false;
			// An inner edge between two outline vertices would join two parts of the outline into a bow-tie vertex.
			if (shared >= 2 && isBoundary(a) && isBoundary(b)) return false;
			// Two triangles that would become the same triangle (for example two faces of a tetrahedron) make a
			// two-sided sliver; the vertex test above does not see them.
			LongOpenHashSet farEdges = new LongOpenHashSet();
			for (int ti : adj[a]) {
				if (deadTri[ti]) continue;
				long far = farEdge(ti, a, b);
				if (far != -1) farEdges.add(far);
			}
			for (int ti : adj[b]) {
				if (deadTri[ti]) continue;
				long far = farEdge(ti, b, a);
				if (far != -1 && farEdges.contains(far)) return false;
			}

			double[] before = new double[3], after = new double[3];
			for (int end = 0; end < 2; end++) {
				int moving = end == 0 ? a : b;
				int other = end == 0 ? b : a;
				for (int ti : adj[moving]) {
					if (deadTri[ti]) continue;
					int t0 = tris[ti * 3], t1 = tris[ti * 3 + 1], t2 = tris[ti * 3 + 2];
					if (t0 == other || t1 == other || t2 == other) continue;
					double oldArea = faceNormal(t0, t1, t2, -1, 0, 0, 0, before);
					double newArea = faceNormal(t0, t1, t2, moving, e.x, e.y, e.z, after);
					if (newArea <= oldArea * 1e-3 || newArea <= 1e-12) return false;
					if (oldArea > 1e-12 && before[0] * after[0] + before[1] * after[1] + before[2] * after[2] < MIN_FLIP_DOT)
						return false;
				}
			}

			for (int ti : adj[a]) {
				if (deadTri[ti]) continue;
				int t0 = tris[ti * 3], t1 = tris[ti * 3 + 1], t2 = tris[ti * 3 + 2];
				if (t0 == b || t1 == b || t2 == b) {
					deadTri[ti] = true;
					aliveTris--;
				}
			}
			for (int ti : adj[b]) {
				if (deadTri[ti]) continue;
				for (int k = 0; k < 3; k++) if (tris[ti * 3 + k] == b) tris[ti * 3 + k] = a;
				adj[a].add(ti);
			}
			IntArrayList kept = new IntArrayList(adj[a].size());
			IntOpenHashSet seen = new IntOpenHashSet();
			for (int ti : adj[a]) if (!deadTri[ti] && seen.add(ti)) kept.add(ti);
			adj[a] = kept;
			adj[b] = new IntArrayList(0);
			pos[a * 3] = e.x;
			pos[a * 3 + 1] = e.y;
			pos[a * 3 + 2] = e.z;
			for (int i = 0; i < 10; i++) quadric[a * 10 + i] += quadric[b * 10 + i];
			deadVert[b] = true;
			version[a]++;
			return true;
		}

		Edge edge(int a, int b) {
			double[] q = new double[10];
			for (int i = 0; i < 10; i++) q[i] = quadric[a * 10 + i] + quadric[b * 10 + i];
			double ax = pos[a * 3], ay = pos[a * 3 + 1], az = pos[a * 3 + 2];
			double bx = pos[b * 3], by = pos[b * 3 + 1], bz = pos[b * 3 + 2];
			double mx = (ax + bx) / 2, my = (ay + by) / 2, mz = (az + bz) / 2;

			double bestX = mx, bestY = my, bestZ = mz, best = error(q, mx, my, mz);
			double ea = error(q, ax, ay, az);
			if (ea < best) { best = ea; bestX = ax; bestY = ay; bestZ = az; }
			double eb = error(q, bx, by, bz);
			if (eb < best) { best = eb; bestX = bx; bestY = by; bestZ = bz; }

			// The point of least error, if the quadric is solvable and the point stays near the edge.
			double a11 = q[0], a12 = q[1], a13 = q[2], a22 = q[4], a23 = q[5], a33 = q[7];
			double det = a11 * (a22 * a33 - a23 * a23) - a12 * (a12 * a33 - a23 * a13) + a13 * (a12 * a23 - a22 * a13);
			if (Math.abs(det) > 1e-12) {
				double r1 = -q[3], r2 = -q[6], r3 = -q[8];
				double x = (r1 * (a22 * a33 - a23 * a23) - a12 * (r2 * a33 - a23 * r3) + a13 * (r2 * a23 - a22 * r3)) / det;
				double y = (a11 * (r2 * a33 - a23 * r3) - r1 * (a12 * a33 - a23 * a13) + a13 * (a12 * r3 - r2 * a13)) / det;
				double z = (a11 * (a22 * r3 - r2 * a23) - a12 * (a12 * r3 - r2 * a13) + r1 * (a12 * a23 - a22 * a13)) / det;
				double lenSq = (bx - ax) * (bx - ax) + (by - ay) * (by - ay) + (bz - az) * (bz - az);
				double offSq = (x - mx) * (x - mx) + (y - my) * (y - my) + (z - mz) * (z - mz);
				if (offSq <= lenSq) {
					double eo = error(q, x, y, z);
					if (eo < best) { best = eo; bestX = x; bestY = y; bestZ = z; }
				}
			}
			return new Edge(a, b, version[a], version[b], Math.max(0, best), bestX, bestY, bestZ);
		}

		ObjModel build() {
			int n = deadVert.length;
			int[] out = new int[n];
			java.util.Arrays.fill(out, -1);
			int vc = 0;
			int m = tris.length / 3;
			for (int i = 0; i < m; i++) {
				if (deadTri[i]) continue;
				for (int k = 0; k < 3; k++) {
					int x = tris[i * 3 + k];
					if (out[x] < 0) out[x] = vc++;
				}
			}
			Vector3f[] v = new Vector3f[vc];
			for (int i = 0; i < n; i++)
				if (out[i] >= 0) v[out[i]] = new Vector3f((float) pos[i * 3], (float) pos[i * 3 + 1], (float) pos[i * 3 + 2]);

			// Face normals, then per-corner normals averaged over the neighbouring faces that meet at a shallow angle.
			float[] fn = new float[m * 3];
			float[] fa = new float[m];
			double[] nrm = new double[3];
			for (int i = 0; i < m; i++) {
				if (deadTri[i]) continue;
				fa[i] = (float) faceNormal(tris[i * 3], tris[i * 3 + 1], tris[i * 3 + 2], -1, 0, 0, 0, nrm);
				fn[i * 3] = (float) nrm[0];
				fn[i * 3 + 1] = (float) nrm[1];
				fn[i * 3 + 2] = (float) nrm[2];
			}
			java.util.List<Vector3f> normals = new java.util.ArrayList<>();
			java.util.List<ObjModel.Face> faces = new java.util.ArrayList<>();
			int[] corner = new int[3];
			for (int i = 0; i < m; i++) {
				if (deadTri[i]) continue;
				for (int k = 0; k < 3; k++) {
					int x = tris[i * 3 + k];
					float sx = 0, sy = 0, sz = 0;
					for (int ti : adj[x]) {
						if (deadTri[ti]) continue;
						float dot = fn[ti * 3] * fn[i * 3] + fn[ti * 3 + 1] * fn[i * 3 + 1] + fn[ti * 3 + 2] * fn[i * 3 + 2];
						if (ti != i && dot < CREASE_COS) continue;
						sx += fn[ti * 3] * fa[ti];
						sy += fn[ti * 3 + 1] * fa[ti];
						sz += fn[ti * 3 + 2] * fa[ti];
					}
					Vector3f nv = new Vector3f(sx, sy, sz);
					if (nv.lengthSquared() < 1e-20f) nv.set(fn[i * 3], fn[i * 3 + 1], fn[i * 3 + 2]);
					else nv.normalize();
					normals.add(nv);
					corner[k] = normals.size();
				}
				faces.add(new ObjModel.Face(
						out[tris[i * 3]] + 1, 1, corner[0],
						out[tris[i * 3 + 1]] + 1, 1, corner[1],
						out[tris[i * 3 + 2]] + 1, 1, corner[2]
				));
			}
			return new ObjModel(v, new Vec2[]{new Vec2(0, 0)}, normals.toArray(new Vector3f[0]), faces.toArray(new ObjModel.Face[0]));
		}

		/** Unit normal into {@code out}, returns the area. {@code moved} (if not -1) is read at (x, y, z) instead. */
		double faceNormal(int i0, int i1, int i2, int moved, double x, double y, double z, double[] out) {
			double x0 = i0 == moved ? x : pos[i0 * 3], y0 = i0 == moved ? y : pos[i0 * 3 + 1], z0 = i0 == moved ? z : pos[i0 * 3 + 2];
			double x1 = i1 == moved ? x : pos[i1 * 3], y1 = i1 == moved ? y : pos[i1 * 3 + 1], z1 = i1 == moved ? z : pos[i1 * 3 + 2];
			double x2 = i2 == moved ? x : pos[i2 * 3], y2 = i2 == moved ? y : pos[i2 * 3 + 1], z2 = i2 == moved ? z : pos[i2 * 3 + 2];
			double ux = x1 - x0, uy = y1 - y0, uz = z1 - z0, vx = x2 - x0, vy = y2 - y0, vz = z2 - z0;
			double nx = uy * vz - uz * vy, ny = uz * vx - ux * vz, nz = ux * vy - uy * vx;
			double len = Math.sqrt(nx * nx + ny * ny + nz * nz);
			if (len > 0) {
				out[0] = nx / len;
				out[1] = ny / len;
				out[2] = nz / len;
			} else {
				out[0] = out[1] = out[2] = 0;
			}
			return len / 2;
		}

		void addPlane(int vtx, double a, double b, double c, double d, double w) {
			int o = vtx * 10;
			quadric[o] += w * a * a;
			quadric[o + 1] += w * a * b;
			quadric[o + 2] += w * a * c;
			quadric[o + 3] += w * a * d;
			quadric[o + 4] += w * b * b;
			quadric[o + 5] += w * b * c;
			quadric[o + 6] += w * b * d;
			quadric[o + 7] += w * c * c;
			quadric[o + 8] += w * c * d;
			quadric[o + 9] += w * d * d;
		}

		static double error(double[] q, double x, double y, double z) {
			return q[0] * x * x + 2 * q[1] * x * y + 2 * q[2] * x * z + 2 * q[3] * x
					+ q[4] * y * y + 2 * q[5] * y * z + 2 * q[6] * y
					+ q[7] * z * z + 2 * q[8] * z + q[9];
		}

		/** Positions quantized to 1e-5 units (a packed long key wrapped for coordinates past about 10 units). */
		static PosKey key(Vector3f v) {
			return new PosKey(Math.round(v.x() * 1e5), Math.round(v.y() * 1e5), Math.round(v.z() * 1e5));
		}

		/** The edge of the triangle opposite {@code v}, or -1 if the triangle also has {@code skip}. */
		long farEdge(int ti, int v, int skip) {
			int x = -1, y = -1;
			for (int k = 0; k < 3; k++) {
				int c = tris[ti * 3 + k];
				if (c == skip) return -1;
				if (c == v) continue;
				if (x < 0) x = c;
				else y = c;
			}
			return y < 0 ? -1 : edgeKey(x, y);
		}

		/** Whether a vertex lies on an open edge (an edge only one live triangle uses). */
		boolean isBoundary(int v) {
			Int2IntOpenHashMap uses = new Int2IntOpenHashMap();
			for (int ti : adj[v]) {
				if (deadTri[ti]) continue;
				for (int k = 0; k < 3; k++) {
					int c = tris[ti * 3 + k];
					if (c != v) uses.addTo(c, 1);
				}
			}
			for (int count : uses.values()) if (count == 1) return true;
			return false;
		}

		static long edgeKey(int a, int b) {
			return a < b ? ((long) a << 32) | b : ((long) b << 32) | a;
		}
	}

	private record PosKey(long x, long y, long z) {
	}

	private record Edge(int a, int b, int va, int vb, double cost, double x, double y, double z) implements Comparable<Edge> {
		@Override
		public int compareTo(Edge o) {
			return Double.compare(cost, o.cost);
		}
	}
}
