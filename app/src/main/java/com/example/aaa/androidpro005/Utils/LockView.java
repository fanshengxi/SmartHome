package com.example.aaa.androidpro005.Utils;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Point;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Toast;

import com.bizideal.smarthome.socket.ControlUtils;
import com.bizideal.smarthome.socket.LoginCallback;
import com.bizideal.smarthome.socket.SocketClient;
import com.example.aaa.androidpro005.MainActivity;

import java.util.ArrayList;
import java.util.TimerTask;

/**
 * Created by aaa on 2021/6/13.
 */

public class LockView extends View {
    Activity activity;
    int min_r=3,max_r,dis;
    Paint min_paint,max_paint,line_paint;
    ArrayList<RectF> mRectlist;
    ArrayList<Integer> movePointList;
    ArrayList<Point> mPointList;
    int[] password = new int[]{0,1,2,4,6,7,8};
    String ip;

    public LockView(Context context, Activity activity, String ip) {
        super(context);
        this.activity = activity;
        this.ip = ip;
        this.init();
    }

    private void init() {
        min_paint = new Paint();
        min_paint.setStyle(Paint.Style.FILL);
        min_paint.setColor(Color.BLACK);

        max_paint = new Paint();
        max_paint.setStyle(Paint.Style.STROKE);
        max_paint.setColor(Color.BLACK);

        mRectlist = new ArrayList<>();
        movePointList = new ArrayList<>();
        mPointList = new ArrayList<>();
    }

    public LockView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public LockView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        dis = max_r = Math.min(w,h)/10;
        for (int i = 0; i < 3; i++) {
            for (int j = 1; j <= 3; j++) {
                Point point = new Point((j*3-1)*dis,(i*3+2)*dis);
                RectF rectF = new RectF(point.x-dis,point.y-dis,point.x+dis,point.y+dis);
                mPointList.add(point);
                mRectlist.add(rectF);
            }
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float point_x = event.getX();
        float point_y = event.getY();
        switch (event.getAction()){
            case MotionEvent.ACTION_DOWN:
                movePointList.clear();
                break;
            case MotionEvent.ACTION_MOVE:
                int index = isTouched(point_x,point_y);
                if (index!=-1&&!movePointList.contains(index))
                    movePointList.add(index);
                invalidate();
                break;
            case MotionEvent.ACTION_UP:
                if (isCorrect()){
                    ControlUtils.setUser("bizideal","123456",ip);
                    SocketClient.getInstance().creatConnect();
                    SocketClient.getInstance().login(new LoginCallback() {
                        @Override
                        public void onEvent(final String s) {
                            activity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    Toast.makeText(activity, s.equals("0")?"连接成功":"连接失败", Toast.LENGTH_SHORT).show();
                                    activity.startActivity(new Intent(activity,MainActivity.class));
                                    activity.finish();
                                }
                            });
                        }
                    });
                }else {
                    activity.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            Toast.makeText(activity, "手势密码错误", Toast.LENGTH_SHORT).show();
                        }
                    });
                    TimerTask timerTask = new TimerTask() {
                        @Override
                        public void run() {
                            try {
                                Thread.sleep(200);
                            } catch (InterruptedException e) {
                                e.printStackTrace();
                            }
                            movePointList.clear();
                            invalidate();
                        }
                    };
                    timerTask.run();
                }
                break;
        }
        return true;
    }

    private boolean isCorrect() {
        if (movePointList!=null&&movePointList.size()==password.length){
            boolean result = true;
            for (int i = 0; i < movePointList.size(); i++) {
                result &= movePointList.get(i)==password[i];
            }
            return result;
        }
        return false;
    }

    private int isTouched(float point_x, float point_y) {
        if (mPointList!=null&&mPointList.size()>0){
            for (int i = 0; i < mPointList.size(); i++) {
                Point point = mPointList.get(i);
                if (isMoved(point_x,point_y,point.x,point.y,dis))
                    return i;
            }
        }
        return -1;
    }

    private boolean isMoved(float x1, float y1, int x2, int y2, int r) {
        return Math.sqrt(Math.pow(x1-x2,2)+Math.pow(y1-y2,2))<=r;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        drawAllCircle(canvas);
        drawLine(canvas);
    }

    private void drawLine(Canvas canvas) {
        Point p1=null,p2;
        line_paint = new Paint();
        line_paint.setStyle(Paint.Style.STROKE);
        line_paint.setColor(Color.BLACK);

        if (movePointList!=null&&movePointList.size()>0){
            for (int i = 0; i < movePointList.size(); i++) {
                if (p1==null)
                    p1 = mPointList.get(movePointList.get(i));
                else {
                    p2 = mPointList.get(movePointList.get(i));
                    canvas.drawLine(p1.x,p1.y,p2.x,p2.y,line_paint);
                    p1 = p2;
                }
            }
        }

    }

    private void drawAllCircle(Canvas canvas) {
        if (mPointList!=null&&mPointList.size()>0){
            for (int i = 0; i < mPointList.size(); i++) {
                Point point = mPointList.get(i);
                canvas.drawCircle(point.x,point.y,min_r,min_paint);
                canvas.drawCircle(point.x,point.y,max_r,max_paint);
            }
        }
    }
}
