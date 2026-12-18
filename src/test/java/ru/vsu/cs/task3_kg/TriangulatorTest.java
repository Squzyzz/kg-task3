package ru.vsu.cs.task3_kg;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TriangulatorTest {

    @Test
    void triangleRemainsSingleTriangle() {
        Model model = new Model(
                List.of(new Vector3f(0, 0, 0), new Vector3f(1, 0, 0), new Vector3f(0, 1, 0)),
                List.of(),
                List.of(),
                List.of(new Polygon(List.of(0, 1, 2)))
        );

        TriangulatedModel result = new Triangulator().triangulate(model);

        assertEquals(1, result.getPolygonCount());
        assertEquals(List.of(0, 1, 2), result.getPolygons().get(0).getVertexIndices());
    }

    @Test
    void quadSplitsIntoTwoTrianglesPreservingTexturesAndNormals() {
        Polygon quad = new Polygon(
                List.of(0, 1, 2, 3),
                List.of(10, 11, 12, 13),
                List.of(20, 21, 22, 23)
        );
        Model model = new Model(List.of(), List.of(), List.of(), List.of(quad));

        TriangulatedModel result = new Triangulator().triangulate(model);

        assertEquals(2, result.getPolygonCount());
        assertEquals(new Polygon(List.of(0, 1, 2), List.of(10, 11, 12), List.of(20, 21, 22)),
                result.getPolygons().get(0));
        assertEquals(new Polygon(List.of(0, 2, 3), List.of(10, 12, 13), List.of(20, 22, 23)),
                result.getPolygons().get(1));
    }

    @Test
    void nGonSplitsIntoNMinusTwoTriangles() {
        Polygon hexagon = new Polygon(List.of(0, 1, 2, 3, 4, 5));
        Model model = new Model(List.of(), List.of(), List.of(), List.of(hexagon));

        TriangulatedModel result = new Triangulator().triangulate(model);

        assertEquals(4, result.getPolygonCount());
        assertEquals(List.of(0, 1, 2), result.getPolygons().get(0).getVertexIndices());
        assertEquals(List.of(0, 2, 3), result.getPolygons().get(1).getVertexIndices());
        assertEquals(List.of(0, 3, 4), result.getPolygons().get(2).getVertexIndices());
        assertEquals(List.of(0, 4, 5), result.getPolygons().get(3).getVertexIndices());
    }

    @Test
    void emptyModelRemainsEmpty() {
        Model empty = new Model(List.of(), List.of(), List.of(), List.of());
        TriangulatedModel result = new Triangulator().triangulate(empty);
        assertEquals(0, result.getPolygonCount());
    }

    @Test
    void triangulatedModelRejectsNonTrianglePolygon() {
        Polygon quad = new Polygon(List.of(0, 1, 2, 3));
        assertThrows(TriangulationException.class, () ->
                new TriangulatedModel(List.of(), List.of(), List.of(), List.of(quad)));
    }

    @Test
    void objRoundTripTriangulatesQuadAndSupportsNegativeIndices() {
        List<String> objLines = List.of(
                "v 0 0 0",
                "v 1 0 0",
                "v 1 1 0",
                "v 0 1 0",
                "vn 0 0 1",
                "f -4//-1 -3//-1 -2//-1 -1//-1"
        );

        ObjIO objIO = new ObjIO();
        Model parsed = objIO.parse(objLines);
        TriangulatedModel triangulated = new Triangulator().triangulate(parsed);
        List<String> written = objIO.toLines(triangulated);

        assertEquals(2, triangulated.getPolygonCount());
        assertTrue(written.contains("f 1//1 2//1 3//1"));
        assertTrue(written.contains("f 1//1 3//1 4//1"));
    }

    @Test
    void objReaderThrowsOnInvalidFace() {
        List<String> badLines = List.of(
                "v 0 0 0",
                "v 1 0 0",
                "f 1 2"
        );
        assertThrows(ObjParseException.class, () -> new ObjIO().parse(badLines));
    }
}