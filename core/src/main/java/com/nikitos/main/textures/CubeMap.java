package com.nikitos.main.textures;

import com.nikitos.GamePageClass;
import com.nikitos.main.images.PImage;

import java.util.function.Function;

import static com.nikitos.utils.FileUtils.loadImage;

public class CubeMap extends Texture {
    private PImage [] images;
    public CubeMap(GamePageClass creator, Function<Void, PImage> loadTextures) {
        super(creator, loadTextures,false,false);
    }

    @Override
    protected int createTexture() {
        final int[] textureIds = new int[1];
        //создаем пустой массив из одного элемента
        //в этот массив OpenGL ES запишет свободный номер текстуры,
        // получаем свободное имя текстуры, которое будет записано в names[0]
        gl.glGenTextures(1, textureIds, 0);
        if (textureIds[0] == 0) {
            return 0;
        }
        // настройка объекта текстуры
        gl.glActiveTexture(glc.GL_TEXTURE0());
        gl.glBindTexture(glc.GL_TEXTURE_CUBE_MAP(), textureIds[0]);

        gl.glTexParameteri(glc.GL_TEXTURE_CUBE_MAP(), glc.GL_TEXTURE_MAG_FILTER(), glc.GL_LINEAR());
        gl.glTexParameteri(glc.GL_TEXTURE_CUBE_MAP(), glc.GL_TEXTURE_MIN_FILTER(), glc.GL_LINEAR());
        gl.glTexParameteri(glc.GL_TEXTURE_CUBE_MAP(), glc.GL_TEXTURE_WRAP_S(), glc.GL_CLAMP_TO_EDGE());
        gl.glTexParameteri(glc.GL_TEXTURE_CUBE_MAP(), glc.GL_TEXTURE_WRAP_T(), glc.GL_CLAMP_TO_EDGE());
        gl.glTexParameteri(glc.GL_TEXTURE_CUBE_MAP(), glc.GL_TEXTURE_WRAP_R(), glc.GL_CLAMP_TO_EDGE());
        // сброс target
        gl.glBindTexture(glc.GL_TEXTURE_2D(), 0);

        return textureIds[0];
    }

    public void setImages(PImage [] images) throws IllegalArgumentException {
        if(images.length!=6){
            throw new IllegalArgumentException("give exactly 6 primitives to cube map");
        }
        this.images = images;
    }



    /**
     * Binds the texture to a unit and uploads pending pixels when ready.
     *
     * @param unit unit to bind
     */
    @Override
    public void bind(int unit) {
        gl.glActiveTexture(glc.GL_TEXTURE0() + unit);
        try {
            gl.glBindTexture(glc.GL_TEXTURE_CUBE_MAP(), getId());
            if (postToGlNeeded && images!= null && images.length==6) {
                postToGl();
                postToGlNeeded = false;
            }
        } finally {
            gl.glActiveTexture(glc.GL_TEXTURE0());
        }
    }

    @Override
    protected void postToGl() {
        gl.glActiveTexture(glc.GL_TEXTURE0());
        gl.glBindTexture(glc.GL_TEXTURE_CUBE_MAP(), this.getId());
        gl.glTexParameteri(glc.GL_TEXTURE_CUBE_MAP(), glc.GL_TEXTURE_MIN_FILTER(), glc.GL_LINEAR());
        gl.glTexParameteri(glc.GL_TEXTURE_CUBE_MAP(), glc.GL_TEXTURE_MAG_FILTER(), glc.GL_LINEAR());
        gl.glTexParameteri(glc.GL_TEXTURE_CUBE_MAP(), glc.GL_TEXTURE_WRAP_S(), glc.GL_CLAMP_TO_EDGE());
        gl.glTexParameteri(glc.GL_TEXTURE_CUBE_MAP(), glc.GL_TEXTURE_WRAP_T(), glc.GL_CLAMP_TO_EDGE());
        gl.glTexParameteri(glc.GL_TEXTURE_CUBE_MAP(), glc.GL_TEXTURE_WRAP_R(), glc.GL_CLAMP_TO_EDGE());


        gl.texImage2D(glc.GL_TEXTURE_CUBE_MAP_NEGATIVE_X(), 0, images[0], 0);
        gl.texImage2D(glc.GL_TEXTURE_CUBE_MAP_POSITIVE_X(), 0, images[1], 0);

        gl.texImage2D(glc.GL_TEXTURE_CUBE_MAP_NEGATIVE_Y(), 0, images[2], 0);
        gl.texImage2D(glc.GL_TEXTURE_CUBE_MAP_POSITIVE_Y(), 0, images[3], 0);

        gl.texImage2D(glc.GL_TEXTURE_CUBE_MAP_NEGATIVE_Z(), 0, images[4], 0);
        gl.texImage2D(glc.GL_TEXTURE_CUBE_MAP_POSITIVE_Z(), 0, images[5], 0);

        for (PImage image : images) {
            image.delete();
        }
    }

}
