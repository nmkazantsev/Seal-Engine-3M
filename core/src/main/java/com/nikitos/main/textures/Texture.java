package com.nikitos.main.textures;

import com.nikitos.GamePageClass;
import com.nikitos.main.VRAMobject;
import com.nikitos.main.images.PImage;
import com.nikitos.main.shaders.Shader;

import java.util.function.Function;


public class Texture extends VRAMobject {
    private int id;
    private boolean mipMap = false;
    private Function<Void, PImage> reloadCallBack;
    private boolean postToGlNeeded = true;
    private PImage image;
    private int unit = 0;

    public Texture(GamePageClass creator, Function<Void, PImage> reloadCallBack) {
        super(creator);
        id = createTexture();
        this.reloadCallBack = reloadCallBack;
        image = reloadCallBack.apply(null);
    }

    public Texture(GamePageClass creator, boolean mipMap, Function<Void, PImage> reloadCallBack ) {
        super(creator);
        this.mipMap = mipMap;
        id = createTexture();
        this.reloadCallBack = reloadCallBack;
    }

    private void postToGl() {
        gl.glActiveTexture(glc.GL_TEXTURE0() + unit);
        gl.glBindTexture(glc.GL_TEXTURE_2D(), this.getId());
        gl.texImage2D(glc.GL_TEXTURE_2D(), 0, glc.GL_RGBA(), image, glc.GL_UNSIGNED_BYTE(), 0);
        postToGlNeeded = false;
    }

    /**
     * post to gl texture if not loaded to gpu
     * bind to texture unit, typ=0
     *
     * @param unit unit to bind
     */
    public void bind(int unit) {
        this.unit = unit; //remember unit to bind to it later
        // place texture in target 2D unit
        if (!postToGlNeeded) {
            gl.glActiveTexture(glc.GL_TEXTURE0() + unit);
            gl.glBindTexture(glc.GL_TEXTURE_2D(), this.getId());
        }
        if (postToGlNeeded) {
            postToGl();
        }
        // texture unit
        gl.glUniform1i(Shader.getActiveShader().getAdaptor().getTextureLocation(), unit);
        if (unit != 0) {
            gl.glActiveTexture(glc.GL_TEXTURE0());
        }
    }

    @Override
    public void delete() {
        gl.glDeleteTextures(1, new int[]{id}, 0);//delete texture with id texture, offset zero, array length 1
        image.delete();
    }

    protected int createTexture() {
        final int[] textureIds = new int[1];
        /*create an empty array of one element
        OpenGL ES will write a free texture number to this array,
        get a free texture name, which will be written to names[0]*/
        gl.glGenTextures(1, textureIds, 0);
        if (textureIds[0] == 0) {
            return 0;
        }
        // настройка объекта текстуры
        gl.glActiveTexture(glc.GL_TEXTURE0());
        gl.glBindTexture(glc.GL_TEXTURE_2D(), textureIds[0]);
        if (!mipMap) {
            gl.glTexParameteri(glc.GL_TEXTURE_2D(), glc.GL_TEXTURE_MIN_FILTER(), glc.GL_LINEAR());
            gl.glTexParameteri(glc.GL_TEXTURE_2D(), glc.GL_TEXTURE_MAG_FILTER(), glc.GL_LINEAR());
        } else {
            gl.glTexParameteri(glc.GL_TEXTURE_2D(), glc.GL_TEXTURE_MIN_FILTER(), glc.GL_LINEAR_MIPMAP_LINEAR());
            gl.glTexParameteri(glc.GL_TEXTURE_2D(), glc.GL_TEXTURE_MAG_FILTER(), glc.GL_LINEAR());
        }
        gl.glTexParameteri(glc.GL_TEXTURE_2D(), glc.GL_TEXTURE_WRAP_S(), glc.GL_MIRRORED_REPEAT());
        gl.glTexParameteri(glc.GL_TEXTURE_2D(), glc.GL_TEXTURE_WRAP_T(), glc.GL_MIRRORED_REPEAT());

        // сброс target
        gl.glBindTexture(glc.GL_TEXTURE_2D(), 0);

        return textureIds[0];
    }

    public void reload() {
        id = createTexture();//create it once again. Do not delete it, you may delete a previously created in this loop texture
        redrawImage();
    }

    public void redrawImage(){
        image = reloadCallBack.apply(null);
        postToGlNeeded = true;
    }

    public int getId() {
        return id;
    }

    public boolean hasMinMaps() {
        return mipMap;
    }
}
