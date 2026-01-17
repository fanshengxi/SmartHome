package com.example.aaa.androidpro005.fragment;

import android.app.Fragment;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.support.v4.view.ViewPager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;

import com.bizideal.smarthome.socket.ControlUtils;
import com.bizideal.smarthome.socket.Utils.IOcwBIZ;
import com.bizideal.smarthome.socket.Utils.OfflineVoiceUtils;
import com.example.aaa.androidpro005.MainActivity;
import com.example.aaa.androidpro005.R;
import com.example.aaa.androidpro005.Utils.LineView;
import com.example.aaa.androidpro005.Utils.RectView;
import com.example.aaa.androidpro005.Utils.ViewPagerAdapter;

import java.util.ArrayList;
import java.util.Timer;
import java.util.TimerTask;

/**
 * Created by aaa on 2021/6/13.
 */

public class frag3 extends Fragment implements SeekBar.OnSeekBarChangeListener {
    Handler h1,h2;
    Runnable r1,r2;
    ViewPager viewPager;
    Timer timer;
    LineView lineView;
    RectView rectView;
    TextView cancel;
    TimerTask timerTask = null;
    ArrayList<View> mViewList;
    String Sensor;
    Handler mHandler = new Handler(){
        public void handleMessage(Message msg){
            fillList();
            if (mViewList!=null&&mViewList.size()>0)
                viewPager.setCurrentItem(msg.what);
        }
    };
    int item;

    private void fillList() {
        lineView.setData(MainActivity.frag3_dataMap.get(Sensor));
        rectView.setData(MainActivity.frag3_dataMap.get(Sensor));
    }

    View view;
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment3,null,false);
        return view;
    }

    @Override
    public void onActivityCreated( Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);

        this.init();
        h1.post(r1);

        ((SeekBar)getActivity().findViewById(R.id.frag3_lamp_sb)).setOnSeekBarChangeListener(this);
        ((SeekBar)getActivity().findViewById(R.id.frag3_warning_sb)).setOnSeekBarChangeListener(this);
        ((SeekBar)getActivity().findViewById(R.id.frag3_fan_sb)).setOnSeekBarChangeListener(this);

        ((CheckBox)getActivity().findViewById(R.id.frag3_mode_cb)).setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(final CompoundButton buttonView, boolean isChecked) {
                if (isChecked)
                    h2.post(r2);
                else {
                    h2.removeCallbacks(r2);
                    ControlUtils.control("9","18","1","7","0");
                    try {
                        Thread.sleep(100);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                    ControlUtils.control("9","16","1","7","0");
                    try {
                        Thread.sleep(100);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                    ControlUtils.control("9","12","1","7","1");
                }
            }
        });

    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        try {
            h1.removeCallbacks(r1);
            h2.removeCallbacks(r2);
            timer.cancel();
        }catch (Exception e){
        }
    }

    private void init() {
        viewPager = getActivity().findViewById(R.id.frag3_viewPager);
        lineView = new LineView(getActivity());
        rectView = new RectView(getActivity());
        cancel = getActivity().findViewById(R.id.fra1_cancel);
        cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                viewPager.setVisibility(View.INVISIBLE);
                v.setVisibility(View.INVISIBLE);
                if (timerTask!=null)
                    timerTask.cancel();
            }
        });
        timer = new Timer();
        mViewList = new ArrayList<>();
        mViewList.add(lineView);
        mViewList.add(rectView);
        h1 = new Handler();
        r1 = new Runnable() {
            @Override
            public void run() {
                setValue(R.id.frag3_gas_tv, MainActivity.getData("11","4"),"燃气");
                setValue(R.id.frag3_smoke_tv, MainActivity.getData("9","3"),"烟雾");
                h1.postDelayed(r1,1000);
            }
        };
        h2 = new Handler();
        r2 = new Runnable() {
            @Override
            public void run() {
                if (!MainActivity.getData("9","3").equals("00")){
                    if (Double.parseDouble(MainActivity.getData("9","3"))>300){
                        ControlUtils.control("9","18","1","7","1");
                        try {
                            Thread.sleep(100);
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                        ControlUtils.control("9","16","1","7","1");
                    }
                }else if (!MainActivity.getData("11","4").equals("00")){
                    if (Double.parseDouble(MainActivity.getData("11","4"))>80){
                        ControlUtils.control("9","18","1","7","1");
                        try {
                            Thread.sleep(100);
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                        ControlUtils.control("9","16","1","7","1");
                    }
                }
                h2.postDelayed(r2,1000);
            }
        };
        setClick(R.id.frag3_gas_tv,"燃气");
        setClick(R.id.frag3_smoke_tv,"烟雾");
        ((ImageView)getActivity().findViewById(R.id.frag3_record)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                OfflineVoiceUtils.APPID = "be886729";
                OfflineVoiceUtils.getInstance(getActivity()).build();
                OfflineVoiceUtils.getInstance(getActivity()).startListening(new IOcwBIZ() {
                    @Override
                    public void onResult(String s) {
                        if (s.contains("射灯")){
                            if (s.contains("开"))
                                ControlUtils.control("9","12","1","7","1");
                            else if (s.contains("关"))
                                ControlUtils.control("9","12","1","7","0");
                            try {
                                Thread.sleep(100);
                            } catch (InterruptedException e) {
                                e.printStackTrace();
                            }
                        }
                        if (s.contains("报警灯")){
                            if (s.contains("开"))
                                ControlUtils.control("9","18","1","7","1");
                            else if (s.contains("关"))
                                ControlUtils.control("9","18","1","7","0");
                            try {
                                Thread.sleep(100);
                            } catch (InterruptedException e) {
                                e.printStackTrace();
                            }
                        }
                        if (s.contains("风扇")){
                            if (s.contains("开"))
                                ControlUtils.control("9","16","1","7","1");
                            else if (s.contains("关"))
                                ControlUtils.control("9","16","1","7","0");
                        }
                    }
                });
            }
        });
    }

    private void setClick(int id, final String sensor) {
        ((TextView)getActivity().findViewById(id)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Sensor = sensor;
                cancel.setVisibility(View.VISIBLE);
                viewPager.setVisibility(View.VISIBLE);
                fillList();
                viewPager.setAdapter(new ViewPagerAdapter(mViewList));
                timerTask = new TimerTask() {
                    @Override
                    public void run() {
                        if (mViewList!=null&&mViewList.size()>0) {
                            mHandler.sendEmptyMessage(item % mViewList.size());
                            item++;
                        }
                    }
                };
                timer.schedule(timerTask,0,2000);
            }
        });
    }

    private void setValue(int id, String data, String sensor) {
        if (!data.equals("00")){
            ((TextView)getActivity().findViewById(id)).setText(data);
            ArrayList<Double> list = MainActivity.frag3_dataMap.get(sensor);
            list.add(Double.parseDouble(data));
            if (list.size()>5)
                list.remove(0);
            MainActivity.frag3_dataMap.put(sensor,list);
        }
    }

    @Override
    public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {

    }

    @Override
    public void onStartTrackingTouch(SeekBar seekBar) {

    }

    @Override
    public void onStopTrackingTouch(SeekBar seekBar) {
        switch (seekBar.getId()){
            case R.id.frag3_lamp_sb:
                ControlUtils.control("9","12","1","7",seekBar.getProgress()==1?"1":"0");
                break;
            case R.id.frag3_warning_sb:
                ControlUtils.control("9","18","1","7",seekBar.getProgress()==1?"1":"0");
                break;
            case R.id.frag3_fan_sb:
                ControlUtils.control("9","16","1","7",seekBar.getProgress()==1?"1":"0");
                break;
        }
    }
}
