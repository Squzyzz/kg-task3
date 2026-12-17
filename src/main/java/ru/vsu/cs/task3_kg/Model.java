package ru.vsu.cs.task3_kg;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

record Vector2f(float x, float y) {}

record Vector3f(float x, float y, float z) {}

class TriangulationException extends RuntimeException {
    public TriangulationException(String message) {
        super(message);
    }
}

class Polygon {
    private final List<Integer> vertexIndices;
    private final List<Integer> textureVertexIndices;
    private final List<Integer> normalIndices;

    public Polygon(List<Integer> vertexIndices,
                   List<Integer> textureVertexIndices,
                   List<Integer> normalIndices) {
        Objects.requireNonNull(vertexIndices);
        Objects.requireNonNull(textureVertexIndices);
        Objects.requireNonNull(normalIndices);
        if (vertexIndices.size() < 3) {
            throw new IllegalArgumentException("Полигон должен содержать минимум 3 вершины");
        }
        if (!textureVertexIndices.isEmpty() && textureVertexIndices.size() != vertexIndices.size()) {
            throw new IllegalArgumentException("Количество текстурных индексов должно совпадать с вершинами");
        }
        if (!normalIndices.isEmpty() && normalIndices.size() != vertexIndices.size()) {
            throw new IllegalArgumentException("Количество индексов нормалей должно совпадать с вершинами");
        }
        this.vertexIndices = List.copyOf(vertexIndices);
        this.textureVertexIndices = List.copyOf(textureVertexIndices);
        this.normalIndices = List.copyOf(normalIndices);
    }

    public Polygon(List<Integer> vertexIndices) {
        this(vertexIndices, List.of(), List.of());
    }

    public List<Integer> getVertexIndices() {
        return vertexIndices;
    }

    public List<Integer> getTextureVertexIndices() {
        return textureVertexIndices;
    }

    public List<Integer> getNormalIndices() {
        return normalIndices;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Polygon polygon = (Polygon) o;
        return Objects.equals(vertexIndices, polygon.vertexIndices)
                && Objects.equals(textureVertexIndices, polygon.textureVertexIndices)
                && Objects.equals(normalIndices, polygon.normalIndices);
    }

    @Override
    public int hashCode() {
        return Objects.hash(vertexIndices, textureVertexIndices, normalIndices);
    }
}

public class Model {
    protected final List<Vector3f> vertices;
    protected final List<Vector2f> textureVertices;
    protected final List<Vector3f> normals;
    protected final List<Polygon> polygons;

    public Model(List<Vector3f> vertices,
                 List<Vector2f> textureVertices,
                 List<Vector3f> normals,
                 List<Polygon> polygons) {
        this.vertices = new ArrayList<>(Objects.requireNonNull(vertices));
        this.textureVertices = new ArrayList<>(Objects.requireNonNull(textureVertices));
        this.normals = new ArrayList<>(Objects.requireNonNull(normals));
        this.polygons = new ArrayList<>(Objects.requireNonNull(polygons));
    }

    public List<Vector3f> getVertices() {
        return Collections.unmodifiableList(vertices);
    }

    public List<Vector2f> getTextureVertices() {
        return Collections.unmodifiableList(textureVertices);
    }

    public List<Vector3f> getNormals() {
        return Collections.unmodifiableList(normals);
    }

    public List<Polygon> getPolygons() {
        return Collections.unmodifiableList(polygons);
    }

    public int getPolygonCount() {
        return polygons.size();
    }
}

class TriangulatedModel extends Model {
    public TriangulatedModel(List<Vector3f> vertices,
                             List<Vector2f> textureVertices,
                             List<Vector3f> normals,
                             List<Polygon> polygons) {
        super(vertices, textureVertices, normals, polygons);
        for (Polygon polygon : this.polygons) {
            if (polygon.getVertexIndices().size() != 3) {
                throw new TriangulationException(
                        "TriangulatedModel может содержать только треугольники, получено вершин: "
                                + polygon.getVertexIndices().size());
            }
        }
    }
}