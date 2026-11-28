package com.groth.android.videotoserver.views.touchfield;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.Locale;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33)
public class TouchPointTest {

    private static final float EPSILON = 0.001f;

    @Test
    public void constructor_storesPositionAndTime() {
        TouchPoint point = new TouchPoint(12.5f, -3.25f, 1234L);

        assertEquals(12.5f, point.x, EPSILON);
        assertEquals(-3.25f, point.y, EPSILON);
        assertEquals(1234L, point.getTouchTime());
    }

    @Test
    public void defaultTimeConstructor_usesCurrentTime() {
        long before = System.currentTimeMillis();

        TouchPoint point = new TouchPoint(1f, 2f);

        long after = System.currentTimeMillis();
        assertEquals(1f, point.x, EPSILON);
        assertEquals(2f, point.y, EPSILON);
        assertTrue(point.getTouchTime() >= before && point.getTouchTime() <= after);
    }

    @Test
    public void spaceDistanceTo_computesEuclideanDistance() {
        TouchPoint point = new TouchPoint(0f, 0f, 0L);
        TouchPoint other = new TouchPoint(3f, 4f, 0L);

        assertEquals(5.0, point.spaceDistanceTo(other), 0.0001);
    }

    @Test
    public void timeDistanceTo_isAbsoluteDifference() {
        TouchPoint point = new TouchPoint(0f, 0f, 1000L);
        TouchPoint later = new TouchPoint(0f, 0f, 1600L);

        assertEquals(600.0, point.timeDistanceTo(later), 0.0001);
        assertEquals(600.0, later.timeDistanceTo(point), 0.0001);
    }

    @Test
    public void getVectorFrom_subtractsOtherPosition() {
        TouchPoint point = new TouchPoint(150f, 120f, 0L);
        TouchPoint origin = new TouchPoint(100f, 100f, 0L);

        TouchPoint vector = point.getVectorFrom(origin);

        assertEquals(50f, vector.x, EPSILON);
        assertEquals(20f, vector.y, EPSILON);
    }

    @Test
    public void setTouchTime_replacesTimestamp() {
        TouchPoint point = new TouchPoint(0f, 0f, 1000L);

        point.setTouchTime(2000L);

        assertEquals(2000L, point.getTouchTime());
    }

    @Test
    public void toString_formatsPosition() {
        Locale originalLocale = Locale.getDefault();
        try {
            Locale.setDefault(Locale.US);
            TouchPoint point = new TouchPoint(1.25f, -2.5f, 0L);

            assertEquals("(1.3, -2.5)", point.toString());
        } finally {
            Locale.setDefault(originalLocale);
        }
    }
}
