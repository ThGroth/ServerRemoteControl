package com.groth.android.videotoserver.views.touchfield;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33)
public class TouchStateTest {

    private static final long START_TIME = 1000L;
    private static final float EPSILON = 0.001f;

    private TouchState state;

    @Before
    public void setUp() {
        state = new TouchState();
    }

    @Test
    public void newState_hasNoTouchTypeAndStartsAtOrigin() {
        assertEquals(TouchType.NONE, state.getTouchType());
        assertEquals(0f, state.getStartFingerPosition().x, EPSILON);
        assertEquals(0f, state.getStartFingerPosition().y, EPSILON);
        assertEquals(0f, state.getCurrentFingerPosition().x, EPSILON);
        assertEquals(0f, state.getCurrentFingerPosition().y, EPSILON);
    }

    @Test
    public void touchStart_copiesCurrentPositionAndTime() {
        state.setCurrentFingerPosition(new TouchPoint(100f, 200f, START_TIME));

        state.touch_start();

        assertEquals(100f, state.getStartFingerPosition().x, EPSILON);
        assertEquals(200f, state.getStartFingerPosition().y, EPSILON);
        assertEquals(START_TIME, state.getStartFingerPosition().getTouchTime());
    }

    @Test
    public void shortSmallMovement_isSimpleClick() {
        startAt(100f, 100f);
        state.setCurrentFingerPosition(new TouchPoint(105f, 102f, START_TIME + 200L));

        assertTrue(state.computeIsSimpleClick());
        assertFalse(state.computeIsDragStart());
    }

    @Test
    public void longSmallMovement_isDragStart() {
        startAt(100f, 100f);
        state.setCurrentFingerPosition(new TouchPoint(102f, 101f, START_TIME + 601L));

        assertTrue(state.computeIsDragStart());
    }

    @Test
    public void longSmallMovement_isStillAClickOnRelease() {
        startAt(100f, 100f);
        state.setCurrentFingerPosition(new TouchPoint(102f, 101f, START_TIME + 601L));

        assertTrue(state.computeIsSimpleClick());
    }

    @Test
    public void longTapWithoutMovement_isAClick() {
        startAt(100f, 100f);
        state.setCurrentFingerPosition(new TouchPoint(100f, 100f, START_TIME + 2000L));

        // computeIsDragStart() is only consulted while the finger is moving. Releasing
        // without a drag still counts as a click.
        assertTrue(state.computeIsSimpleClick());
    }

    @Test
    public void largeMovement_isNeitherClickNorDragStart() {
        startAt(100f, 100f);
        state.setCurrentFingerPosition(new TouchPoint(120f, 120f, START_TIME + 100L));

        assertFalse(state.computeIsSimpleClick());
        assertFalse(state.computeIsDragStart());
    }

    @Test
    public void movementExactlyAtTolerance_isNotAClickOrDragStart() {
        startAt(100f, 100f);
        state.setCurrentFingerPosition(new TouchPoint(110f, 100f, START_TIME + 100L));

        assertFalse(state.computeIsSimpleClick());
        assertFalse(state.computeIsDragStart());
    }

    @Test
    public void durationAtDragTime_isAClickButNotADragStart() {
        startAt(100f, 100f);
        state.setCurrentFingerPosition(new TouchPoint(100f, 100f, START_TIME + 500L));

        assertTrue(state.computeIsSimpleClick());
        assertFalse(state.computeIsDragStart());
    }

    @Test
    public void customTolerance_isUsedForClickAndDragStart() {
        state = new TouchState(25);
        startAt(100f, 100f);
        state.setCurrentFingerPosition(new TouchPoint(120f, 100f, START_TIME + 100L));

        assertTrue(state.computeIsSimpleClick());
        assertFalse(state.computeIsDragStart());
    }

    @Test
    public void moveVector_isCurrentPositionMinusStartPosition() {
        startAt(100f, 100f);
        state.setCurrentFingerPosition(new TouchPoint(150f, 120f, START_TIME + 100L));

        TouchPoint vector = state.getMoveVector();

        assertEquals(50f, vector.x, EPSILON);
        assertEquals(20f, vector.y, EPSILON);
    }

    @Test
    public void touchUp_resetsTouchType() {
        state.setTouchType(TouchType.MOVE);

        state.touch_up();

        assertEquals(TouchType.NONE, state.getTouchType());
    }

    @Test
    public void setStartToCurrentFingerPosition_copiesPositionAndTime() {
        state.setCurrentFingerPosition(new TouchPoint(42f, 24f, 999L));

        state.setStartToCurrentFingerPosition();

        assertEquals(42f, state.getStartFingerPosition().x, EPSILON);
        assertEquals(24f, state.getStartFingerPosition().y, EPSILON);
        assertEquals(999L, state.getStartFingerPosition().getTouchTime());
    }

    private void startAt(float x, float y) {
        state.setCurrentFingerPosition(new TouchPoint(x, y, START_TIME));
        state.touch_start();
    }
}
