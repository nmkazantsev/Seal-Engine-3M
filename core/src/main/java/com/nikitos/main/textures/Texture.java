package com.nikitos.main.textures;

import com.nikitos.GamePageClass;
import com.nikitos.main.VRAMobject;
import com.nikitos.main.images.PImage;

import java.util.function.Function;


public class Texture extends VRAMobject {
    protected int id;
    private boolean mipMap = false;
    private final Function<Void, PImage> reloadCallBack;
    protected boolean postToGlNeeded = true;
    private PImage image;

    public Texture(GamePageClass creator, Function<Void, PImage> reloadCallBack, boolean mipMap, boolean loadInConstructor) {
        this(creator, mipMap, reloadCallBack);
        if(loadInConstructor) {
            redrawImage();
        }
    }

    public Texture(GamePageClass creator, boolean mipMap, Function<Void, PImage> reloadCallBack ) {
        super(creator);
        this.mipMap = mipMap;
        id = createTexture();
        this.reloadCallBack = reloadCallBack;
    }

    protected void postToGl() {
        if(image==null){
            redrawImage();
        }
        gl.texImage2D(glc.GL_TEXTURE_2D(), 0, glc.GL_RGBA(), image, glc.GL_UNSIGNED_BYTE(), 0);
        if (mipMap) {
            gl.glGenerateMipmap(glc.GL_TEXTURE_2D());
        }
        postToGlNeeded = false;
        image.delete();
        image=null;
    }

    /**
     * Binds the texture to a unit and uploads pending pixels when ready.
     *
     * @param unit unit to bind
     */
    public void bind(int unit) {
        gl.glActiveTexture(glc.GL_TEXTURE0() + unit);
        try {
            gl.glBindTexture(glc.GL_TEXTURE_2D(), id);
            if (postToGlNeeded && image != null && image.isLoaded()) {
                postToGl();
            }
        } finally {
            gl.glActiveTexture(glc.GL_TEXTURE0());
        }
    }

    @Override
    public void delete() {
        if (id != 0) {
            gl.glDeleteTextures(1, new int[]{id}, 0);
            id = 0;
        }
        if (image != null) {
            image.delete();
            image = null;
        }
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

    @Override
    public void reload() {
        if (id == 0) {
            return;
        }
        id = createTexture();//create it once again. Do not delete it, you may delete a previously created in this loop texture
        redrawImage();
    }

    public void redrawImage() {
        if (id == 0) {
            return;
        }
        PImage next = reloadCallBack.apply(null);
        if (image != null && image != next) {
            image.delete();
        }
        image = next;
        postToGlNeeded = true;
    }

    public int getId() {
        return id;
    }

    public boolean hasMinMaps() {
        return mipMap;
    }
}
