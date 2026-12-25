package com.cgvsu.render_engine;

import com.cgvsu.math.Vector2f;
import com.cgvsu.math.Vector3f;
import com.cgvsu.model.Model;
import com.cgvsu.model.Polygon;

import java.util.ArrayList;
import java.util.List;

public class Triangulator {

    public static void triangulate(Model model) {
        if (model == null || model.polygons.isEmpty()) {
            return;
        }

        ArrayList<Polygon> triangulatedPolygons = new ArrayList<>();

        for (Polygon polygon : model.polygons) {
            ArrayList<Integer> vIndices = polygon.getVertexIndices();
            int n = vIndices.size();

            if (n < 3) {
                continue;
            }
            if (n == 3) {
                triangulatedPolygons.add(polygon);
                continue;
            }

            List<int[]> triangles = earClipTriangulate(model, vIndices);
            ArrayList<Integer> tIndices = polygon.getTextureVertexIndices();
            ArrayList<Integer> nIndices = polygon.getNormalIndices();

            boolean hasTex = tIndices.size() == n;
            boolean hasNorm = nIndices.size() == n;

            for (int[] tri : triangles) {
                Polygon triPoly = new Polygon();

                ArrayList<Integer> newV = new ArrayList<>(3);
                newV.add(vIndices.get(tri[0]));
                newV.add(vIndices.get(tri[1]));
                newV.add(vIndices.get(tri[2]));
                triPoly.setVertexIndices(newV);

                if (hasTex) {
                    ArrayList<Integer> newT = new ArrayList<>(3);
                    newT.add(tIndices.get(tri[0]));
                    newT.add(tIndices.get(tri[1]));
                    newT.add(tIndices.get(tri[2]));
                    triPoly.setTextureVertexIndices(newT);
                }

                if (hasNorm) {
                    ArrayList<Integer> newN = new ArrayList<>(3);
                    newN.add(nIndices.get(tri[0]));
                    newN.add(nIndices.get(tri[1]));
                    newN.add(nIndices.get(tri[2]));
                    triPoly.setNormalIndices(newN);
                }

                triangulatedPolygons.add(triPoly);
            }
        }

        model.polygons = triangulatedPolygons;
    }

    private static List<int[]> earClipTriangulate(Model model, ArrayList<Integer> vIndices) {
        int n = vIndices.size();
        Vector3f normal = computeNewellNormal(model, vIndices);
        if (normal.length() < 1e-6f) {
            return fanTriangulate(n);
        }
        normal = normal.normalize();

        Vector3f v0 = model.vertices.get(vIndices.get(0));
        Vector3f ref = Math.abs(normal.x) < 0.9f ? new Vector3f(1, 0, 0) : new Vector3f(0, 1, 0);
        Vector3f axisU = normal.cross(ref).normalize();
        Vector3f axisV = normal.cross(axisU).normalize();

        Vector2f[] points2D = new Vector2f[n];
        for (int i = 0; i < n; i++) {
            Vector3f diff = model.vertices.get(vIndices.get(i)).subtract(v0);
            points2D[i] = new Vector2f(diff.dot(axisU), diff.dot(axisV));
        }

        float signedArea = 0;
        for (int i = 0; i < n; i++) {
            Vector2f curr = points2D[i];
            Vector2f next = points2D[(i + 1) % n];
            signedArea += (curr.x * next.y - next.x * curr.y);
        }
        boolean ccw = signedArea >= 0;

        List<Integer> remaining = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            remaining.add(i);
        }

        List<int[]> result = new ArrayList<>(n - 2);
        int guard = 0;
        int maxIterations = n * n;

        while (remaining.size() > 3 && guard < maxIterations) {
            boolean earFound = false;
            int m = remaining.size();

            for (int i = 0; i < m; i++) {
                int prevIdx = remaining.get((i + m - 1) % m);
                int currIdx = remaining.get(i);
                int nextIdx = remaining.get((i + 1) % m);

                Vector2f a = points2D[prevIdx];
                Vector2f b = points2D[currIdx];
                Vector2f c = points2D[nextIdx];

                if (!isConvex(a, b, c, ccw)) {
                    continue;
                }

                boolean hasPointInside = false;
                for (int j = 0; j < m; j++) {
                    int checkIdx = remaining.get(j);
                    if (checkIdx == prevIdx || checkIdx == currIdx || checkIdx == nextIdx) {
                        continue;
                    }
                    if (pointInTriangle(points2D[checkIdx], a, b, c)) {
                        hasPointInside = true;
                        break;
                    }
                }

                if (!hasPointInside) {
                    result.add(new int[]{prevIdx, currIdx, nextIdx});
                    remaining.remove(i);
                    earFound = true;
                    break;
                }
            }

            if (!earFound) {
                return fanTriangulate(n);
            }
            guard++;
        }

        if (remaining.size() == 3) {
            result.add(new int[]{remaining.get(0), remaining.get(1), remaining.get(2)});
        }

        return result;
    }

    private static List<int[]> fanTriangulate(int n) {
        List<int[]> triangles = new ArrayList<>(n - 2);
        for (int i = 1; i < n - 1; i++) {
            triangles.add(new int[]{0, i, i + 1});
        }
        return triangles;
    }

    private static Vector3f computeNewellNormal(Model model, ArrayList<Integer> vIndices) {
        float nx = 0, ny = 0, nz = 0;
        int n = vIndices.size();
        for (int i = 0; i < n; i++) {
            Vector3f curr = model.vertices.get(vIndices.get(i));
            Vector3f next = model.vertices.get(vIndices.get((i + 1) % n));
            nx += (curr.y - next.y) * (curr.z + next.z);
            ny += (curr.z - next.z) * (curr.x + next.x);
            nz += (curr.x - next.x) * (curr.y + next.y);
        }
        return new Vector3f(nx, ny, nz);
    }

    private static boolean isConvex(Vector2f a, Vector2f b, Vector2f c, boolean ccw) {
        float cross = (b.x - a.x) * (c.y - a.y) - (b.y - a.y) * (c.x - a.x);
        return ccw ? cross > 1e-6f : cross < -1e-6f;
    }

    private static boolean pointInTriangle(Vector2f p, Vector2f a, Vector2f b, Vector2f c) {
        float d1 = sign(p, a, b);
        float d2 = sign(p, b, c);
        float d3 = sign(p, c, a);

        boolean hasNeg = (d1 < -1e-6f) || (d2 < -1e-6f) || (d3 < -1e-6f);
        boolean hasPos = (d1 > 1e-6f) || (d2 > 1e-6f) || (d3 > 1e-6f);

        return !(hasNeg && hasPos);
    }

    private static float sign(Vector2f p1, Vector2f p2, Vector2f p3) {
        return (p1.x - p3.x) * (p2.y - p3.y) - (p2.x - p3.x) * (p1.y - p3.y);
    }
}

