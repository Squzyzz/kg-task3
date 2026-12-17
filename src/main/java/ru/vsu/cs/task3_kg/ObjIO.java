package ru.vsu.cs.task3_kg;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

class ObjParseException extends RuntimeException {
    public ObjParseException(String message) {
        super(message);
    }
}

public class ObjIO {

    public Model read(Path path) throws IOException {
        return parse(Files.readAllLines(path));
    }

    public Model parse(List<String> lines) {
        List<Vector3f> vertices = new ArrayList<>();
        List<Vector2f> textureVertices = new ArrayList<>();
        List<Vector3f> normals = new ArrayList<>();
        List<Polygon> polygons = new ArrayList<>();

        int lineIndex = 0;
        for (String rawLine : lines) {
            lineIndex++;
            String line = rawLine.trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }

            String[] parts = line.split("\\s+");
            switch (parts[0]) {
                case "v" -> vertices.add(parseVector3(parts, lineIndex));
                case "vt" -> textureVertices.add(parseVector2(parts, lineIndex));
                case "vn" -> normals.add(parseVector3(parts, lineIndex));
                case "f" -> polygons.add(parseFace(parts, vertices.size(), textureVertices.size(), normals.size(), lineIndex));
                default -> {
                }
            }
        }

        return new Model(vertices, textureVertices, normals, polygons);
    }

    public void write(Model model, Path path) throws IOException {
        Files.write(path, toLines(model));
    }

    public List<String> toLines(Model model) {
        List<String> out = new ArrayList<>();

        for (Vector3f v : model.getVertices()) {
            out.add("v " + v.x() + " " + v.y() + " " + v.z());
        }
        for (Vector2f vt : model.getTextureVertices()) {
            out.add("vt " + vt.x() + " " + vt.y());
        }
        for (Vector3f vn : model.getNormals()) {
            out.add("vn " + vn.x() + " " + vn.y() + " " + vn.z());
        }

        for (Polygon p : model.getPolygons()) {
            List<Integer> v = p.getVertexIndices();
            List<Integer> vt = p.getTextureVertexIndices();
            List<Integer> vn = p.getNormalIndices();
            boolean hasVt = !vt.isEmpty();
            boolean hasVn = !vn.isEmpty();

            StringBuilder sb = new StringBuilder("f");
            for (int i = 0; i < v.size(); i++) {
                sb.append(' ').append(v.get(i) + 1);
                if (hasVt && hasVn) {
                    sb.append('/').append(vt.get(i) + 1).append('/').append(vn.get(i) + 1);
                } else if (hasVt) {
                    sb.append('/').append(vt.get(i) + 1);
                } else if (hasVn) {
                    sb.append("//").append(vn.get(i) + 1);
                }
            }
            out.add(sb.toString());
        }

        return out;
    }

    private Vector3f parseVector3(String[] parts, int lineIndex) {
        if (parts.length < 4) {
            throw new ObjParseException("Недостаточно координат в строке " + lineIndex);
        }
        try {
            return new Vector3f(
                    Float.parseFloat(parts[1]),
                    Float.parseFloat(parts[2]),
                    Float.parseFloat(parts[3])
            );
        } catch (NumberFormatException e) {
            throw new ObjParseException("Некорректное число в строке " + lineIndex);
        }
    }

    private Vector2f parseVector2(String[] parts, int lineIndex) {
        if (parts.length < 3) {
            throw new ObjParseException("Недостаточно текстурных координат в строке " + lineIndex);
        }
        try {
            return new Vector2f(
                    Float.parseFloat(parts[1]),
                    Float.parseFloat(parts[2])
            );
        } catch (NumberFormatException e) {
            throw new ObjParseException("Некорректное число в строке " + lineIndex);
        }
    }

    private Polygon parseFace(String[] parts, int vCount, int vtCount, int vnCount, int lineIndex) {
        if (parts.length - 1 < 3) {
            throw new ObjParseException("В полигоне меньше 3 вершин в строке " + lineIndex);
        }

        List<Integer> vIndices = new ArrayList<>();
        List<Integer> vtIndices = new ArrayList<>();
        List<Integer> vnIndices = new ArrayList<>();

        for (int i = 1; i < parts.length; i++) {
            String[] tokens = parts[i].split("/", -1);
            if (tokens.length > 3 || tokens[0].isEmpty()) {
                throw new ObjParseException("Некорректный формат полигона в строке " + lineIndex);
            }
            vIndices.add(resolveIndex(tokens[0], vCount, lineIndex));
            if (tokens.length >= 2 && !tokens[1].isEmpty()) {
                vtIndices.add(resolveIndex(tokens[1], vtCount, lineIndex));
            }
            if (tokens.length == 3 && !tokens[2].isEmpty()) {
                vnIndices.add(resolveIndex(tokens[2], vnCount, lineIndex));
            }
        }

        if (!vtIndices.isEmpty() && vtIndices.size() != vIndices.size()) {
            throw new ObjParseException("Несогласованные текстурные индексы в строке " + lineIndex);
        }
        if (!vnIndices.isEmpty() && vnIndices.size() != vIndices.size()) {
            throw new ObjParseException("Несогласованные индексы нормалей в строке " + lineIndex);
        }

        return new Polygon(vIndices, vtIndices, vnIndices);
    }

    private int resolveIndex(String raw, int size, int lineIndex) {
        try {
            int parsed = Integer.parseInt(raw);
            int index = parsed < 0 ? size + parsed : parsed - 1;
            if (index < 0 || index >= size) {
                throw new ObjParseException("Индекс вне диапазона в строке " + lineIndex);
            }
            return index;
        } catch (NumberFormatException e) {
            throw new ObjParseException("Некорректный индекс в строке " + lineIndex);
        }
    }
}