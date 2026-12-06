package com.nikitos.main.shaders.default_adaptors;

import com.nikitos.main.light.PBRMaterial;
import com.nikitos.main.vertices.Shape;

public class PBRShaderAdaptor extends LightShaderAdaptor {
    private static final String[] MAPS = {"u_TextureUnit", "normalMap", "metallicMap", "roughnessMap", "aoMap"};
    private static final String[] ENABLED = {"baseColorMapEnable", "normalMapEnable", "metallicMapEnable", "roughnessMapEnable", "aoMapEnable"};
    private final int[] mapEnabledLocations = new int[5];
    private int baseColorLocation;
    private int metallicLocation;
    private int roughnessLocation;
    private int aoLocation;

    @Override
    public void updateLocations() {
        super.updateLocations();
        for (int i = 0; i < MAPS.length; i++) {
            int location = gl.glGetUniformLocation(programId, MAPS[i]);
            gl.glUniform1i(location, i);
            mapEnabledLocations[i] = gl.glGetUniformLocation(programId, ENABLED[i]);
        }
        baseColorLocation = gl.glGetUniformLocation(programId, "baseColor");
        metallicLocation = gl.glGetUniformLocation(programId, "metallic");
        roughnessLocation = gl.glGetUniformLocation(programId, "roughness");
        aoLocation = gl.glGetUniformLocation(programId, "ambientOcclusion");
    }

    public void bindMaterial(PBRMaterial material, Shape shape) {
        boolean[] enabled = material.bindTextures(shape.getCreator(), gl, glConstBridge, shape.hasNormalMap());
        for (int i = 0; i < enabled.length; i++) {
            gl.glUniform1i(mapEnabledLocations[i], enabled[i] ? 1 : 0);
        }
        gl.glUniform3f(baseColorLocation, material.baseColor.x, material.baseColor.y, material.baseColor.z);
        gl.glUniform1f(metallicLocation, material.metallic);
        gl.glUniform1f(roughnessLocation, material.roughness);
        gl.glUniform1f(aoLocation, material.ambientOcclusion);
        gl.glActiveTexture(glConstBridge.GL_TEXTURE0());
    }
}
