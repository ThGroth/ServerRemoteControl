package com.groth.android.videotoserver.views.touchfield;

public class TouchState {
    private TouchType touchType;
    private TouchPoint currentFingerPosition;
    private TouchPoint startFingerPosition;

    // Default number of pixels that you may move without leaving a click/hold gesture.
    // The view passes in the platform touch slop, which is density dependent.
    private static final double DEFAULT_TOLERANCE = 10;
    // milliseconds how long since when a click becomes a drag
    private static final long DRAG_TIME = 500;

    private final double tolerance;

    public TouchState() {
        this(DEFAULT_TOLERANCE);
    }

    public TouchState(double tolerance) {
        this.tolerance = tolerance;
        startFingerPosition = new TouchPoint(0,0);
        currentFingerPosition = new TouchPoint(0,0);
        touchType = TouchType.NONE;
    }

    public TouchType getTouchType() {
        return touchType;
    }

    public void setTouchType(TouchType touchType) {
        this.touchType = touchType;
    }

    public TouchPoint getCurrentFingerPosition() {
        return currentFingerPosition;
    }

    public void setCurrentFingerPosition(TouchPoint currentFingerPosition) {
        this.currentFingerPosition = currentFingerPosition;
    }

    public TouchPoint getStartFingerPosition() {
        return startFingerPosition;
    }

    public void setStartFingerPosition(TouchPoint startFingerPosition) {
        this.startFingerPosition = startFingerPosition;
    }

    public void setStartToCurrentFingerPosition() {
        startFingerPosition.set(
                new TouchPoint(currentFingerPosition.x, currentFingerPosition.y));
        startFingerPosition.setTouchTime(currentFingerPosition.getTouchTime());
    }

    public void touch_start() {
        /* we will assume it is start of a movement, we can still switch to click if
        it's too short in distance and time later
        setTouchType(TouchType.MOVE);  better without*/
        setStartToCurrentFingerPosition();
    }

    //determine if this is a real movement or just startFingerPosition of dragging.
    public boolean computeIsDragStart()
    {
        return currentFingerPosition.spaceDistanceTo(startFingerPosition) < tolerance
                &&
                currentFingerPosition.timeDistanceTo(startFingerPosition ) > DRAG_TIME ;
    }

    /**
     * True while the finger has not left the tap/click tolerance. Movement within this
     * tolerance is treated as tap jitter and does not move the remote pointer.
     */
    public boolean isWithinTolerance() {
        return currentFingerPosition.spaceDistanceTo(startFingerPosition) < tolerance;
    }

    // A release is a click as long as the finger did not leave the click tolerance.
    // The duration must not matter here: a deliberate/slow tap is still a click.
    // Drags are handled separately by computeIsDragStart() while the finger moves.
    public boolean computeIsSimpleClick()
    {
        return isWithinTolerance();
    }

    public TouchPoint getMoveVector() {
        return currentFingerPosition.getVectorFrom(startFingerPosition);
    }

    public void touch_up() {
        setTouchType(TouchType.NONE);
    }
}
