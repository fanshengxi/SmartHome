package com.example.aaa.androidpro005;

import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.bizideal.smarthome.socket.ControlUtils;
import com.bizideal.smarthome.socket.DeviceBean;
import com.example.aaa.androidpro005.fragment.frag1;
import com.example.aaa.androidpro005.fragment.frag2;
import com.example.aaa.androidpro005.fragment.frag3;

import java.util.ArrayList;
import java.util.HashMap;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    public static HashMap<String,ArrayList<Double>> frag1_dataMap,frag2_dataMap,frag3_dataMap;
    String[] key1 = new String[]{"温度","湿度","光照"};
    String[] key2 = new String[]{"温度","湿度","光照","气压","烟雾","co","pm"};
    String[] key3 = new String[]{"燃气","烟雾"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        frag1_dataMap = new HashMap<>();
        frag2_dataMap = new HashMap<>();
        frag3_dataMap = new HashMap<>();
        fillMap(frag1_dataMap,key1);
        fillMap(frag2_dataMap,key2);
        fillMap(frag3_dataMap,key3);

        for (int i = 0; i < 30; i++) {
            getFace();
        }

        ((ImageView)findViewById(R.id.search)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getFace();
            }
        });

        getFragmentManager().beginTransaction().replace(R.id.frag_frame,new frag1()).commit();
        ((TextView)findViewById(R.id.frag1_tv)).setOnClickListener(this);
        ((TextView)findViewById(R.id.frag2_tv)).setOnClickListener(this);
        ((TextView)findViewById(R.id.frag3_tv)).setOnClickListener(this);

    }

    private void getFace() {
        ControlUtils.getFaceData();
        if (DeviceBean.getName()!=null)
            ((TextView)findViewById(R.id.face_name)).setText("姓名:"+DeviceBean.getName());
        if (DeviceBean.getTime()!=null)
            ((TextView)findViewById(R.id.face_time)).setText("时间:"+DeviceBean.getTime());
    }

    public static String getData(String boardId,String sensorType) {
        ControlUtils.getData();
        ArrayList<DeviceBean.Devices> list = DeviceBean.getDevice();
        if (list!=null&&list.size()>0){
            for (int i = 0; i < list.size(); i++) {
                if (list.get(i).getBoardId().equals(boardId)&&list.get(i).getSensorType().equals(sensorType))
                    return list.get(i).getValue();
            }
        }
        return "00";
    }

    private void fillMap(HashMap<String, ArrayList<Double>> dataMap, String[] key) {
        for (int i = 0; i < key.length; i++) {
            dataMap.put(key[i],new ArrayList<Double>());
        }
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()){
            case R.id.frag1_tv:
                getFragmentManager().beginTransaction().replace(R.id.frag_frame,new frag1()).commit();
                break;
            case R.id.frag2_tv:
                getFragmentManager().beginTransaction().replace(R.id.frag_frame,new frag2()).commit();
                break;
            case R.id.frag3_tv:
                getFragmentManager().beginTransaction().replace(R.id.frag_frame,new frag3()).commit();
                break;
        }
        setBg((TextView)v);
    }

    private void setBg(TextView tv) {
        ((TextView)findViewById(R.id.frag1_tv)).setBackgroundResource(0);
        ((TextView)findViewById(R.id.frag2_tv)).setBackgroundResource(0);
        ((TextView)findViewById(R.id.frag3_tv)).setBackgroundResource(0);
        tv.setBackgroundResource(R.mipmap.tab);
    }
}
