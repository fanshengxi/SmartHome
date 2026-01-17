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

public class frag1 extends Fragment implements SeekBar.OnSeekBarChangeListener {

    Handler h1;
    Runnable r1;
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
        lineView.setData(MainActivity.frag1_dataMap.get(Sensor));
        rectView.setData(MainActivity.frag1_dataMap.get(Sensor));
    }

    View view;
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment1,null,false);
        return view;
    }

    @Override
    public void onActivityCreated( Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);

        this.init();
        h1.post(r1);

        ((SeekBar)getActivity().findViewById(R.id.frag1_lamp_sb)).setOnSeekBarChangeListener(this);
        ((SeekBar)getActivity().findViewById(R.id.frag1_air_sb)).setOnSeekBarChangeListener(this);
        ((SeekBar)getActivity().findViewById(R.id.frag1_ah_sb)).setOnSeekBarChangeListener(this);

        ((CheckBox)getActivity().findViewById(R.id.frag1_door_cb)).setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(final CompoundButton buttonView, boolean isChecked) {
                if (isChecked){
                    ControlUtils.control("11","13","2","1","1");
                    buttonView.setClickable(false);
                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            buttonView.setClickable(true);
                            buttonView.setChecked(false);
                        }
                    },3000);
                }
            }
        });

        ((CheckBox)getActivity().findViewById(R.id.frag1_mode1_cb)).setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(final CompoundButton buttonView, boolean isChecked) {
                if (isChecked){
                    ControlUtils.control("9","17","1","7","1");
                    try {
                        Thread.sleep(100);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                    ControlUtils.control("10","15","1","1","1");
                    buttonView.setClickable(false);
                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            buttonView.setChecked(false);
                            buttonView.setClickable(true);
                        }
                    },1000);
                }
            }
        });

        ((CheckBox)getActivity().findViewById(R.id.frag1_mode2_cb)).setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(final CompoundButton buttonView, boolean isChecked) {
                if (isChecked){
                    ControlUtils.control("9","17","1","7","0");
                    try {
                        Thread.sleep(100);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                    ControlUtils.control("10","15","1","1","1");
                    buttonView.setClickable(false);
                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            buttonView.setChecked(false);
                            buttonView.setClickable(true);
                        }
                    },1000);
                }
            }
        });

    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        try {
            h1.removeCallbacks(r1);
            timer.cancel();
        }catch (Exception e){
        }
    }

    private void init() {
        viewPager = getActivity().findViewById(R.id.frag1_viewPager);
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
                setValue(R.id.frag1_tem_tv, MainActivity.getData("4","0"),"温度");
                setValue(R.id.frag1_hum_tv, MainActivity.getData("4","1"),"湿度");
                setValue(R.id.frag1_ill_tv, MainActivity.getData("10","2"),"光照");
                h1.postDelayed(r1,1000);
            }
        };
        setClick(R.id.frag1_tem_tv,"温度");
        setClick(R.id.frag1_hum_tv,"湿度");
        setClick(R.id.frag1_ill_tv,"光照");
        ((ImageView)getActivity().findViewById(R.id.frag1_record)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                OfflineVoiceUtils.APPID = "be886729";
                OfflineVoiceUtils.getInstance(getActivity()).build();
                OfflineVoiceUtils.getInstance(getActivity()).startListening(new IOcwBIZ() {
                    @Override
                    public void onResult(String s) {
                        if (s.contains("射灯")){
                            if (s.contains("开"))
                                ControlUtils.control("9","17","1","7","1");
                            else if (s.contains("关"))
                                ControlUtils.control("9","17","1","7","0");
                            try {
                                Thread.sleep(100);
                            } catch (InterruptedException e) {
                                e.printStackTrace();
                            }
                        }
                        if (s.contains("门禁")&&s.contains("开"))
                            ControlUtils.control("11","13","2","1","1");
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
            ArrayList<Double> list = MainActivity.frag1_dataMap.get(sensor);
            list.add(Double.parseDouble(data));
            if (list.size()>5)
                list.remove(0);
            MainActivity.frag1_dataMap.put(sensor,list);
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
            case R.id.frag1_lamp_sb:
                ControlUtils.control("9","17","1","7",seekBar.getProgress()==1?"1":"0");
                break;
            case R.id.frag1_air_sb:
                ControlUtils.control("10","15","1","1","1");
                break;
            case R.id.frag1_ah_sb:
                ControlUtils.control("10","15","1","3","1");
                break;
        }
    }
}
