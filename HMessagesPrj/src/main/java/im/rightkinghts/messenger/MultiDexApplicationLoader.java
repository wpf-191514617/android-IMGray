package im.rightkinghts.messenger;

import android.content.Context;

import androidx.multidex.MultiDex;

import com.blankj.utilcode.util.Utils;

public class MultiDexApplicationLoader extends ApplicationLoader {



    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(base);
        MultiDex.install(this);
        Utils.init(this);
    }


}