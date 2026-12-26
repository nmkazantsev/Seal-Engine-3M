package com.seal.gl_engine;

import static android.opengl.GLES20.GL_COLOR_BUFFER_BIT;
import static android.opengl.GLES20.glClear;
import static javax.microedition.khronos.opengles.GL10.GL_DEPTH_BUFFER_BIT;

import android.opengl.GLSurfaceView.Renderer;
import android.util.Log;

import com.nikitos.CoreRenderer;
import com.nikitos.Engine;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

public class OpenGLRenderer implements Renderer {

    private final CoreRenderer coreRenderer;

    public OpenGLRenderer(float width, float height, Engine engine) {
        coreRenderer = new CoreRenderer(width, height, engine);
    }

    @Override
    public void onSurfaceCreated(GL10 arg0, EGLConfig arg1) {
        coreRenderer.onSurfaceCreated();
        Log.i("engine", "surface created");
    }

    @Override
    public void onSurfaceChanged(GL10 arg0, int width, int height) {
        coreRenderer.onSurfaceChanged(width, height);
    }


    @Override
    public void onDrawFrame(GL10 arg0) {
        glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT); // clear the framebuffer
        coreRenderer.draw();
    }
}
