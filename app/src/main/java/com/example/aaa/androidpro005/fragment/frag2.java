package com.example.aaa.androidpro005.fragment;

import android.app.Fragment;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.support.v4.view.ViewPager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;

import com.bizideal.smarthome.socket.ControlUtils;
import com.bizideal.smarthome.socket.Utils.IOcwBIZ;
import com.bizideal.smarthome.socket.Utils.OfflineVoiceUtils;
import com.example.aaa.androidpro005.MainActivity;
import com.example.aaa.androidpro005.R;
import com.example.aaa.androidpro005.Utils.LineView;
import com.example.aaa.androidpro005.Utils.ModeItem;
import com.example.aaa.androidpro005.Utils.RectView;
import com.example.aaa.androidpro005.Utils.ViewPagerAdapter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Timer;
import java.util.TimerTask;

/**
 * Created by aaa on 2021/6/13.
 */

public class frag2 extends Fragment implements SeekBar.OnSeekBarChangeListener {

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
    Spinner sp1,sp2,sp3;
    EditText value_et;
    Button commit_btn;
    Handler mHandler = new Handler(){
        public void handleMessage(Message msg){
            fillList();
            if (mViewList!=null&&mViewList.size()>0)
                viewPager.setCurrentItem(msg.what);
        }
    };
    int item;
    HashMap<String,ModeItem> controlMap = new HashMap<>();
    HashMap<String,Double> sensorMap = new HashMap<>();

    private void fillList() {
        lineView.setData(MainActivity.frag2_dataMap.get(Sensor));
        rectView.setData(MainActivity.frag2_dataMap.get(Sensor));
    }

    View view;
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment2,null,false);
        return view;
    }

    @Override
    public void onActivityCreated( Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);

        init_action();
        this.init();
        h1.post(r1);

        ((SeekBar)getActivity().findViewById(R.id.frag2_lamp_sb)).setOnSeekBarChangeListener(this);
        ((SeekBar)getActivity().findViewById(R.id.frag2_c_sb)).setOnSeekBarChangeListener(this);
        ((SeekBar)getActivity().findViewById(R.id.frag2_tv_sb)).setOnSeekBarChangeListener(this);
        ((SeekBar)getActivity().findViewById(R.id.frag2_dvd_sb)).setOnSeekBarChangeListener(this);

        commit_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setStatus(commit_btn.getText().toString().trim().equals("确定"));
                if (commit_btn.getText().toString().trim().equals("确定")){
                    r2 = new Runnable() {
                        @Override
                        public void run() {
                            boolean result = getResult(sp3.getSelectedItem().toString(),Double.parseDouble(((EditText)getActivity().findViewById(R.id.frag2_value)).getText().toString().trim()),sp2.getSelectedItem().toString());
                            if (result){
                                sendMsg(sp3.getSelectedItem().toString().trim());
                            }
                            h2.postDelayed(r2,1000);
                        }
                    };
                    h2.post(r2);
                }else {
                    value_et.setText("");
                    h2.removeCallbacks(r2);
                }
            }
        });
    }

    private void sendMsg(String msg) {
        for (String device :controlMap.keySet()) {
            ModeItem modeItem = controlMap.get(device);
            if ((device+modeItem.action).equals(msg))
                modeItem.sendMessage();
        }
    }

    private boolean getResult(String s, double value,String con) {
        if (sensorMap.get(s)==value)
            return false;
        return sensorMap.get(s)>value^con.equals("小于");
    }

    private void setStatus(boolean r) {
        sp1.setClickable(!r);
        sp2.setClickable(!r);
        sp3.setClickable(!r);
        value_et.setEnabled(!r);
        commit_btn.setText(r?"取消":"确定");
    }

    private void init_action() {
        insertMap("射灯","开","9","14","1","7");
        insertMap("射灯","关","9","14","1","7");
        insertMap("电视","开","10","20","1","5");
        insertMap("电视","关","10","20","1","5");
        insertMap("DVD","开","10","20","1","7");
        insertMap("DVD","关","10","20","1","7");
        insertMap("窗帘","开","9","19","3","1");
        insertMap("窗帘","停","9","19","3","2");
        insertMap("窗帘","关","9","19","3","4");
    }

    private void insertMap(String key, String action, String sensorType, String boardId,String cmdCode, String channel) {
        ModeItem modeItem = new ModeItem();
        modeItem.action = action;
        modeItem.sensorType = sensorType;
        modeItem.boardId = boardId;
        modeItem.cmdCode = cmdCode;
        modeItem.channel = channel;
        controlMap.put(key,modeItem);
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
        sp1 = getActivity().findViewById(R.id.sp1);
        sp2 = getActivity().findViewById(R.id.sp2);
        sp3 = getActivity().findViewById(R.id.sp3);
        value_et = getActivity().findViewById(R.id.frag2_value);
        commit_btn = getActivity().findViewById(R.id.mode_commit);
        viewPager = getActivity().findViewById(R.id.frag2_viewPager);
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
        h2 = new Handler();
        r1 = new Runnable() {
            @Override
            public void run() {
                setValue(R.id.frag2_tem_tv, MainActivity.getData("1","0"),"温度");
                setValue(R.id.frag2_hum_tv, MainActivity.getData("1","1"),"湿度");
                setValue(R.id.frag2_ill_tv, MainActivity.getData("2","2"),"光照");
                setValue(R.id.frag2_ap_tv, MainActivity.getData("8","7"),"气压");
                setValue(R.id.frag2_smoke_tv, MainActivity.getData("3","3"),"烟雾");
                setValue(R.id.frag2_co_tv, MainActivity.getData("5","6"),"co");
                setValue(R.id.frag2_pm_tv, MainActivity.getData("6","5"),"pm");
                h1.postDelayed(r1,1000);
            }
        };
        setClick(R.id.frag2_tem_tv,"温度");
        setClick(R.id.frag2_hum_tv,"湿度");
        setClick(R.id.frag2_ill_tv,"光照");
        setClick(R.id.frag2_ap_tv,"气压");
        setClick(R.id.frag2_smoke_tv,"烟雾");
        setClick(R.id.frag2_co_tv,"co");
        setClick(R.id.frag2_pm_tv,"pm");
        ((ImageView)getActivity().findViewById(R.id.frag2_record)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                OfflineVoiceUtils.APPID = "be886729";
                OfflineVoiceUtils.getInstance(getActivity()).build();
                OfflineVoiceUtils.getInstance(getActivity()).startListening(new IOcwBIZ() {
                    @Override
                    public void onResult(String s) {
                        if (s.contains("射灯")){
                            if (s.contains("开"))
                                ControlUtils.control("9","14","1","7","1");
                            else if (s.contains("关"))
                                ControlUtils.control("9","14","1","7","0");
                            try {
                                Thread.sleep(100);
                            } catch (InterruptedException e) {
                                e.printStackTrace();
                            }
                        }
                        if (s.contains("窗帘")){
                            if (s.contains("开"))
                                ControlUtils.control("9","19","3","1","1");
                            else if (s.contains("停"))
                                ControlUtils.control("9","19","3","2","1");
                            else if (s.contains("关"))
                                ControlUtils.control("9","19","3","4","1");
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
            String key;
            if (sensor.equals("co"))
                key = "二氧化碳";
            else if (sensor.equals("pm"))
                key = "PM2.5";
            else
                key = sensor;
            sensorMap.put(key,Double.parseDouble(data));
            ((TextView)getActivity().findViewById(id)).setText(data);
            ArrayList<Double> list = MainActivity.frag2_dataMap.get(sensor);
            list.add(Double.parseDouble(data));
            if (list.size()>5)
                list.remove(0);
            MainActivity.frag2_dataMap.put(sensor,list);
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
            case R.id.frag2_lamp_sb:
                ControlUtils.control("9","14","1","7",seekBar.getProgress()==1?"1":"0");
                break;
            case R.id.frag2_tv_sb:
                ControlUtils.control("10","20","1","5","1");
                break;
            case R.id.frag2_dvd_sb:
                ControlUtils.control("10","20","1","7","1");
                break;
            case R.id.frag2_c_sb:
                if (seekBar.getProgress()==0)
                    ControlUtils.control("9","19","3","4","1");
                else if (seekBar.getProgress()==1)
                    ControlUtils.control("9","19","3","2","1");
                else if (seekBar.getProgress()==2)
                    ControlUtils.control("9","19","3","1","1");
                break;
        }
    }
}
