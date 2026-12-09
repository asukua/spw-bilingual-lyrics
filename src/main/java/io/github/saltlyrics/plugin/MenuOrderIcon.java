package io.github.saltlyrics.plugin;

import androidx.compose.runtime.Composer;
import androidx.compose.ui.graphics.Brush;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.SolidColor;
import androidx.compose.ui.graphics.vector.ImageVector;
import androidx.compose.ui.graphics.vector.PathParser;
import androidx.compose.ui.graphics.vector.VectorPainterKt;
import kotlin.Unit;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;

import java.lang.reflect.Method;
import java.util.List;

/** A neutral, theme-tinted pair of vertical arrows in the native menu icon slot. */
final class MenuOrderIcon {
    static Function2<Composer, Integer, Unit> create(Method renderer) throws ReflectiveOperationException {
        // Kotlin value-class parameters have synthetic constructors and mangled
        // method names. Bind their full JVM signatures instead of shipping a
        // second Compose runtime or adding a Kotlin compiler for this one asset.
        var builder = ImageVector.Builder.class.getConstructor(String.class, float.class, float.class,
                float.class, float.class, long.class, int.class, boolean.class, DefaultConstructorMarker.class)
                .newInstance("BilingualLyricsOrder", 20f, 20f, 24f, 24f,
                        ColorKt.UnspecifiedColor, 5, false, null);
        var stroke = SolidColor.class.getConstructor(long.class, DefaultConstructorMarker.class)
                .newInstance(ColorKt.Color(0xff000000), null);
        var path = new PathParser().parsePathString(
                "M7.5 20V4M3.5 8L7.5 4L11.5 8M16.5 4V20M12.5 16L16.5 20L20.5 16").toNodes();
        Method addPath = java.util.Arrays.stream(ImageVector.Builder.class.getMethods())
                .filter(method -> method.getName().startsWith("addPath-")
                        && java.util.Arrays.equals(method.getParameterTypes(), new Class<?>[]{List.class,
                        int.class, String.class, Brush.class, float.class, Brush.class, float.class,
                        float.class, int.class, int.class, float.class, float.class, float.class, float.class}))
                .findFirst().orElseThrow(() -> new NoSuchMethodException("ImageVector.Builder.addPath"));
        addPath.invoke(builder, path, 0, "swap-vertical", null, 1f, stroke, 1f, 1.8f,
                1, 1, 4f, 0f, 1f, 0f);
        ImageVector vector = builder.build();
        return (composer, changed) -> {
            try {
                // The host owns sizing, foreground tint and disabled opacity;
                // this decorative icon adds no duplicate accessibility label.
                renderer.invoke(null, VectorPainterKt.rememberVectorPainter(vector, composer, 0),
                        null, null, 0L, composer, 0, 14);
            } catch (ReflectiveOperationException | RuntimeException exception) {
                HostMenuAccess.log("歌词顺序图标显示失败", exception);
            }
            return Unit.INSTANCE;
        };
    }
}
