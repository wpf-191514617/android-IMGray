package im.rightkinghts.ui;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class LaunchTempActivity extends AppCompatActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Intent remoteIntent = getIntent();
        Intent target = new Intent();
        target.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        target.setClass(this, LaunchActivity.class);
        target.setAction(remoteIntent.getAction());
        target.setData(remoteIntent.getData());
        startActivity(target);
        finish();
    }

}
