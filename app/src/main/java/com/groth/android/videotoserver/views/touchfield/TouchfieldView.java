package com.groth.android.videotoserver.views.touchfield;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.os.IBinder;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;

import com.groth.android.videotoserver.connection.ConnectionHandler;
import com.groth.android.videotoserver.connection.MouseClicks;

public class TouchfieldView extends View implements ServiceConnection
{
    // Tap tolerance for touch screens: at least twice the platform touch slop and never
    // below 24dp. Finger jitter on lift-off is usually larger than the standard touch slop.
    private static final float MIN_TAP_TOLERANCE_DP = 24f;
    // Don't spawn one remote command per touch event; 16 ms is one 60 Hz frame.
    private static final long MIN_MOVE_SEND_INTERVAL_MS = 16;

    private final Paint backgroundPaint;

    private final TouchState touchState;
    private Rect backgroundRect;
    private boolean debugMode = true;
    private String debugText = "";
    private Paint debugPaint;
    private ConnectionHandler serverConnectionService;
    private TouchPoint lastMovePosition;
    private long lastMoveSentTime;
    private boolean multiTouchActive = false;
    private boolean serviceBound = false;


    public TouchfieldView(Context c, AttributeSet attrs) {
        super(c);

        int touchSlop = ViewConfiguration.get(c).getScaledTouchSlop();
        float density = c.getResources().getDisplayMetrics().density;
        int tapTolerance = Math.max(touchSlop * 2, Math.round(MIN_TAP_TOLERANCE_DP * density));
        touchState = new TouchState(tapTolerance);
        backgroundPaint = new Paint();
        backgroundPaint.setColor(Color.DKGRAY);
        backgroundPaint.setShadowLayer(10,5,5,Color.BLACK);

        debugPaint = new Paint();
        debugPaint.setTextSize(30);
        debugPaint.setColor(Color.WHITE);
    }

    @Override
    protected void onSizeChanged(int width, int height, int oldwidth, int oldheight) {
        super.onSizeChanged(width, height, oldwidth, oldheight);
        this.backgroundRect = new Rect(0,0,width-15,height-15);

    }

    @Override
    protected void onDraw(Canvas canvas) {
        canvas.drawRect(backgroundRect, backgroundPaint);
        if (debugMode) {
            canvas.drawText(debugText, 0, backgroundRect.bottom - 15, debugPaint);
        }
    }


    @Override
    public boolean onTouchEvent(MotionEvent event) {
        int action = event.getActionMasked();
        touchState.setCurrentFingerPosition(
                new TouchPoint(event.getX(), event.getY(), event.getEventTime()));

        if (action == MotionEvent.ACTION_CANCEL) {
            finishGesture(true);
            multiTouchActive = false;
            return true;
        }

        if (event.getPointerCount() > 1) {
            // Multi-touch is not implemented yet. Cancel the active gesture, but first
            // release a drag so the remote mouse button cannot stay pressed.
            if (!multiTouchActive) {
                multiTouchActive = true;
                finishGesture(true);
            }
            return true;
        }

        if (multiTouchActive) {
            if (action == MotionEvent.ACTION_UP) {
                multiTouchActive = false;
                finishGesture(true);
            }
            return true;
        }

        return handleSingleFingerTouchEvent(event);
    }

    public boolean handleSingleFingerTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                // Always start a fresh gesture; an unfinished previous gesture must not
                // leave the state in DRAG/MOVE.
                touchState.touch_up();
                touchState.touch_start();
                lastMovePosition = copyOf(touchState.getCurrentFingerPosition());
                lastMoveSentTime = event.getEventTime();
                debugText = "Touch down.";
                invalidate();
                break;
            case MotionEvent.ACTION_MOVE:
                // In case this is not already a registered dragging check weather this is a real
                // movement or start of dragging.
                if (!TouchType.DRAG.equals(touchState.getTouchType())) {
                    if (touchState.computeIsDragStart()) {
                        handleMouseClick(MouseClicks.DRAG_CLICK_HOLD);
                        touchState.setTouchType(TouchType.DRAG);
                    } else if (!touchState.isWithinTolerance()) {
                        // Only leave tap mode once the finger really moved. Smaller
                        // movements are finger jitter and must not move the remote pointer.
                        touchState.setTouchType(TouchType.MOVE);
                    }
                }

                TouchPoint currentPosition = touchState.getCurrentFingerPosition();
                if (TouchType.MOVE.equals(touchState.getTouchType())
                        || TouchType.DRAG.equals(touchState.getTouchType())) {
                    if (event.getEventTime() - lastMoveSentTime >= MIN_MOVE_SEND_INTERVAL_MS) {
                        sendMouseMoveTo(currentPosition);
                        lastMoveSentTime = event.getEventTime();
                    }
                } else {
                    debugText = "Tap jitter " + touchState.getMoveVector();
                }
                invalidate();
                break;
            case MotionEvent.ACTION_UP:
                finishGesture(false);
                break;
            case MotionEvent.ACTION_CANCEL:
                finishGesture(true);
                break;
        }
        return true;
    }

    private void finishGesture(boolean canceled) {
        TouchPoint releasePosition = touchState.getCurrentFingerPosition();
        if ((TouchType.MOVE.equals(touchState.getTouchType())
                || TouchType.DRAG.equals(touchState.getTouchType()))
                && lastMovePosition != null
                && releasePosition.spaceDistanceTo(lastMovePosition) > 0) {
            // Flush movement that was coalesced by the 60 Hz throttle.
            sendMouseMoveTo(releasePosition);
        }

        boolean isDrag = TouchType.DRAG.equals(touchState.getTouchType());
        if (isDrag) {
            if (handleMouseClick(MouseClicks.DRAG_CLICK_RELEASE)) {
                debugText = "End of drag.";
            } else {
                debugText = "Drag release not sent: no server connection.";
            }
        } else if (canceled) {
            debugText = "Touch canceled.";
        } else if (touchState.computeIsSimpleClick()) {
            if (handleMouseClick(MouseClicks.LEFT_CLICK)) {
                debugText = "Simple Click.";
                // Keep the view accessible/consistent with a normal Android click.
                performClick();
            } else {
                debugText = "Click not sent: no server connection.";
            }
        } else {
            debugText = "Move gesture ended.";
        }

        lastMovePosition = null;
        touchState.touch_up();
        invalidate();
    }

    private TouchPoint copyOf(TouchPoint point) {
        return new TouchPoint(point.x, point.y, point.getTouchTime());
    }

    private void sendMouseMoveTo(TouchPoint currentPosition) {
        if (lastMovePosition != null
                && currentPosition.spaceDistanceTo(lastMovePosition) == 0) {
            return;
        }
        TouchPoint moveDelta = lastMovePosition == null
                ? currentPosition.getVectorFrom(touchState.getStartFingerPosition())
                : currentPosition.getVectorFrom(lastMovePosition);

        String mode = TouchType.DRAG.equals(touchState.getTouchType()) ? "in drag mode to " : "";
        debugText = "Move "
                + mode
                + moveDelta +
                " startpoint: " + touchState.getStartFingerPosition();
        handleMouseMove(moveDelta);
        lastMovePosition = copyOf(currentPosition);
    }


    public boolean handleTwoFingerTouchEvent(MotionEvent event) {
        return false;
    /*    float x = event.getX();
        float y = event.getY();
        currentFingerPosition = new PointF(x, y);
        double newDist = 0;
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                startFingerPosition.set(new PointF(x, y));
                downStartTime = System.currentTimeMillis();
                touch_start(x, y);
                invalidate();
                break;
            case MotionEvent.ACTION_MOVE:

                int xDiff1 = (int) Math.abs(currentFingerPosition.x - startFingerPosition.x);
                int yDiff1 = (int) Math.abs(currentFingerPosition.y - startFingerPosition.y);
                // Multitouch
                if (event.getPointerCount() > 1) {

                    //more than 1 finger
                    yX = event.getX(1);
                    yY = event.getY(1);

                    newDist = Math.sqrt(Math.pow(yX - x, 2) + Math.pow(yY - y, 2));
                    if(firstTouch)
                    {
                        dist=newDist;
                        firstTouch=false;
                    }

                    scaleFactor = (newDist-dist)/dist;

                    if(Math.abs(scaleFactor)>0.08){
                        zooming=true;
                        zoomCounter++;
                        if(zoomCounter>zoomOverFlow) {

                            if (scaleFactor > 0) {
                                OnXMouseClicked(ClickType.Zoom_in);
                            } else {
                                OnXMouseClicked(ClickType.Zoom_out);
                            }
                            zoomCounter=0;
                        }

                    }else if(!zooming){
                        twoFingerScroll=true;
                        scrolling=true;

                    }
                }

                long thisTime = System.currentTimeMillis()- downStartTime;
                if (xDiff1 < CLICK*6 && yDiff1 < CLICK*6){

                    if(draggable && dragging==false && thisTime>350){

                        OnXMouseClicked(ClickType.Drag_Down);
                        dragging=true;
                    }



                }else{

                    draggable=false;
                }
                touch_move(x, y);

                invalidate();
                break;
            case MotionEvent.ACTION_UP:

                int xDiff = (int) Math.abs(currentFingerPosition.x - startFingerPosition.x);
                int yDiff = (int) Math.abs(currentFingerPosition.y - startFingerPosition.y);
                if (xDiff < CLICK && yDiff < CLICK){
                    Log.d("onTouchEvent", "up click");
                    if(scrolling){
                        OnXMouseClicked(ClickType.Right_click);
                    }else{
                        OnXMouseClicked(ClickType.Left_click);
                    }

                }else{
                    Log.d("onTouchEvent","up outside click");
                }
                if(dragging){
                    dragging=false;
                    OnXMouseClicked(ClickType.Drag_up);
                }


                firstTouch=true;
                zooming=false;
                draggable=true;
                twoFingerScroll=false;
                touch_up();
                invalidate();

                break;
        }
        return true; */
    }

    public boolean handleThreeFingerTouchEvent(MotionEvent event) {
        // not implemented yet
        return false;
    }


    private void handleMouseMove(TouchPoint moveVector) {
        if (validateServerConnection() )
        {
            serverConnectionService.getConnection().mouseMove(moveVector.x, moveVector.y);
        }
    }


    private boolean handleMouseClick(MouseClicks type) {
        if (validateServerConnection() )
        {
            serverConnectionService.getConnection().mouseClick(type);
            return true;
        }
        return false;
    }

    private boolean validateServerConnection()
    {
        return serverConnectionService != null && serverConnectionService.getConnection()!= null;
    }


    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        connectService();
    }

    @Override
    protected void onDetachedFromWindow() {
        if (TouchType.DRAG.equals(touchState.getTouchType())) {
            // Never leave the remote mouse button pressed when the view goes away.
            finishGesture(true);
        }
        if (serviceBound) {
            getContext().unbindService(this);
            serviceBound = false;
        }
        serverConnectionService = null;
        super.onDetachedFromWindow();
    }

    /**
     * Lets the hosting activity hand in the already bound service instance. This keeps the
     * touch field on exactly the same {@link ConnectionHandler} as the command/mouse buttons,
     * even if the view's own service binding is not ready yet.
     */
    public void setServerConnectionService(ConnectionHandler serverConnectionService) {
        if (serverConnectionService != null) {
            this.serverConnectionService = serverConnectionService;
        }
    }

    private void connectService()
    {
        if (serviceBound) {
            return;
        }
        Intent service = new Intent(getContext(), ConnectionHandler.class);
        serviceBound = getContext().bindService(
                service, this, Context.BIND_AUTO_CREATE | Context.BIND_IMPORTANT);
    }

    @Override
    public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
        if (! (iBinder instanceof  ConnectionHandler.ConnectionHandlerBinder))
        {
            //TODO Error !
            return;
        }
        serverConnectionService = ((ConnectionHandler.ConnectionHandlerBinder) iBinder).getService();
    }

    @Override
    public void onServiceDisconnected(ComponentName componentName) {
        serverConnectionService = null;
    }

}


