package ru.vsu.cs.task3_kg;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Triangulator {

    public TriangulatedModel triangulate(Model model) {
        Objects.requireNonNull(model, "Модель не может быть null");

        List<Polygon> resultPolygons = new ArrayList<>();
        for (Polygon polygon : model.getPolygons()) {
            List<Integer> v = polygon.getVertexIndices();
            List<Integer> vt = polygon.getTextureVertexIndices();
            List<Integer> vn = polygon.getNormalIndices();

            for (int i = 1; i < v.size() - 1; i++) {
                List<Integer> triV = List.of(v.get(0), v.get(i), v.get(i + 1));
                List<Integer> triVt = vt.isEmpty()
                        ? List.of()
                        : List.of(vt.get(0), vt.get(i), vt.get(i + 1));
                List<Integer> triVn = vn.isEmpty()
                        ? List.of()
                        : List.of(vn.get(0), vn.get(i), vn.get(i + 1));

                resultPolygons.add(new Polygon(triV, triVt, triVn));
            }
        }

        return new TriangulatedModel(
                model.getVertices(),
                model.getTextureVertices(),
                model.getNormals(),
                resultPolygons
        );
    }
}