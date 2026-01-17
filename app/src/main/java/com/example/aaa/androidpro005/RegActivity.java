package com.example.aaa.androidpro005;

import android.content.ContentValues;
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

public class RegActivity extends AppCompatActivity {

    DBHelper dbHelper = null;
    SQLiteDatabase db = null;

    EditText user_et,pass_et,s_pass_et;
    String user,pass,s_pass;
    Button btn;
    TextView tv;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reg);

        this.init();

        tv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(RegActivity.this,LoginActivity.class));
                finish();
            }
        });

        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                user = user_et.getText().toString().trim();
                pass = pass_et.getText().toString().trim();
                s_pass = s_pass_et.getText().toString().trim();
                if (TextUtils.isEmpty(user)||TextUtils.isEmpty(pass)||TextUtils.isEmpty(s_pass)){
                    Toast.makeText(RegActivity.this, "账号、密码不为空", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (!pass.equals(s_pass)){
                    Toast.makeText(RegActivity.this, "两次输入密码不一致", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (!dbHelper.Search(db,"username = '"+user+"'").isEmpty()){
                    Toast.makeText(RegActivity.this, "该用户已存在", Toast.LENGTH_SHORT).show();
                    return;
                }
                ContentValues cv = new ContentValues();
                cv.put("username",user);
                cv.put("password",pass);
                db.insert("tb_user",null,cv);
                Toast.makeText(RegActivity.this, "注册成功", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(RegActivity.this,LoginActivity.class));
                finish();
            }
        });

    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        db.close();
    }

    private void init() {
        dbHelper = new DBHelper(this,"user",null,1);
        db = dbHelper.getWritableDatabase();
        user_et = findViewById(R.id.r_user);
        pass_et = findViewById(R.id.r_pass);
        s_pass_et = findViewById(R.id.s_pass);
        btn = findViewById(R.id.r_reg_btn);
        tv = findViewById(R.id.r_login_btn);
    }
}
