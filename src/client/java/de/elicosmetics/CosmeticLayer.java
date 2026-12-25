package de.elicosmetics;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

import java.util.function.Consumer;

/** Die 3D-Modelle. Koordinaten in Blöcken, y zeigt nach unten, +z nach hinten. */
public class CosmeticLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("elicosmetics", "white.png");

    public CosmeticLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent) {
        super(parent);
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector nodes, int light, AvatarRenderState state,
                       float yRot, float xRot) {
        if (state.isInvisible) return;
        int data = EliCosmetics.dataFor(state.id);
        if (data == 0) return;
        int color = Settings.COLORS[Settings.get(data, Settings.COLOR)];
        float age = state.ageInTicks;

        int wings = Settings.get(data, Settings.WINGS);
        if (wings > 0) {
            float speed = wings == 3 ? 0.45f : 0.12f + Math.min(state.walkAnimationSpeed, 1) * 0.2f;
            float angle = 0.5f + (float) Math.sin(age * speed) * (wings == 3 ? 0.45f : 0.28f);
            for (int side = -1; side <= 1; side += 2) {
                pose.pushPose();
                getParentModel().body.translateAndRotate(pose);
                pose.translate(side * 0.06f, 0.25f, 0.15f);
                pose.mulPose(Axis.YP.rotation(-side * angle));
                int s = side;
                draw(pose, nodes, m -> wing(m, wings, s, color));
                pose.popPose();
            }
        }

        int halo = Settings.get(data, Settings.HALO);
        if (halo > 0) {
            pose.pushPose();
            getParentModel().head.translateAndRotate(pose);
            float bob = (float) Math.sin(age * 0.1f) * 0.03f;
            pose.translate(0, halo == 3 ? -0.52f : -0.72f + bob, 0);
            pose.mulPose(Axis.YP.rotation(age * 0.05f));
            draw(pose, nodes, m -> halo(m, halo, color, age));
            pose.popPose();
        }

        if (Settings.get(data, Settings.AURA) == 1) {
            for (int i = 0; i < 4; i++) {
                double a = age * 0.08 + i * Math.PI / 2;
                pose.pushPose();
                pose.translate(Math.cos(a) * 0.8, 0.5 + Math.sin(age * 0.1 + i) * 0.25, Math.sin(a) * 0.8);
                pose.mulPose(Axis.YP.rotation(age * 0.15f));
                draw(pose, nodes, m -> diamond(m, 0.07f, 0.14f, color));
                pose.popPose();
            }
        }
    }

    private interface Mesh {
        void quad(int color, float... xyz);
    }

    private void draw(PoseStack pose, SubmitNodeCollector nodes, Consumer<Mesh> shape) {
        nodes.submitCustomGeometry(pose, RenderTypes.entityTranslucent(TEXTURE), (matrix, buffer) ->
                shape.accept((color, p) -> {
                    for (int i = 0; i < 4; i++) vertex(matrix, buffer, color, p[i * 3], p[i * 3 + 1], p[i * 3 + 2]);
                }));
    }

    private static void vertex(PoseStack.Pose matrix, VertexConsumer buffer, int color, float x, float y, float z) {
        buffer.addVertex(matrix, x, y, z).setColor(color).setUv(0.5f, 0.5f)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(matrix, 0, -1, 0);
    }

    private static int shade(int rgb, float factor, int alpha) {
        int r = Math.min(255, (int) (((rgb >> 16) & 255) * factor));
        int g = Math.min(255, (int) (((rgb >> 8) & 255) * factor));
        int b = Math.min(255, (int) ((rgb & 255) * factor));
        return alpha << 24 | r << 16 | g << 8 | b;
    }

    /** Balken zwischen zwei Punkten in der x/y-Ebene (Knochen, Federkiele). */
    private static void bar(Mesh m, int color, float x1, float y1, float x2, float y2, float t) {
        float dx = x2 - x1, dy = y2 - y1, len = (float) Math.sqrt(dx * dx + dy * dy);
        float nx = -dy / len * t, ny = dx / len * t;
        for (float z : new float[]{-t, t})
            m.quad(color, x1 + nx, y1 + ny, z, x2 + nx, y2 + ny, z, x2 - nx, y2 - ny, z, x1 - nx, y1 - ny, z);
        for (int s = -1; s <= 1; s += 2)
            m.quad(color, x1 + s * nx, y1 + s * ny, -t, x2 + s * nx, y2 + s * ny, -t,
                    x2 + s * nx, y2 + s * ny, t, x1 + s * nx, y1 + s * ny, t);
    }

    private static void wing(Mesh m, int type, int s, int color) {
        switch (type) {
            case 1 -> { // Engel: drei Reihen Federn
                for (int row = 0; row < 3; row++) {
                    int count = 9 - row * 2;
                    for (int i = 0; i < count; i++) {
                        float t = i / (float) count;
                        float x = s * (0.08f + t * (0.95f - row * 0.2f));
                        float y = -0.1f - (float) Math.sin(t * 2.6f) * 0.32f + row * 0.02f;
                        float len = 0.55f - row * 0.13f + t * 0.15f, z = row * 0.015f;
                        m.quad(shade(color, 1 - row * 0.1f - (i % 2) * 0.08f, 255),
                                x, y, z, x + s * 0.13f, y - 0.03f, z,
                                x + s * (0.16f + t * 0.2f), y + len, z, x + s * (0.07f + t * 0.2f), y + len + 0.06f, z);
                    }
                }
            }
            case 2, 4 -> { // Dämon und Drache: Knochen mit Flughaut
                float size = type == 4 ? 1.35f : 1;
                float[][] tips = {{1.1f, -0.25f}, {0.95f, 0.3f}, {0.65f, 0.55f}, {0.35f, 0.5f}, {0.05f, 0.35f}};
                float ex = s * 0.45f * size, ey = -0.45f * size;
                for (int i = 0; i < tips.length - 1; i++) {
                    float ax = s * tips[i][0] * size, ay = tips[i][1] * size;
                    float bx = s * tips[i + 1][0] * size, by = tips[i + 1][1] * size;
                    float cx = (ax + bx) / 2 * 0.82f + ex * 0.18f, cy = (ay + by) / 2 * 0.82f + ey * 0.18f;
                    m.quad(shade(color, 0.75f, 225), ex, ey, 0, ax, ay, 0, cx, cy, 0, bx, by, 0);
                    bar(m, shade(color, 0.4f, 255), ex, ey, ax, ay, 0.018f);
                }
                bar(m, shade(color, 0.4f, 255), 0, 0, ex, ey, 0.035f);
                if (type == 4) bar(m, 0xFFEEE8D5, ex, ey, ex + s * 0.08f, ey - 0.2f, 0.025f);
            }
            case 3 -> { // Schmetterling
                m.quad(shade(color, 1, 230), 0, 0, 0, s * 0.35f, -0.65f, 0, s * 0.95f, -0.55f, 0, s * 0.75f, 0.05f, 0);
                m.quad(shade(color, 0.7f, 230), 0, 0.05f, 0, s * 0.7f, 0.15f, 0, s * 0.55f, 0.65f, 0, s * 0.15f, 0.5f, 0);
                for (float[] dot : new float[][]{{0.65f, -0.4f}, {0.45f, -0.2f}, {0.42f, 0.35f}}) {
                    for (float z : new float[]{-0.008f, 0.008f})
                        m.quad(0xFFFFFFFF, s * dot[0], dot[1] - 0.07f, z, s * (dot[0] + 0.07f), dot[1], z,
                                s * dot[0], dot[1] + 0.07f, z, s * (dot[0] - 0.07f), dot[1], z);
                }
                bar(m, 0xFF222222, 0, 0, s * 0.35f, -0.65f, 0.012f);
            }
            default -> { // Kristall: schwebende Splitter
                for (int i = 0; i < 5; i++) {
                    float a = -0.7f + i * 0.4f, c = (float) Math.cos(a), d = (float) Math.sin(a);
                    float x1 = s * c * 0.2f, y1 = d * 0.2f, x2 = s * c * (1.05f - i * 0.1f), y2 = d * (1.05f - i * 0.1f);
                    float mx = (x1 + x2) / 2, my = (y1 + y2) / 2;
                    m.quad(shade(color, 1.3f - i * 0.12f, 200), x1, y1, 0, mx + s * d * 0.09f, my - c * 0.09f, 0.04f,
                            x2, y2, 0, mx - s * d * 0.09f, my + c * 0.09f, -0.04f);
                }
            }
        }
    }

    private static void halo(Mesh m, int type, int color, float age) {
        if (type == 4) { // kreisende Sterne
            for (int i = 0; i < 5; i++) {
                double a = i * Math.PI * 2 / 5;
                float x = (float) Math.cos(a) * 0.38f, z = (float) Math.sin(a) * 0.38f;
                float y = (float) Math.sin(age * 0.15 + i) * 0.04f, r = 0.08f;
                m.quad(shade(color, 1.2f, 255), x, y - r, z, x + r * 0.3f, y, z, x, y + r, z, x - r * 0.3f, y, z);
                m.quad(shade(color, 1.2f, 255), x - r, y, z, x, y - r * 0.3f, z, x + r, y, z, x, y + r * 0.3f, z);
            }
            return;
        }
        int rings = type == 2 ? 2 : 1;
        for (int ring = 0; ring < rings; ring++) {
            float outer = type == 3 ? 0.29f : 0.34f - ring * 0.12f, inner = outer - 0.06f, y = -ring * 0.09f;
            for (int i = 0; i < 24; i++) {
                double a = i * Math.PI / 12, b = (i + 1) * Math.PI / 12;
                float c1 = (float) Math.cos(a), s1 = (float) Math.sin(a), c2 = (float) Math.cos(b), s2 = (float) Math.sin(b);
                int col = shade(color, i % 2 == 0 ? 1.15f : 0.95f, 255);
                m.quad(col, c1 * outer, y, s1 * outer, c2 * outer, y, s2 * outer, c2 * inner, y, s2 * inner, c1 * inner, y, s1 * inner);
                m.quad(col, c1 * outer, y, s1 * outer, c2 * outer, y, s2 * outer, c2 * outer, y + 0.045f, s2 * outer, c1 * outer, y + 0.045f, s1 * outer);
                if (type == 3 && i % 4 == 0) { // Zacken der Krone
                    float tx = (c1 + c2) / 2 * outer, tz = (s1 + s2) / 2 * outer;
                    m.quad(col, c1 * outer, y, s1 * outer, tx, y - 0.16f, tz, tx, y - 0.16f, tz, c2 * outer, y, s2 * outer);
                }
            }
        }
    }

    private static void diamond(Mesh m, float r, float h, int color) {
        float[][] p = {{r, 0}, {0, r}, {-r, 0}, {0, -r}};
        for (int i = 0; i < 4; i++) {
            float[] a = p[i], b = p[(i + 1) % 4];
            int col = shade(color, 0.8f + i * 0.15f, 220);
            m.quad(col, 0, -h, 0, a[0], 0, a[1], b[0], 0, b[1], 0, -h, 0);
            m.quad(col, 0, h, 0, b[0], 0, b[1], a[0], 0, a[1], 0, h, 0);
        }
    }
}
