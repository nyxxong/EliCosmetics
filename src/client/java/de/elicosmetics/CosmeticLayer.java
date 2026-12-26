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
        int emote = EliCosmetics.emoteFor(state.id);
        float time = state.ageInTicks;
        if (emote == 1) draw(pose, nodes, m -> car(m, time));
        if (emote == 2) draw(pose, nodes, m -> money(m, time));
        if (data == 0) return;
        int color = Settings.COLORS[Settings.get(data, Settings.COLOR)];
        float age = state.ageInTicks;

        int wings = Settings.get(data, Settings.WINGS);
        if (wings > 0) {
            // Das Tempo ist fest: ein veränderliches Tempo würde beim Laufen die Phase springen lassen
            boolean insect = wings == 3 || wings == 6;
            float speed = insect ? 0.45f : 0.13f;
            float move = Math.min(state.walkAnimationSpeed, 1);
            float angle = 0.5f + (float) Math.sin(age * speed) * ((insect ? 0.4f : 0.22f) + move * 0.12f);
            float flex = (float) Math.sin(age * speed - 1.2f) * 0.14f;
            for (int side = -1; side <= 1; side += 2) {
                pose.pushPose();
                getParentModel().body.translateAndRotate(pose);
                pose.translate(side * 0.06f, 0.22f, 0.16f);
                pose.mulPose(Axis.YP.rotation(-side * angle));
                int s = side;
                draw(pose, nodes, m -> wing(bend(m, flex), wings, s, color, age));
                pose.popPose();
            }
        }

        int cape = Settings.get(data, Settings.CAPE);
        if (cape > 0) {
            pose.pushPose();
            getParentModel().body.translateAndRotate(pose);
            pose.translate(0, 0, 0.14f);
            float move = Math.min(state.walkAnimationSpeed, 1);
            draw(pose, nodes, m -> cape(m, cape, color, age, move));
            pose.popPose();
        }

        int hat = Settings.get(data, Settings.HAT);
        if (hat > 0) {
            pose.pushPose();
            getParentModel().head.translateAndRotate(pose);
            draw(pose, nodes, m -> hat(m, hat, color));
            pose.popPose();
        }

        int halo = Settings.get(data, Settings.HALO);
        if (halo > 0) {
            pose.pushPose();
            getParentModel().head.translateAndRotate(pose);
            float bob = (float) Math.sin(age * 0.1f) * 0.03f;
            // Über Hüten etwas höher schweben, die Krone sitzt oben auf dem Kopf
            float height = halo == 3 ? -0.56f : -0.72f + bob;
            if (hat == 1 || hat == 2 || hat == 5) height -= 0.5f;
            pose.translate(0, height, 0);
            if (halo != 3) pose.mulPose(Axis.YP.rotation(age * 0.05f));
            draw(pose, nodes, m -> halo(m, halo, color, age));
            pose.popPose();
        }

        int aura = Settings.get(data, Settings.AURA);
        if (aura > 0) draw(pose, nodes, m -> aura(m, aura, color, age));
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

    /** Biegt die Flügelspitzen nach, damit die Bewegung weich wirkt. */
    private static Mesh bend(Mesh m, float flex) {
        return (color, p) -> {
            float[] q = p.clone();
            for (int i = 0; i < 12; i += 3) q[i + 2] += flex * q[i] * q[i];
            m.quad(color, q);
        };
    }

    /** Spitz zulaufende Feder mit hellem Kiel. */
    private static void feather(Mesh m, int color, float x, float y, float tx, float ty, float w, float z) {
        float dx = tx - x, dy = ty - y, len = (float) Math.sqrt(dx * dx + dy * dy);
        float nx = -dy / len * w, ny = dx / len * w, mx = x + dx * 0.65f, my = y + dy * 0.65f;
        m.quad(color, x, y, z, mx + nx, my + ny, z, tx, ty, z, mx - nx, my - ny, z);
        m.quad(shade(color & 0xFFFFFF, 1.25f, 255), x, y, z + 0.004f, x + dx * 0.8f + nx * 0.1f, y + dy * 0.8f + ny * 0.1f, z + 0.004f,
                x + dx * 0.85f, y + dy * 0.85f, z + 0.004f, x + dx * 0.8f - nx * 0.1f, y + dy * 0.8f - ny * 0.1f, z + 0.004f);
    }

    private static void wing(Mesh m, int type, int s, int color, float age) {
        switch (type) {
            case 1, 7 -> { // Engel und Phönix
                for (int row = 0; row < 3; row++) {
                    int count = 13 - row * 3;
                    for (int i = 0; i < count; i++) {
                        float t = i / (float) (count - 1);
                        float x = s * (0.06f + t * (1.0f - row * 0.25f));
                        float y = -0.08f - (float) Math.sin(t * 2.5f) * 0.36f + row * 0.03f;
                        float len = 0.5f - row * 0.12f + t * 0.28f;
                        int col = shade(color, 1 - row * 0.1f - (i % 2) * 0.07f, 255);
                        float flutter = 0;
                        if (type == 7) { // Flammen: unten heller und in Bewegung
                            col = shade(row == 0 ? 0xE8361B : row == 1 ? 0xFF8A1F : 0xFFD83D, 1 - (i % 2) * 0.1f, 235);
                            flutter = (float) Math.sin(age * 0.3f + i) * 0.04f;
                        }
                        feather(m, col, x, y, x + s * (0.1f + t * 0.35f) + flutter, y + len, 0.065f, row * 0.018f);
                    }
                }
                bar(m, shade(color, 0.8f, 255), 0, 0, s * 0.5f, -0.45f, 0.03f);
            }
            case 2, 4 -> { // Dämon und Drache: Knochen mit Flughaut und Krallen
                float size = type == 4 ? 1.35f : 1;
                float[][] tips = {{1.15f, -0.35f}, {1.05f, 0.25f}, {0.75f, 0.6f}, {0.4f, 0.55f}, {0.05f, 0.4f}};
                float ex = s * 0.45f * size, ey = -0.45f * size;
                int bone = shade(color, 0.35f, 255);
                for (int i = 0; i < tips.length - 1; i++) {
                    float ax = s * tips[i][0] * size, ay = tips[i][1] * size;
                    float bx = s * tips[i + 1][0] * size, by = tips[i + 1][1] * size;
                    float cx = (ax + bx) / 2 * 0.78f + ex * 0.22f, cy = (ay + by) / 2 * 0.78f + ey * 0.22f;
                    m.quad(shade(color, 0.8f - i * 0.07f, 235), ex, ey, 0, ax, ay, 0, cx, cy, 0, bx, by, 0);
                    bar(m, bone, ex, ey, ax, ay, 0.017f);
                    bar(m, 0xFFEEE8D5, ax, ay, ax + s * 0.04f, ay + 0.09f, 0.008f);
                }
                bar(m, bone, 0, 0, ex, ey, 0.04f);
                bar(m, 0xFFEEE8D5, ex, ey, ex + s * 0.08f, ey - 0.2f, 0.022f);
            }
            case 3, 6 -> { // Schmetterling und Fee
                int a = type == 6 ? 140 : 240;
                float[][][] parts = {
                        {{0, 0}, {0.3f, -0.62f}, {0.75f, -0.75f}, {1.0f, -0.45f}},
                        {{0, 0}, {1.0f, -0.45f}, {0.88f, -0.08f}, {0.55f, 0.06f}},
                        {{0, 0.05f}, {0.68f, 0.14f}, {0.66f, 0.5f}, {0.36f, 0.66f}},
                        {{0, 0.05f}, {0.36f, 0.66f}, {0.15f, 0.55f}, {0.04f, 0.3f}}};
                for (int k = 0; k < parts.length; k++) {
                    float[][] q = parts[k];
                    for (int layer = 0; layer < 2; layer++) { // außen dunkler Rand, innen Farbe
                        float f = layer == 0 ? 1 : 0.8f, z = layer * 0.006f;
                        float cx = (q[1][0] + q[2][0] + q[3][0]) / 4, cy = (q[0][1] + q[1][1] + q[2][1] + q[3][1]) / 4;
                        float[] v = new float[12];
                        for (int i = 0; i < 4; i++) {
                            v[i * 3] = s * (cx + (q[i][0] - cx) * f);
                            v[i * 3 + 1] = cy + (q[i][1] - cy) * f;
                            v[i * 3 + 2] = z;
                        }
                        m.quad(shade(color, layer == 0 ? 0.35f : k < 2 ? 1.1f : 0.8f, a), v);
                    }
                }
                for (float[] dot : new float[][]{{0.7f, -0.5f}, {0.5f, -0.25f}, {0.42f, 0.38f}}) {
                    for (float z : new float[]{-0.01f, 0.016f})
                        m.quad(shade(0xFFFFFF, 1, a), s * dot[0], dot[1] - 0.06f, z, s * (dot[0] + 0.06f), dot[1], z,
                                s * dot[0], dot[1] + 0.06f, z, s * (dot[0] - 0.06f), dot[1], z);
                }
            }
            default -> { // Kristall: schwebende Splitter
                for (int i = 0; i < 6; i++) {
                    float a = -0.8f + i * 0.36f, c = (float) Math.cos(a), d = (float) Math.sin(a);
                    float f = (float) Math.sin(age * 0.1f + i) * 0.04f;
                    float x1 = s * c * (0.22f + f), y1 = d * 0.22f, x2 = s * c * (1.15f - i * 0.1f + f), y2 = d * (1.15f - i * 0.1f);
                    float mx = (x1 + x2) / 2, my = (y1 + y2) / 2, ox = s * d * 0.09f, oy = -c * 0.09f;
                    m.quad(shade(color, 1.35f - i * 0.1f, 215), x1, y1, 0, mx + ox, my + oy, 0.05f, x2, y2, 0, mx, my, 0.02f);
                    m.quad(shade(color, 0.8f, 215), x1, y1, 0, mx, my, 0.02f, x2, y2, 0, mx - ox, my - oy, -0.05f);
                }
            }
        }
    }

    /** Offene Luxus-Limousine. y = 1.5 ist der Boden, -z ist vorne. */
    private static void car(Mesh m, float age) {
        int paint = 0x15151C, chrome = 0xD8DCE4, seat = 0x8A2B2B;
        box(m, paint, -0.62f, 1.18f, -2.0f, 0.62f, 1.32f, 1.15f);
        box(m, paint, -0.58f, 0.84f, -2.0f, 0.58f, 1.18f, -0.55f); // lange Haube
        box(m, paint, -0.62f, 0.78f, 0.42f, 0.62f, 1.18f, 1.15f);
        for (int s = -1; s <= 1; s += 2) {
            box(m, paint, s * 0.5f, 0.84f, -0.55f, s * 0.62f, 1.18f, 0.42f);
            box(m, chrome, s * 0.62f, 1.0f, -2.0f, s * 0.635f, 1.04f, 1.15f);
            box(m, 0xFFF4C0, s * 0.3f, 0.92f, -2.03f, s * 0.48f, 1.05f, -2.0f);
            box(m, 0xE0252F, s * 0.4f, 0.9f, 1.15f, s * 0.56f, 1.0f, 1.17f);
            box(m, chrome, s * 0.52f, 0.5f, -0.57f, s * 0.56f, 0.84f, -0.53f);
            for (float z : new float[]{-1.45f, 0.72f}) wheel(m, s * 0.66f, z, age);
        }
        box(m, 0x88CCEE, -0.52f, 0.54f, -0.56f, 0.52f, 0.82f, -0.54f);
        box(m, seat, -0.45f, 0.78f, -0.3f, 0.45f, 0.86f, 0.3f);
        box(m, seat, -0.45f, 0.3f, 0.3f, 0.45f, 0.86f, 0.42f);
        box(m, chrome, -0.62f, 1.2f, -2.07f, 0.62f, 1.3f, -2.0f);
        box(m, chrome, -0.62f, 1.2f, 1.15f, 0.62f, 1.3f, 1.22f);
    }

    private static void wheel(Mesh m, float x, float z, float age) {
        for (int i = 0; i < 12; i++) {
            double a = i * Math.PI / 6, b = (i + 1) * Math.PI / 6;
            float c1 = (float) Math.cos(a), s1 = (float) Math.sin(a), c2 = (float) Math.cos(b), s2 = (float) Math.sin(b);
            m.quad(0xFF0C0C0C, x, 1.22f + s1 * 0.28f, z + c1 * 0.28f, x, 1.22f + s2 * 0.28f, z + c2 * 0.28f,
                    x, 1.22f + s2 * 0.17f, z + c2 * 0.17f, x, 1.22f + s1 * 0.17f, z + c1 * 0.17f);
            m.quad(i % 2 == 0 ? 0xFFD8DCE4 : 0xFF8A909A, x, 1.22f, z, x, 1.22f + s1 * 0.17f, z + c1 * 0.17f,
                    x, 1.22f + s2 * 0.17f, z + c2 * 0.17f, x, 1.22f, z);
        }
    }

    /** Geldscheine fliegen nach vorne und segeln zu Boden. */
    private static void money(Mesh m, float age) {
        for (int i = 0; i < 24; i++) {
            float t = (age * 0.035f + i / 24f) % 1, spread = (float) Math.sin(i * 12.9f);
            float x = spread * t * 1.2f, z = -0.45f - t * (1.1f + (i % 5) * 0.2f);
            float y = 0.3f - (float) Math.sin(t * 3.14f) * 0.5f + t * t * 1.15f;
            float a = age * 0.3f + i, w = (float) Math.cos(a) * 0.14f, d = (float) Math.sin(a) * 0.14f;
            m.quad(0xFF4FA860, x - w, y, z - d, x + w, y, z + d, x + w, y + 0.12f, z + d, x - w, y + 0.12f, z - d);
            m.quad(0xFFD9F2D0, x - w * 0.3f, y + 0.03f, z - d * 0.3f - 0.003f, x + w * 0.3f, y + 0.03f, z + d * 0.3f - 0.003f,
                    x + w * 0.3f, y + 0.09f, z + d * 0.3f - 0.003f, x - w * 0.3f, y + 0.09f, z - d * 0.3f - 0.003f);
        }
    }

    private static void box(Mesh m, int c, float x1, float y1, float z1, float x2, float y2, float z2) {
        m.quad(shade(c, 1.1f, 255), x1, y1, z1, x2, y1, z1, x2, y1, z2, x1, y1, z2);
        m.quad(shade(c, 0.6f, 255), x1, y2, z1, x2, y2, z1, x2, y2, z2, x1, y2, z2);
        m.quad(shade(c, 0.95f, 255), x1, y1, z1, x2, y1, z1, x2, y2, z1, x1, y2, z1);
        m.quad(shade(c, 0.85f, 255), x1, y1, z2, x2, y1, z2, x2, y2, z2, x1, y2, z2);
        m.quad(shade(c, 0.75f, 255), x1, y1, z1, x1, y1, z2, x1, y2, z2, x1, y2, z1);
        m.quad(shade(c, 0.8f, 255), x2, y1, z1, x2, y1, z2, x2, y2, z2, x2, y2, z1);
    }

    private static void cone(Mesh m, int c, float r, float base, float tip, float tipX, boolean stripes) {
        for (int i = 0; i < 12; i++) {
            double a = i * Math.PI / 6, b = (i + 1) * Math.PI / 6;
            int col = shade(stripes && i % 2 == 0 ? 0xFFFFFF : c, 0.75f + (i % 3) * 0.12f, 255);
            m.quad(col, (float) Math.cos(a) * r, base, (float) Math.sin(a) * r, (float) Math.cos(b) * r, base,
                    (float) Math.sin(b) * r, tipX, tip, 0, tipX, tip, 0);
        }
    }

    private static void hat(Mesh m, int type, int color) {
        float top = -0.54f; // Oberkante der Haarschicht
        switch (type) {
            case 1 -> {
                box(m, 0x1C1C22, -0.36f, top - 0.04f, -0.36f, 0.36f, top, 0.36f);
                box(m, 0x26262E, -0.22f, top - 0.45f, -0.22f, 0.22f, top - 0.04f, 0.22f);
                box(m, color, -0.23f, top - 0.13f, -0.23f, 0.23f, top - 0.04f, 0.23f);
            }
            case 2 -> {
                cone(m, color, 0.22f, top, top - 0.48f, 0, true);
                box(m, 0xFFFFFF, -0.05f, top - 0.54f, -0.05f, 0.05f, top - 0.45f, 0.05f);
            }
            case 3, 4 -> {
                for (int s = -1; s <= 1; s += 2) {
                    if (type == 3) {
                        m.quad(shade(color, 1, 255), s * 0.08f, top, 0, s * 0.3f, top, 0, s * 0.25f, top - 0.22f, 0, s * 0.25f, top - 0.22f, 0);
                        m.quad(0xFFFFB6C9, s * 0.13f, top, -0.006f, s * 0.26f, top, -0.006f, s * 0.235f, top - 0.14f, -0.006f, s * 0.235f, top - 0.14f, -0.006f);
                    } else {
                        bar(m, shade(color, 0.8f, 255), s * 0.2f, top + 0.04f, s * 0.33f, top - 0.1f, 0.045f);
                        bar(m, shade(color, 1.1f, 255), s * 0.33f, top - 0.1f, s * 0.31f, top - 0.24f, 0.028f);
                        bar(m, 0xFFEEE8D5, s * 0.31f, top - 0.24f, s * 0.24f, top - 0.33f, 0.012f);
                    }
                }
            }
            default -> {
                box(m, color, -0.4f, top - 0.03f, -0.4f, 0.4f, top, 0.4f);
                cone(m, color, 0.26f, top - 0.03f, top - 0.6f, 0.14f, false);
                box(m, 0xFFD700, -0.04f, top - 0.2f, -0.25f, 0.04f, top - 0.12f, -0.2f);
            }
        }
    }

    private static void cape(Mesh m, int type, int color, float age, float move) {
        int rows = 10;
        float lift = 0.12f + move * 0.8f, y = 0.02f, z = 0;
        for (int row = 0; row < rows; row++) {
            float wave = (float) Math.sin(age * 0.15f - row * 0.6f) * 0.06f * (row / (float) rows);
            float ny = y + 0.1f * (float) Math.cos(lift), nz = z + 0.1f * (float) Math.sin(lift) + wave * 0.3f;
            for (int col = 0; col < 6; col++) {
                float x1 = -0.27f + col * 0.09f, x2 = x1 + 0.09f;
                int c = switch (type) {
                    case 2 -> shade(col % 2 == 0 ? color : 0xF5F5F5, 1, 255);
                    case 3 -> shade(color, 1.3f - row * 0.09f, 255);
                    case 4 -> 0xFF000000 | java.awt.Color.HSBtoRGB((row * 0.08f + age * 0.01f) % 1, 0.8f, 1);
                    default -> shade(color, row == rows - 1 ? 0.6f : 1, 255);
                };
                m.quad(c, x1, y, z, x2, y, z, x2, ny, nz, x1, ny, nz);
            }
            y = ny;
            z = nz;
        }
    }

    /** Flaches Zeichen, als Kreuz aus zwei Ebenen, damit man es von jeder Seite sieht. */
    private static void spark(Mesh m, int c, float x, float y, float z, float r) {
        m.quad(c, x - r, y, z, x, y - r, z, x + r, y, z, x, y + r, z);
        m.quad(c, x, y, z - r, x, y - r, z, x, y, z + r, x, y + r, z);
    }

    private static void aura(Mesh m, int type, int color, float age) {
        switch (type) {
            case 1 -> {
                for (int i = 0; i < 6; i++) {
                    float a = age * 0.08f + i * 1.047f, x = (float) Math.cos(a) * 0.85f, z = (float) Math.sin(a) * 0.85f;
                    float y = 0.6f + (float) Math.sin(age * 0.1f + i * 2) * 0.3f;
                    diamond(move(m, x, y, z), 0.08f, 0.17f, color);
                }
            }
            case 2 -> { // Spirale, die nach oben steigt
                for (int i = 0; i < 36; i++) {
                    float t = (i / 36f + age * 0.012f) % 1, a = t * 12.57f + (i % 2) * 3.14f;
                    float r = 0.75f - t * 0.25f;
                    spark(m, shade(color, 1.3f, 255), (float) Math.cos(a) * r, 1.45f - t * 1.9f, (float) Math.sin(a) * r,
                            0.015f + (float) Math.sin(t * 3.14f) * 0.035f);
                }
            }
            case 3 -> { // drei Ringe, die auf und ab fahren
                for (int k = 0; k < 3; k++) {
                    float y = 0.55f + (float) Math.sin(age * 0.07f + k * 2.1f) * 0.8f, spin = age * (k % 2 == 0 ? 0.06f : -0.06f);
                    for (int i = 0; i < 16; i++) {
                        float a = spin + i * 0.3927f, b = a + (i % 2 == 0 ? 0.3f : 0.15f), r = 0.7f, in = 0.62f;
                        float c1 = (float) Math.cos(a), s1 = (float) Math.sin(a), c2 = (float) Math.cos(b), s2 = (float) Math.sin(b);
                        m.quad(shade(color, 1.15f, 210), c1 * r, y, s1 * r, c2 * r, y, s2 * r, c2 * in, y, s2 * in, c1 * in, y, s1 * in);
                    }
                }
            }
            case 4 -> {
                for (int i = 0; i < 9; i++) {
                    float t = (i / 9f + age * 0.01f) % 1, a = i * 2.4f + age * 0.02f, s = 0.05f + (float) Math.sin(t * 3.14f) * 0.04f;
                    float x = (float) Math.cos(a) * 0.75f, z = (float) Math.sin(a) * 0.75f, y = 1.4f - t * 1.8f;
                    for (int h = -1; h <= 1; h += 2)
                        m.quad(shade(color, 1.1f, 255), x, y - s * 0.3f, z, x + h * s * 0.6f, y - s, z, x + h * s * 1.2f, y - s * 0.2f, z, x, y + s, z);
                }
            }
            default -> { // Blitze, die alle paar Ticks springen
                int frame = (int) (age / 3);
                for (int i = 0; i < 5; i++) {
                    float a = (frame * 7 + i * 13) * 0.9f, x = (float) Math.cos(a) * 0.65f, z = (float) Math.sin(a) * 0.65f;
                    float y = ((frame * 5 + i * 3) % 11) * 0.14f - 0.2f;
                    Mesh at = move(m, x, 0, z);
                    bar(at, shade(color, 1.4f, 255), -0.05f, y, 0.06f, y + 0.14f, 0.012f);
                    bar(at, shade(color, 1.4f, 255), 0.06f, y + 0.14f, -0.03f, y + 0.2f, 0.012f);
                    bar(at, shade(color, 1.4f, 255), -0.03f, y + 0.2f, 0.05f, y + 0.36f, 0.012f);
                }
            }
        }
    }

    private static Mesh move(Mesh m, float x, float y, float z) {
        return (color, p) -> {
            float[] q = p.clone();
            for (int i = 0; i < 12; i += 3) {
                q[i] += x;
                q[i + 1] += y;
                q[i + 2] += z;
            }
            m.quad(color, q);
        };
    }

    private static void halo(Mesh m, int type, int color, float age) {
        if (type == 3) { // Krone: Band sitzt auf dem Kopf, Zacken zeigen nach oben
            for (int i = 0; i < 16; i++) {
                double a = i * Math.PI / 8, b = (i + 1) * Math.PI / 8;
                float x1 = (float) Math.cos(a) * 0.29f, z1 = (float) Math.sin(a) * 0.29f;
                float x2 = (float) Math.cos(b) * 0.29f, z2 = (float) Math.sin(b) * 0.29f;
                int col = shade(color, i % 2 == 0 ? 1.1f : 0.85f, 255);
                m.quad(col, x1, 0, z1, x2, 0, z2, x2, -0.1f, z2, x1, -0.1f, z1);
                if (i % 2 == 0) {
                    float tx = (x1 + x2) / 2, tz = (z1 + z2) / 2;
                    m.quad(col, x1, -0.1f, z1, x2, -0.1f, z2, tx, -0.24f, tz, tx, -0.24f, tz);
                    spark(m, 0xFFFFFFFF, tx, -0.25f, tz, 0.025f);
                    spark(m, 0xFFE0252F, tx * 1.04f, -0.05f, tz * 1.04f, 0.028f);
                }
            }
            return;
        }
        if (type == 5) { // Atom: drei gekreuzte Bahnen mit Elektronen
            for (int k = 0; k < 3; k++) {
                for (int i = 0; i < 25; i++) {
                    float a = i == 24 ? age * 0.2f + k * 2 : i * 0.2618f, tilt = k * 1.047f;
                    float x = (float) Math.cos(a) * 0.36f, d = (float) Math.sin(a) * 0.16f;
                    spark(m, shade(i == 24 ? 0xFFFFFF : color, 1, 255), x * (float) Math.cos(tilt), d,
                            x * (float) Math.sin(tilt), i == 24 ? 0.045f : 0.014f);
                }
            }
            return;
        }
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
            float outer = 0.34f - ring * 0.12f, inner = outer - 0.06f, y = -ring * 0.09f;
            for (int i = 0; i < 24; i++) {
                double a = i * Math.PI / 12, b = (i + 1) * Math.PI / 12;
                float c1 = (float) Math.cos(a), s1 = (float) Math.sin(a), c2 = (float) Math.cos(b), s2 = (float) Math.sin(b);
                int col = shade(color, i % 2 == 0 ? 1.15f : 0.95f, 255);
                m.quad(col, c1 * outer, y, s1 * outer, c2 * outer, y, s2 * outer, c2 * inner, y, s2 * inner, c1 * inner, y, s1 * inner);
                m.quad(col, c1 * outer, y, s1 * outer, c2 * outer, y, s2 * outer, c2 * outer, y + 0.045f, s2 * outer, c1 * outer, y + 0.045f, s1 * outer);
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
