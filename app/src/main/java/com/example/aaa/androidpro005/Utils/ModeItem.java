package com.example.aaa.androidpro005.Utils;

import com.bizideal.smarthome.socket.ControlUtils;

/**
 * Created by aaa on 2021/6/13.
 */

public class ModeItem {
    public String boardId;
    public String sensorType;
    public String action;
    public String channel;
    public String cmdCode;

    public void sendMessage(){
        String command;
        if (sensorType.equals("9")&&cmdCode.equals("1"))
            command = action.equals("开")?"1":"0";
        else
            command = "1";
        ControlUtils.control(sensorType,boardId,cmdCode,channel,command);
    }
}