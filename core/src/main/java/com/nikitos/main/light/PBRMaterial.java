package com.nikitos.main.light;

import com.nikitos.GamePageClass;
import com.nikitos.main.textures.Texture;
import com.nikitos.maths.PVector;
import com.nikitos.platformBridge.GLConstBridge;
import com.nikitos.platformBridge.GeneralPlatformBridge;

import java.util.HashMap;
import java.util.Map;

import static com.nikitos.utils.FileUtils.loadImage;

/**
 * Material values and optional image paths for the engine's PBR-style shader.
 * Map images are optional; absent maps use these scalar defaults.
 */
public class PBRMaterial {
    public PVector baseColor = new PVector(1f);
    public String baseColorMapPath;
    public String normalMapPath;
    public String metallicMapPath;
    public String roughnessMapPath;
    public String ambientOcclusionMapPath;

    public float metallic = 0f;
    public float roughness = 0.7f;
    public float ambientOcclusion = 1f;

    public boolean isNormalMapEnabled() {
        return normalMapPath != null && !normalMapPath.isBlank();
    }

    public boolean[] bindTextures(GamePageClass page, GeneralPlatformBridge gl, GLConstBridge glc,
                                  boolean shapeHasNormalMap) {
        String[] paths = {baseColorMapPath, normalMapPath, metallicMapPath, roughnessMapPath, ambientOcclusionMapPath};
        boolean[] enabled = new boolean[paths.length];
        // Texture creation clears unit 0, so resolve all maps before binding them.
        Texture[] textures = new Texture[paths.length];
        for (int i = 0; i < paths.length; i++) {
            String path = paths[i];
            if (path != null && !path.isBlank()) {
                textures[i] = texture(page, path);
            }
        }
        for (int i = 0; i < textures.length; i++) {
            if (textures[i] == null) {
                enabled[i] = i == 0 || (i == 1 && shapeHasNormalMap);
            } else {
                textures[i].bind(i);
                enabled[i] = true;
            }
        }
        return enabled;
    }

    private final Map<String, Texture> maps = new HashMap<>();

    private Texture texture(GamePageClass page, String path) {
        Texture map = maps.get(path);
        if (map == null || map.getId() == 0) {
            map = new Texture(page, true, unused -> loadImage(path));
            map.redrawImage();
            maps.put(path, map);
        }
        return map;
    }
}
