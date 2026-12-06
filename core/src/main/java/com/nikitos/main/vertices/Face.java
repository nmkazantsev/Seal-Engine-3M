package com.nikitos.main.vertices;

import com.nikitos.maths.PVector;

public class Face {
    public final PVector[] vertices;
    public final PVector[] textureCoordinates;
    public final PVector[] normal = new PVector[3];
    public PVector tangent, bitangent;//tangent, bitangent
    private final int SEGMENT_LENGTH = 14, SEGMENT_LENGTH_NO_TS = 14 - 6;

    public Face(PVector[] vertices, PVector[] textureCoordinates, PVector[] normal) {
        this.vertices = vertices;
        this.textureCoordinates = textureCoordinates;
        this.normal[0] = normal[0];
        this.normal[1] = normal[1];
        this.normal[2] = normal[2];
        //calculate tangent space (https://learnopengl.com/Advanced-Lighting/Normal-Mapping)
        PVector edge1 = PVector.sub(vertices[1], vertices[0]);
        PVector edge2 = PVector.sub(vertices[2], vertices[0]);
        PVector deltaUV1 = PVector.sub(textureCoordinates[1], textureCoordinates[0]);
        PVector deltaUV2 = PVector.sub(textureCoordinates[2], textureCoordinates[0]);
        float determinant = deltaUV1.x * deltaUV2.y - deltaUV2.x * deltaUV1.y;
        if (!Float.isFinite(determinant) || Math.abs(determinant) < 1e-8f) {
            // Degenerate UVs cannot define a tangent; construct an orthogonal
            // basis from the surface normal instead of dividing by zero.
            PVector surfaceNormal = PVector.add(PVector.add(normal[0], normal[1]), normal[2]);
            if (surfaceNormal.length() < 1e-6f) {
                surfaceNormal = PVector.cross(edge1, edge2);
            }
            if (surfaceNormal.length() < 1e-6f) {
                surfaceNormal = new PVector(0, 0, 1);
            }
            surfaceNormal.normalize();
            PVector reference = Math.abs(surfaceNormal.z) < 0.999f
                    ? new PVector(0, 0, 1)
                    : new PVector(0, 1, 0);
            tangent = PVector.normalize(PVector.cross(reference, surfaceNormal));
            bitangent = PVector.normalize(PVector.cross(surfaceNormal, tangent));
            return;
        }
        float f = 1.0f / determinant;

        tangent = new PVector();
        bitangent = new PVector();
        tangent.x = f * (deltaUV2.y * edge1.x - deltaUV1.y * edge2.x);
        tangent.y = f * (deltaUV2.y * edge1.y - deltaUV1.y * edge2.y);
        tangent.z = f * (deltaUV2.y * edge1.z - deltaUV1.y * edge2.z);

        bitangent.x = f * (-deltaUV2.x * edge1.x + deltaUV1.x * edge2.x);
        bitangent.y = f * (-deltaUV2.x * edge1.y + deltaUV1.x * edge2.y);
        bitangent.z = f * (-deltaUV2.x * edge1.z + deltaUV1.x * edge2.z);
    }

    // Это работает только если полигон из 3 точек
    public float[] getArrayRepresentationTangentSpace() {
        float[] out = new float[this.vertices.length * SEGMENT_LENGTH];
        for (int i = 0; i < this.vertices.length; i++) {
            out[i * SEGMENT_LENGTH] = vertices[i].x;
            out[i * SEGMENT_LENGTH + 1] = vertices[i].y;
            out[i * SEGMENT_LENGTH + 2] = vertices[i].z;
            out[i * SEGMENT_LENGTH + 3] = textureCoordinates[i].x;
            out[i * SEGMENT_LENGTH + 4] = 1 - textureCoordinates[i].y;
            out[i * SEGMENT_LENGTH + 5] = normal[i].x;
            out[i * SEGMENT_LENGTH + 6] = normal[i].y;
            out[i * SEGMENT_LENGTH + 7] = normal[i].z;
            out[i * SEGMENT_LENGTH + 8] = tangent.x;
            out[i * SEGMENT_LENGTH + 9] = tangent.y;
            out[i * SEGMENT_LENGTH + 10] = tangent.z;
            out[i * SEGMENT_LENGTH + 11] = bitangent.x;
            out[i * SEGMENT_LENGTH + 12] = bitangent.y;
            out[i * SEGMENT_LENGTH + 13] = bitangent.z;
        }
        return out;
    }

    public float[] getArrayRepresentationVertexes() {
        float[] out = new float[this.vertices.length * 3];
        for (int i = 0; i < this.vertices.length; i++) {
            out[i * 3] = vertices[i].x;
            out[i * 3 + 1] = vertices[i].y;
            out[i * 3 + 2] = vertices[i].z;
        }
        return out;
    }

    // Это работает только если полигон из 3 точек
    public float[] getArrayRepresentation() {
        float[] out = new float[this.vertices.length * SEGMENT_LENGTH_NO_TS];
        for (int i = 0; i < this.vertices.length; i++) {
            out[i * SEGMENT_LENGTH_NO_TS] = vertices[i].x;
            out[i * SEGMENT_LENGTH_NO_TS + 1] = vertices[i].y;
            out[i * SEGMENT_LENGTH_NO_TS + 2] = vertices[i].z;
            out[i * SEGMENT_LENGTH_NO_TS + 3] = textureCoordinates[i].x;
            out[i * SEGMENT_LENGTH_NO_TS + 4] = textureCoordinates[i].y;
            out[i * SEGMENT_LENGTH_NO_TS + 5] = normal[i].x;
            out[i * SEGMENT_LENGTH_NO_TS + 6] = normal[i].y;
            out[i * SEGMENT_LENGTH_NO_TS + 7] = normal[i].z;
        }
        return out;
    }

    public int verticesNumberTangentSpace() {
        return 3 * SEGMENT_LENGTH;
    }

    public int verticesNumber() {
        return 3 * SEGMENT_LENGTH_NO_TS;//6 for tangent space
    }
}
