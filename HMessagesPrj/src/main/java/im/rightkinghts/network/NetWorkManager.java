package im.rightkinghts.network;

import android.util.Log;

import com.app.protect.AppProtectManager;
import com.csm.shield.GameShield;
import com.king.zxing.util.LogUtils;

import java.util.ArrayList;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.ApplicationLoader;
import im.rightkinghts.messenger.BuildVars;
import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.messenger.NotificationCenter;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.tgnet.ConnectionsManager;
import im.rightkinghts.tgnet.NetBean;
import im.rightkinghts.ui.utils.AesUtils;

public class NetWorkManager {

    private static NetWorkManager instance;

    public static synchronized NetWorkManager getInstance() {
        if (instance == null) {
            instance = new NetWorkManager();
        }
        return instance;
    }

    public ArrayList<NetBean> connInfos = new ArrayList<>();

    private DotNet dotNet = new DotNet();
    private DohNet dohNet = new DohNet();
    private OSSNet ossNet = new OSSNet();

    //当前用户标志， 多用户系统
    protected int currentAccount = UserConfig.selectedAccount;

    private String ymStr = "server 1";
    // 获取网络节点数据
    public void initNetWork() {
        Log.d("bond", "网络数据初始化");
        setServer2("server 0");
        if (NetworkConstant.isA) {
            connectsNet(currentAccount);
        }else if (NetworkConstant.isB) {
//            connectsMKGame(currentAccount);
        }else {
            // 初始化域名
            ArrayList<NetBean> list = new ArrayList<>();
            NetBean doMain = new NetBean(null, NetworkConstant.DOMAIN, NetworkConstant.PORT);
            list.add(doMain);
            if (NetworkConstant.isSpportOSS) {
                initOss();
            }
            if (NetworkConstant.isSpportDOH) {
                initDOH();
            }
            if (NetworkConstant.isSpportDOT) {
                initDot();
            }

            // 链接域名
            conenctNetWork(list);
        }
    }

    private void setServer2(String str){
        AndroidUtilities.runOnUIThread(() -> {
            //小于3 可以更新显示
            NotificationCenter.getInstance(0).postNotificationName(NotificationCenter.getBackupIpStatus, str);
        });
    }

    public void restartApplication(){
        if (NetworkConstant.isA) {
            isInitA = false;
            connectsNet(currentAccount);
        }else if (NetworkConstant.isB) {
            isInitB = false;
            connectsNet2(currentAccount);
        }else {
            if (NetworkConstant.isSpportOSS) {
                initOss();
            }
            if (NetworkConstant.isSpportDOH) {
                initDOH();
            }
            if (NetworkConstant.isSpportDOT) {
                initDot();
            }
        }

    }


    ////////////////////////// 迈克游戏盾//////////////////////////////////
    private boolean isInitB = false;
    private void connectsNet2(int currentAccount) {
        if (!isInitB) {
            GameShield.sdkInitEx(NetworkConstant.BKEY, status -> {
                FileLog.d("游戏盾初始化 完成initExGame---> " + status);
                isInitB = status == 0;
                setServer2(isInitB ? "server 2" : "server 1");
                Log.d("bond", "游戏盾初始化 = " + status);
            });
        }
        for (int i=0;i<3;i++){
            ConnectionsManager.getInstance(i).setAddress(currentAccount, NetworkConstant.MKNIPAddress, getGameShieldConfig());
        }
    }
    // 获取游戏盾端口
    private int getGameShieldConfig() {
        int listenPort = GameShield.getListenPort(NetworkConstant.BPORT);
        Log.d("bond", "游戏盾端口 = " + listenPort);
        if(listenPort<=0){
            return NetworkConstant.BPORT;
        }else{
            return listenPort;
        }
    }
//////////////////////////////////////////////////////////////////


    private boolean isInitA = false;
    // 链接贝贝游戏盾
    private int connectPort = NetworkConstant.APORT;
    private void connectsNet(int currentAccount) {
        if (!isInitA){
            String start = AppProtectManager.init(ApplicationLoader.applicationContext, NetworkConstant.AKEY,
                    BuildVars.ENABLE_USE_GOOGLE_VERIFICATION_CODE? BuildVars.COMPANY_TAG + "-google": BuildVars.COMPANY_TAG,
                    String.valueOf(NetworkConstant.APORT)
            );

            String[] ports  = start.split(",");
            isInitA = ports.length >= 2;
            if (ports.length > 0 && Integer.parseInt(ports[ports.length - 1]) > 1) {
                connectPort = Integer.parseInt(ports[ports.length - 1]);
            }
            setServer2(isInitA ? "server 2" : "server 1");
            Log.d("bond", "connectsNet = " + start);
        }
        for (int i=0;i<3;i++){
            ConnectionsManager.getInstance(i).setAddress(currentAccount, "127.0.0.1", connectPort);
        }
//        ConnectionsManager.getInstance(0).setAddress(currentAccount, "127.0.0.1", 30755);
//        ConnectionsManager.getInstance(1).setAddress(currentAccount, "127.0.0.5", 30001);
//        ConnectionsManager.getInstance(2).setAddress(currentAccount, "127.0.0.5", 30002);
    }

    public void reassignIP(){
        boolean isreass = AppProtectManager.reassignIP();
        if (!isreass){
            int test = AppProtectManager.testActivity();
            if (test > 0) {
                restartApplication();
            }
        }
    }
    ////////////////////////////////////////////////////////////////////

    private boolean isConnecting = false;

    private void conenctNetWork(ArrayList<NetBean> list) {
        Log.d("bond", "网络节点连接");

        connInfos.addAll(list);

        if (isConnecting) {
            return;
        }

        applyDatacenterAddress(currentAccount, false);

    }

    public void applyDatacenterAddress(int currentAccount, boolean isDel) {
        // 游戏盾链接
        if (NetworkConstant.isA) {
            connectsNet(currentAccount);
        }else if (NetworkConstant.isB){
            connectsNet2(currentAccount);
        }else {
            if (!connInfos.isEmpty() && isDel) {
                connInfos.remove(0);
                Log.d("bond", "节点链接失败，再次链接");
            }
            if (!connInfos.isEmpty()) {
                NetBean bean = connInfos.get(0);
                isConnecting = true;
                Log.d("bond", "开始链接节点：" + bean.getdDomain());
                for (int i=0;i<3;i++){
                    ConnectionsManager.getInstance(i).setAddress(currentAccount, bean.getdDomain(),Integer.parseInt(bean.getdPort()));
                }
            } else {
                isConnecting = false;
                initNetWork();
            }
        }
    }

    private ArrayList<NetBean> dotList = new ArrayList<>();

    private boolean isGetDotIng = false;

    private void initDot() {
        Log.d("bond", "初始化dot  isGetDotIng = " + isGetDotIng);
        if (isGetDotIng) {
            return;
        }
        isGetDotIng = true;
        dotNet.sendDoTRequest(new DotNet.DotCallback() {
            @Override
            public void onSuccess(ArrayList<NetBean> data) {
                AndroidUtilities.runOnUIThread(() -> {
                    dotList.clear();
                    dotList.addAll(data);
                    setServer2(ymStr + "+dot");
                    conenctNetWork(dotList);
                });
                isGetDotIng = false;
            }

            @Override
            public void onFail(String msg) {
                isGetDotIng = false;
            }
        });
    }

    private ArrayList<NetBean> dohList = new ArrayList<>();

    private boolean isGetDohIng = false;

    private void initDOH() {
        Log.d("bond", "初始化doh  isGetDohIng = " + isGetDohIng);
        if (isGetDohIng) {
            return;
        }
        isGetDohIng = true;
        dohNet.sendDohRequest(new DohNet.DohCallback() {
            @Override
            public void onSuccess(DOHBean bean) {
                AndroidUtilities.runOnUIThread(() -> {
                    dohList.clear();
                    if (bean != null && bean.getAnswer() != null) {
                        for (int i = 0; i < bean.getAnswer().size(); i++) {
                            String ipAddress = bean.getAnswer().get(i).getData();
                            NetBean netBean = new NetBean(null, ipAddress, NetworkConstant.PORT);
                            dohList.add(netBean);
                            Log.d("bond", "doh IP====" + i + "====" + ipAddress);
                        }
                        setServer2(ymStr + "+doh");
                        conenctNetWork(dohList);
                    }

                });
                isGetDohIng = false;
            }

            @Override
            public void onFail() {
                isGetDohIng = false;
            }
        });
    }

    private ArrayList<NetBean> ossList = new ArrayList<>();

    private boolean isGetOssIng = false;

    // 初始化oss数据
    private void initOss() {
        Log.d("bond", "初始化oss  isGetOssIng = " + isGetOssIng);
        if (isGetOssIng) {
            return;
        }
        ossNet.initOssNet(new OSSNet.OSSCallback() {
            @Override
            public void onSuccess(String text) {
                AndroidUtilities.runOnUIThread(() -> {
                    ossList.clear();
                    try {
                        byte[] rets = AesUtils.decryptYunceng(text);
                        String retStr = new String(rets);
                        LogUtils.e("oss获取成功====" + retStr);
                        Log.d("bond", "oss获取成功====" + retStr);
                        String[] arrConn = retStr.split(",", 3);
                        for (int i = 0; i < arrConn.length; i++) {
                            String connInfo = arrConn[i];
                            if (i != arrConn.length - 1) {
                                String[] split = connInfo.split(":", 2);
                                NetBean netBean = new NetBean(null, split[0], split[1]);
                                ossList.add(netBean);
                            } else {
                                String[] split = connInfo.split("#", 3);
                                NetBean netBean = new NetBean(split[0], split[1], split[2]);
                                ossList.add(netBean);
                            }
                        }
                        setServer2(ymStr + "+oss");
                        conenctNetWork(ossList);
                    } catch (Exception e) {
                        Log.d("bond", "oss解密失败====");
                    }
                });
                isGetOssIng = false;
            }

            @Override
            public void onFail() {
                isGetOssIng = false;
            }
        });
    }

}
