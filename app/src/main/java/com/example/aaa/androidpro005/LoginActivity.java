package com.example.aaa.androidpro005;

import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.bizideal.smarthome.socket.Utils.SpUtils;
import com.example.aaa.androidpro005.Utils.DBHelper;
import com.example.aaa.androidpro005.Utils.LockView;

public class LoginActivity extends AppCompatActivity {

    DBHelper dbHelper = null;
    SQLiteDatabase db = null;

    EditText user_et,pass_et,ip_et;
    String user,pass,ip;
    Button btn;
    TextView tv;
    CheckBox cb;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        this.init();
        getRem();

        tv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(LoginActivity.this,RegActivity.class));
                finish();
            }
        });

        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                user = user_et.getText().toString().trim();
                pass = pass_et.getText().toString().trim();
                ip = ip_et.getText().toString().trim();
                if (TextUtils.isEmpty(user)||TextUtils.isEmpty(pass)||TextUtils.isEmpty(ip)){
                    Toast.makeText(LoginActivity.this, "账号、密码、ip不为空", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (dbHelper.Search(db,"username = '"+user+"' and password = '"+pass+"'").isEmpty()){
                    Toast.makeText(LoginActivity.this, "账号或密码错误", Toast.LENGTH_SHORT).show();
                    return;
                }
                setRem();
                ((FrameLayout)findViewById(R.id.lock_ft)).setVisibility(View.VISIBLE);
                ((FrameLayout)findViewById(R.id.lock_ft)).addView(new LockView(LoginActivity.this,LoginActivity.this,ip));
            }
        });

    }

    private void setRem() {
        SpUtils.putValue(this,"username",cb.isChecked()?user:"");
        SpUtils.putValue(this,"password",cb.isChecked()?pass:"");
        SpUtils.putValue(this,"ip",cb.isChecked()?ip:"");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        db.close();
    }

    private void getRem() {
        user_et.setText(SpUtils.getValue(this,"username",""));
        pass_et.setText(SpUtils.getValue(this,"password",""));
        ip_et.setText(SpUtils.getValue(this,"ip",""));
    }

    private void init() {
        dbHelper = new DBHelper(this,"user",null,1);
        db = dbHelper.getWritableDatabase();
        if (db!=null)
            db.execSQL("create table if not exists tb_user(username varchar(20),password varchar(20))");
        user_et = findViewById(R.id.l_user);
        pass_et = findViewById(R.id.l_pass);
        ip_et = findViewById(R.id.l_ip);
        btn = findViewById(R.id.l_login_btn);
        tv = findViewById(R.id.l_reg_btn);
        cb = findViewById(R.id.rem_cb);
    }
}
