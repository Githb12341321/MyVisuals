package com.myvisuals.gui;

import java.lang.reflect.Method;
import net.minecraft.client.gui.DrawContext;

public class ReGlassBridge {
    private static boolean available = false;
    private static Method createMethod;
    private static Method dimensionsMethod;
    private static Method cornerRadiusMethod;
    private static Method styleMethod;
    private static Method hoverMethod;
    private static Method renderMethod;
    private static Class<?> widgetStyleClass;
    private static Method widgetStyleCreate;
    private static Method tintMethod;
    private static Method blurRadiusMethod;
    private static Method refractionThicknessMethod;
    private static Method refractionFactorMethod;
    private static Method refractionDispersionMethod;
    private static Method fresnelFactorMethod;
    private static Method glareFactorMethod;
    private static Object panelStyle;
    private static Object cardStyle;
    private static Object cardHoverStyle;
    private static Object cardActiveStyle;
    private static Object pillStyle;

    private static Object createStyle(int color, float alpha, int blur, float refThickness, float refFactor, float refDispersion, float fresnel, float glare) {
        try {
            Object s = widgetStyleCreate.invoke(null);
            tintMethod.invoke(s, color, alpha);
            blurRadiusMethod.invoke(s, blur);
            refractionThicknessMethod.invoke(s, refThickness);
            refractionFactorMethod.invoke(s, refFactor);
            refractionDispersionMethod.invoke(s, refDispersion);
            fresnelFactorMethod.invoke(s, fresnel);
            glareFactorMethod.invoke(s, glare);
            return s;
        } catch (Exception e) {
            return null;
        }
    }

    public static boolean isAvailable() {
        return available;
    }

    public static boolean renderGlass(DrawContext context, int x, int y, int width, int height, float cornerRadius, Object style, float hover) {
        if (available && createMethod != null) {
            try {
                Object builder = createMethod.invoke(null, context);
                dimensionsMethod.invoke(builder, x, y, width, height);
                cornerRadiusMethod.invoke(builder, cornerRadius);
                if (style != null) {
                    styleMethod.invoke(builder, style);
                }

                if (hover > 0.0F) {
                    hoverMethod.invoke(builder, hover);
                }

                renderMethod.invoke(builder);
                return true;
            } catch (Throwable t) {
                return false;
            }
        } else {
            return false;
        }
    }

    public static boolean renderPanel(DrawContext context, int x, int y, int width, int height, float cornerRadius) {
        return renderGlass(context, x, y, width, height, cornerRadius, panelStyle, 0.0F);
    }

    public static boolean renderCard(DrawContext context, int x, int y, int width, int height, float cornerRadius, boolean hover, boolean active) {
        Object style = active ? cardActiveStyle : (hover ? cardHoverStyle : cardStyle);
        return renderGlass(context, x, y, width, height, cornerRadius, style, hover ? 1.0F : 0.0F);
    }

    public static boolean renderPill(DrawContext context, int x, int y, int width, int height, float cornerRadius) {
        return renderGlass(context, x, y, width, height, cornerRadius, pillStyle, 0.0F);
    }

    static {
        try {
            Class<?> apiClass = Class.forName("restudio.reglass.client.api.ReGlassApi");
            widgetStyleClass = Class.forName("restudio.reglass.client.api.WidgetStyle");
            Class<?> builderClass = Class.forName("restudio.reglass.client.api.ReGlassApi$Builder");

            for (Method m : apiClass.getMethods()) {
                if (m.getName().equals("create") && m.getParameterCount() == 1) {
                    createMethod = m;
                    break;
                }
            }

            dimensionsMethod = builderClass.getMethod("dimensions", int.class, int.class, int.class, int.class);
            cornerRadiusMethod = builderClass.getMethod("cornerRadius", float.class);
            styleMethod = builderClass.getMethod("style", widgetStyleClass);
            hoverMethod = builderClass.getMethod("hover", float.class);
            renderMethod = builderClass.getMethod("render");
            widgetStyleCreate = widgetStyleClass.getMethod("create");
            tintMethod = widgetStyleClass.getMethod("tint", int.class, float.class);
            blurRadiusMethod = widgetStyleClass.getMethod("blurRadius", int.class);
            refractionThicknessMethod = widgetStyleClass.getMethod("refractionThickness", float.class);
            refractionFactorMethod = widgetStyleClass.getMethod("refractionFactor", float.class);
            refractionDispersionMethod = widgetStyleClass.getMethod("refractionDispersion", float.class);
            fresnelFactorMethod = widgetStyleClass.getMethod("fresnelFactor", float.class);
            glareFactorMethod = widgetStyleClass.getMethod("glareFactor", float.class);

            if (createMethod != null) {
                panelStyle = createStyle(792104, 0.4F, 16, 24.0F, 0.28F, 0.18F, 0.6F, 0.8F);
                cardStyle = createStyle(1187380, 0.35F, 10, 14.0F, 0.2F, 0.12F, 0.45F, 0.6F);
                cardHoverStyle = createStyle(1715018, 0.45F, 12, 16.0F, 0.24F, 0.14F, 0.55F, 0.75F);
                cardActiveStyle = createStyle(2110814, 0.5F, 12, 18.0F, 0.26F, 0.16F, 0.65F, 0.85F);
                pillStyle = createStyle(923949, 0.38F, 10, 12.0F, 0.18F, 0.1F, 0.45F, 0.65F);
                available = true;

                // Отключаем редизайн ванильного хотбара ReGlass (оставляем эффекты только на нашем HUD)
                try {
                    Class<?> configClass = Class.forName("restudio.reglass.client.api.ReGlassConfig");
                    Object configInstance = configClass.getField("INSTANCE").get(null);
                    Object features = configClass.getField("features").get(configInstance);
                    features.getClass().getField("hotbar").setBoolean(features, false);

                    Class<?> ioClass = Class.forName("restudio.reglass.client.config.ReGlassSettingsIO");
                    ioClass.getMethod("saveFromMemory").invoke(null);
                } catch (Throwable ignored) {
                }

                System.out.println("[MyVisuals] ReGlass API успешно инициализирован! Активирован стеклянный шейдерный пайплайн.");
            }
        } catch (Throwable t) {
            System.out.println("[MyVisuals] ReGlass API недоступен (" + t.getMessage() + "). Включен встроенный рендерер стекла.");
            available = false;
        }
    }
}
