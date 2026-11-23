package dev.bvengo.modcore.client.render;

import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fStack;
import org.joml.Vector2f;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ItemIconRendererTest {
    @Test
    void naturalSizeLeavesCoordinatesUnchanged() {
        assertEquals(new ItemIconPlacement(1, 40, 80), ItemIconPlacement.at(40, 80, 16, 0, 0));
    }

    @Test
    void scalingPreservesTheItemCentreAndOffsets() {
        ItemIconPlacement placement = ItemIconPlacement.at(100, 40, 8, 4, -4);
        Vector2f centre = new Matrix3x2f().scale(placement.scale())
                .transformPosition(placement.x() + 8, placement.y() + 8, new Vector2f());

        assertEquals(112, centre.x);
        assertEquals(44, centre.y);
    }

    @Test
    void matchesSspAtlasRoundingForFractionalScalesAndNegativePositions() {
        for (int x : new int[] {-35, 0, 101}) {
            for (float size : new float[] {1, 10, 16, 23}) {
                float scale = size / 16;
                int expected = (int) ((x + 4 + 8 * (1 - scale)) / scale);

                assertEquals(expected, ItemIconPlacement.at(x, 0, size, 4, 0).x());
            }
        }
    }

    @Test
    void restoresParentPoseAfterNestedDrawingAndFailure() {
        Matrix3x2fStack pose = new Matrix3x2fStack(4);
        pose.translate(20, 30).scale(2);
        Matrix3x2f original = new Matrix3x2f(pose);

        assertThrows(IllegalStateException.class, () -> ItemIconRenderer.withScale(pose, 0.5f, () -> {
            Matrix3x2f outer = new Matrix3x2f(pose);
            ItemIconRenderer.withScale(pose, 2, () -> assertEquals(original, new Matrix3x2f(pose)));
            assertEquals(outer, new Matrix3x2f(pose));
            throw new IllegalStateException("Drawing failed");
        }));

        assertEquals(original, new Matrix3x2f(pose));
    }

    @Test
    void zeroSizeSkipsDrawingAndInvalidDimensionsFail() {
        ItemIconRenderer.draw(null, null, 0, 0, 0, 0, 0);

        for (float size : new float[] {0, -1, Float.NaN, Float.POSITIVE_INFINITY}) {
            assertThrows(IllegalArgumentException.class, () -> ItemIconPlacement.at(0, 0, size, 0, 0));
        }
        assertThrows(IllegalArgumentException.class, () -> ItemIconPlacement.at(0, 0, 16, Float.NaN, 0));
    }
}
