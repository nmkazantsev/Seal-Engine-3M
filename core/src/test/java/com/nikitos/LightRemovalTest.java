package com.nikitos;

import com.nikitos.main.light.PointLight;
import com.nikitos.main.light.SourceLight;
import com.nikitos.main.shaders.Adaptor;
import com.nikitos.platformBridge.LauncherParams;
import com.nikitos.platformBridge.PlatformBridge;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LightRemovalTest {
    @TempDir Path tempDir;

    @Test
    void sourceAndPointRemovalDeregistersAndCompactsIndices() throws Exception {
        // Reuse the existing test platform bridge without changing its user-owned fixture.
        Class<?> bridgeClass = Class.forName("com.nikitos.CoreRendererCaptureTest$TestPlatformBridge");
        Constructor<?> ctor = bridgeClass.getDeclaredConstructor(Path.class);
        ctor.setAccessible(true);
        PlatformBridge bridge = (PlatformBridge) ctor.newInstance(tempDir);
        Engine engine = new Engine(bridge, new LauncherParams());
        new CoreRenderer(2, 2, engine);

        SourceLight s0 = new SourceLight(null), s1 = new SourceLight(null), s2 = new SourceLight(null);
        PointLight p0 = new PointLight(null), p1 = new PointLight(null), p2 = new PointLight(null);
        try {
            s1.deleteLight();
            p1.deleteLight();
            assertEquals(1, index(s2));
            assertEquals(1, index(p2));
            assertFalse(forwarded(s1));
            assertFalse(forwarded(p1));
            assertTrue(forwarded(s2));
            assertTrue(forwarded(p2));
            // Deleting the same instance twice must not remove the replacement.
            s1.deleteLight();
            p1.deleteLight();
            assertEquals(2, count(SourceLight.class, "sourceLights"));
            assertEquals(2, count(PointLight.class, "pointLights"));
            s0.deleteLight();
            p0.deleteLight();
            assertEquals(0, index(s2));
            assertEquals(0, index(p2));
            s2.deleteLight();
            p2.deleteLight();
            assertEquals(0, count(SourceLight.class, "sourceLights"));
            assertEquals(0, count(PointLight.class, "pointLights"));
            assertFalse(forwarded(s2));
            assertFalse(forwarded(p2));
        } finally {
            s0.deleteLight(); s1.deleteLight(); s2.deleteLight();
            p0.deleteLight(); p1.deleteLight(); p2.deleteLight();
        }
    }

    @Test
    void pageTransitionDropsBothKindsWithoutLeavingRegistryEntries() throws Exception {
        Class<?> bridgeClass = Class.forName("com.nikitos.CoreRendererCaptureTest$TestPlatformBridge");
        Constructor<?> ctor = bridgeClass.getDeclaredConstructor(Path.class);
        ctor.setAccessible(true);
        Engine engine = new Engine((PlatformBridge) ctor.newInstance(tempDir), new LauncherParams());
        new CoreRenderer(2, 2, engine);
        PageOld oldPage = new PageOld();
        SourceLight oldSource = new SourceLight(oldPage);
        PointLight oldPoint = new PointLight(oldPage);
        Field page = Engine.class.getDeclaredField("gamePage");
        page.setAccessible(true);
        page.set(engine, new PageNew());
        // On a real shader application this step removes data owned by a
        // previous page before forwarding uniforms.
        Adaptor.updateShaderDataLocations();
        assertFalse(forwarded(oldSource));
        assertFalse(forwarded(oldPoint));
        assertEquals(0, count(SourceLight.class, "sourceLights"));
        assertEquals(0, count(PointLight.class, "pointLights"));
        // A user may still explicitly release an already page-cleaned light.
        oldSource.deleteLight();
        oldPoint.deleteLight();
    }

    private static class PageOld extends GamePageClass {
        @Override public void onSurfaceChanged(int x, int y) {}
        @Override public void update(float dt) {}
        @Override public void render() {}
        @Override public void onResume() {}
        @Override public void onPause() {}
    }

    private static final class PageNew extends PageOld {}

    private static int index(Object light) throws Exception {
        Field field = light.getClass().getDeclaredField("index");
        field.setAccessible(true);
        return field.getInt(light);
    }

    private static int count(Class<?> type, String name) throws Exception {
        Field field = type.getDeclaredField(name);
        field.setAccessible(true);
        return ((List<?>) field.get(null)).size();
    }

    private static boolean forwarded(Object light) throws Exception {
        Field field = Adaptor.class.getDeclaredField("shaderData");
        field.setAccessible(true);
        return ((List<?>) field.get(null)).contains(light);
    }
}
