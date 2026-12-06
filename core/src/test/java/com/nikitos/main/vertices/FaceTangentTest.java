package com.nikitos.main.vertices;

import com.nikitos.maths.PVector;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FaceTangentTest {
    @Test
    void degenerateTextureCoordinatesProduceFiniteOrthogonalBasis() {
        Face face = new Face(
                new PVector[]{new PVector(0, 0, 0), new PVector(1, 0, 0), new PVector(0, 1, 0)},
                new PVector[]{new PVector(0, 0), new PVector(0, 0), new PVector(0, 0)},
                new PVector[]{new PVector(0, 0, 1), new PVector(0, 0, 1), new PVector(0, 0, 1)});

        assertTrue(Float.isFinite(face.tangent.x) && Float.isFinite(face.tangent.y) && Float.isFinite(face.tangent.z));
        assertTrue(Float.isFinite(face.bitangent.x) && Float.isFinite(face.bitangent.y) && Float.isFinite(face.bitangent.z));
        assertEquals(1f, face.tangent.length(), 1e-6f);
        assertEquals(1f, face.bitangent.length(), 1e-6f);
        assertEquals(0f, face.tangent.z, 1e-6f);
        assertEquals(0f, face.bitangent.z, 1e-6f);
        assertEquals(0f, face.tangent.x * face.bitangent.x + face.tangent.y * face.bitangent.y, 1e-6f);
    }

    @Test
    void ordinaryTextureCoordinatesFollowTriangleAxes() {
        Face face = new Face(
                new PVector[]{new PVector(0, 0, 0), new PVector(1, 0, 0), new PVector(0, 1, 0)},
                new PVector[]{new PVector(0, 0), new PVector(1, 0), new PVector(0, 1)},
                new PVector[]{new PVector(0, 0, 1), new PVector(0, 0, 1), new PVector(0, 0, 1)});

        assertEquals(1f, face.tangent.x, 1e-6f);
        assertEquals(0f, face.tangent.y, 1e-6f);
        assertEquals(0f, face.bitangent.x, 1e-6f);
        assertEquals(1f, face.bitangent.y, 1e-6f);
    }
}
