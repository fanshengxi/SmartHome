package com.example.aaa.androidpro005.Utils;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

import java.util.ArrayList;
import java.util.Collections;

/**
 * Created by aaa on 2021/6/13.
 */

public class LineView extends View {
    int Xpoint=50,Ypoint,XLength,YLength,XScale,YScale;
    ArrayList<Double> dataList = new ArrayList<>();
    Paint paint;
    String[] YLabels = new String[]{"0","40","80","120","160","200"};

    public LineView(Context context) {
        super(context);
    }

    public LineView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public LineView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public void setData(ArrayList<Double> dataList){
        if (dataList!=null&&dataList.size()>0){
            this.dataList=dataList;
            if (Collections.max(dataList)<=200)
                YLabels = new String[]{"0","40","80","120","160","200"};
            else if (Collections.max(dataList)<=2000)
                YLabels = new String[]{"0","400","800","1200","1600","2000"};
            else if (Collections.max(dataList)<=20000)
                YLabels = new String[]{"0","4000","8000","12000","16000","20000"};
            else if (Collections.max(dataList)<=200000)
                YLabels = new String[]{"0","40000","80000","120000","160000","200000"};
        }
        invalidate();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        Ypoint = h-40;
        XLength = w-100;
        YLength = h-80;
        XScale = XLength/6;
        YScale = YLength/6;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        paint = new Paint();
        paint.setStyle(Paint.Style.STROKE);
        paint.setColor(Color.BLACK);

        canvas.drawLine(Xpoint,Ypoint,Xpoint+XLength,Ypoint,paint);
        canvas.drawLine(Xpoint,Ypoint,Xpoint,Ypoint-YLength,paint);

        for (int i = 0; i < 5; i++) {
            canvas.drawLine(Xpoint,Ypoint-(i+1)*YScale,Xpoint+5,Ypoint-(i+1)*YScale,paint);
            if (i==0)
                canvas.drawText(YLabels[i],Xpoint-25,Ypoint-i*YScale,paint);
            canvas.drawText(YLabels[i+1],Xpoint-25,Ypoint-(i+1)*YScale,paint);
        }

        if (dataList!=null&&dataList.size()>0) {
            for (int i = 0; i < dataList.size(); i++) {
                canvas.drawCircle(Xpoint + (i + 1) * XScale, (float) (Ypoint - dataList.get(i) / Double.parseDouble(YLabels[1]) * YScale), 3, paint);
                if (i != dataList.size() - 1)
                    canvas.drawLine(Xpoint + (i + 1) * XScale, (float) (Ypoint - dataList.get(i) / Double.parseDouble(YLabels[1]) * YScale), Xpoint + (i + 2) * XScale, (float) (Ypoint - dataList.get(i + 1) / Double.parseDouble(YLabels[1]) * YScale), paint);
            }
        }
    }
}
