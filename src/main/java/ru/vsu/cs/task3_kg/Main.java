package ru.vsu.cs.task3_kg;

import java.nio.file.Path;

public class Main {
    public static void main(String[] args) throws Exception {
        if (args.length < 2) {
            System.out.println("Usage: Main input.obj output.obj");
            return;
        }

        Path input = Path.of(args[0]);
        Path output = Path.of(args[1]);

        ObjIO objIO = new ObjIO();
        Model original = objIO.read(input);
        TriangulatedModel triangulated = new Triangulator().triangulate(original);
        objIO.write(triangulated, output);

        System.out.println("Polygons before: " + original.getPolygonCount());
        System.out.println("Triangles after: " + triangulated.getPolygonCount());
    }
}