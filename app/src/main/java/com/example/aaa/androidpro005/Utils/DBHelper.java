package com.example.aaa.androidpro005.Utils;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

/**
 * Created by aaa on 2021/6/13.
 */

public class DBHelper extends SQLiteOpenHelper {
    public DBHelper(Context context, String name, SQLiteDatabase.CursorFactory factory, int version) {
        super(context, name, factory, version);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

    }

    public ArrayList<tb_user> Search(SQLiteDatabase db,String sql){
        ArrayList<tb_user> list = new ArrayList<>();
        Cursor c = db.rawQuery("select * from tb_user where "+sql+"",null);
        while (c.moveToNext()){
            tb_user user = new tb_user();
            user.setUsername(c.getString(c.getColumnIndex("username")));
            user.setPassword(c.getString(c.getColumnIndex("password")));
            list.add(user);
        }
        c.close();
        return list;
    }

}
