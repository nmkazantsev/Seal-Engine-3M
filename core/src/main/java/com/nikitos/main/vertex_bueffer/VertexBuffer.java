package com.nikitos.main.vertex_bueffer;


import com.nikitos.CoreRenderer;
import com.nikitos.GamePageClass;
import com.nikitos.main.VRAMobject;
import com.nikitos.platformBridge.VertexBridge;


public class VertexBuffer extends VRAMobject {
    private final int vao;
    private final int[] vbo;

    private final int vboNum;
    private final VertexBridge vertexBridge;

    private boolean dynamicDraw = false;
    private boolean released;

    public VertexBuffer(int vboNum, GamePageClass creator) {
        super(creator);
        this.vertexBridge = CoreRenderer.engine.getPlatformBridge().getVertexBridge();
        this.vboNum = vboNum;
        vbo = new int[vboNum];

        vertexBridge.glGenBuffers(vboNum, vbo, 0);

        int[] x = new int[1];
        vertexBridge.glGenVertexArrays(1, x, 0);
        vao = x[0];
    }

    public void setDynamicDraw(boolean dynamicDraw) {
        this.dynamicDraw = dynamicDraw;
    }

    public boolean getDynamicDraw() {
        return dynamicDraw;
    }

    public void bindVbo(int vboInd) {
        vertexBridge.glBindBuffer(glc.GL_ARRAY_BUFFER(), vbo[vboInd]);
    }

    public void bindDefaultVbo() {
        vertexBridge.glBindBuffer(glc.GL_ARRAY_BUFFER(), 0);
    }

    public void bindVao() {
        vertexBridge.glBindVertexArray(vao);
    }

    public void bindDefaultVao() {
        vertexBridge.glBindVertexArray(0);
    }

    public int getVboAdress(int vboIndex) {
        return vbo[vboIndex];
    }

    @Override
    public void delete() {
        if (released) {
            return;
        }
        vertexBridge.glDeleteBuffers(vboNum, vbo, 0);
        int[] x = {vao};
        vertexBridge.glDeleteVertexArrays(1, x, 0);
        released = true;
    }

    /** The owning GL context has been lost, so these names must no longer be deleted. */
    public void discardAfterContextLoss() {
        released = true;
    }

    @Override
    public void reload() {
        // пустая реализация
    }

}
