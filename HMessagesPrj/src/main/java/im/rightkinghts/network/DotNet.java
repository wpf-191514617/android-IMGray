package im.rightkinghts.network;

import android.text.TextUtils;
import android.util.Base64;

import com.google.android.exoplayer2.util.Log;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.king.zxing.util.LogUtils;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Type;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;

import im.rightkinghts.tgnet.NetBean;

public class DotNet {


    public interface DotCallback {
        void onSuccess(ArrayList<NetBean> data);
        void onFail(String msg);
    }

    private DotCallback mCallback;
    public ArrayList<NetBean> dotList = new ArrayList<>();
    // 发出 DNS over TLS 请求
    public void sendDoTRequest(DotCallback callback) {
        mCallback = callback;
        dotList.clear();
        new Thread(() -> {
            SSLSocketFactory factory = (SSLSocketFactory) SSLSocketFactory.getDefault();
            try (SSLSocket socket = (SSLSocket) factory.createSocket()) { // 使用公共 DoT 服务器
                socket.connect(new InetSocketAddress(NetworkConstant.dotHost, NetworkConstant.dotPort));

                byte[] dnsQuery = buildDNSQuery(NetworkConstant.dotDomain);

                // 创建一个字节数组来存放消息
                ByteArrayOutputStream messageStream = new ByteArrayOutputStream();
                // 写入字符串 "im" 的字节
                messageStream.write(NetworkConstant.dotBS.getBytes(StandardCharsets.UTF_8));
                // 添加长度前缀的高位
                messageStream.write(dnsQuery.length >> 8);
                // 添加长度前缀的低位
                messageStream.write(dnsQuery.length & 0xFF);
                // 添加 DNS 查询
                messageStream.write(dnsQuery);
                // 将 ByteArrayOutputStream 转换为字节数组
                byte[] message = messageStream.toByteArray();
                OutputStream outputStream = socket.getOutputStream();
                outputStream.write(message);
                outputStream.flush();

                // 处理响应
                receiveDotResponse(socket);
            } catch (Exception e) {
                Log.e("bond", "dot 获取失败，检查地址 -- "+e.getMessage());
                e.printStackTrace();
                mCallback.onFail(e.getMessage());
            }
        }).start();
    }



    // 构建 DNS 查询
    private byte[] buildDNSQuery(String domain) throws IOException {
        // 创建一个字节数组来存放消息
        ByteArrayOutputStream messageStream = new ByteArrayOutputStream();
        byte Byte1 = (byte) new Random().nextInt(Byte.MAX_VALUE + 1); // 随机事务 ID
        byte Byte2 = (byte) new Random().nextInt(Byte.MAX_VALUE + 1); // 随机事务 ID
        messageStream.write(new byte[]{Byte1,Byte2});
        messageStream.write(new byte[]{0x01,0x00}); // 标志：标准查询
        messageStream.write(new byte[]{0x00,0x01}); // 问题数：1
        messageStream.write(new byte[]{0x00,0x00}); // 回答数：0
        messageStream.write(new byte[]{0x00,0x00}); // 授权记录数：0
        messageStream.write(new byte[]{0x00,0x00}); // 附加记录数：0

        // 问题部分
        String[] labels = domain.split("\\.");
        for (String label : labels) {
            messageStream.write(label.length()); // 标签长度
            messageStream.write(label.getBytes(StandardCharsets.UTF_8)); // 标签内容
        }
        messageStream.write((byte) 0x00); // 结束的空字节，表示域名结束
        messageStream.write(new byte[]{0x00,0x01}); // 记录类型 A
        messageStream.write(new byte[]{0x00,0x01}); // 类 IN (Internet)

        return messageStream.toByteArray();
    }

    // 接收 DoT 响应
    private void receiveDotResponse(Socket socket) throws Exception {
        InputStream inputStream = socket.getInputStream();
        // 首先读取响应的前 2 个字节，获取消息长度
        byte[] lengthBuffer = new byte[2];
        int bytesRead = inputStream.read(lengthBuffer);
        if (bytesRead != 2) {
            Log.e("bond", "dot获取失败-获取长度失败");
            mCallback.onFail("dot获取失败-获取长度失败");
            return;
        }

        // 解析 DNS 响应的长度
        int length = ((lengthBuffer[0] & 0xFF) << 8) | (lengthBuffer[1] & 0xFF);
        // 继续读取 DNS 响应的主体
        byte[] responseBody = new byte[length];
        bytesRead = inputStream.read(responseBody);
        if (bytesRead != length) {
            Log.i("dns-dot","Failed to receive DNS response");
            Log.e("bond", "dot获取失败-获取长度失败");
            mCallback.onFail("dot获取失败-获取长度失败");
            return;
        }

        // 解析 DNS 响应
        if (NetworkConstant.isEncryption){
            parseDNSResponse(responseBody);
        }else {
            queryRecords(new String(responseBody));
        }
    }

    //解密后的json 字符串
    private void queryRecords(String data) throws Exception {
        String s = dataDecryption(data);
        Type listType = new TypeToken<List<DotRecord>>(){}.getType();
        List<DotRecord> recordList = new Gson().fromJson(s, listType);
        for (int i = 0; i < recordList.size(); i++) {
            DotRecord record = recordList.get(i);
            if(!TextUtils.isEmpty(record.address)){
                NetBean netBean = new NetBean("dot", record.address, NetworkConstant.PORT);
                dotList.add(0,netBean);
            }
            Log.i("dns-dot",record.toString());
            Log.e("bond", "dot-ip = " + record.address);
        }
       if (mCallback != null){
           mCallback.onSuccess(dotList);
       }
    }

    class DotRecord{
        private String name;
        private String type;
        private Integer ttl;
        private String address;

        @Override
        public String toString() {
            return "DotRecord{" +
                    "name='" + name + '\'' +
                    ", type='" + type + '\'' +
                    ", ttl=" + ttl +
                    ", address='" + address + '\'' +
                    '}';
        }
    }

    // 解密
    public static String dataDecryption(String base64EncodedString) throws Exception {
//        Log.i("dns-dot", "加密串: " + base64EncodedString);
        // 创建密钥
        SecretKeySpec secretKeySpec = new SecretKeySpec(NetworkConstant.dotKey.getBytes(), "AES");
        IvParameterSpec ivSpec = new IvParameterSpec(NetworkConstant.dotIv.getBytes());
        // 创建Cipher对象
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");

        // 初始化Cipher对象
        cipher.init(Cipher.DECRYPT_MODE, secretKeySpec, ivSpec);

        // 解码Base64编码的字符串
        byte[] decodedBytes = Base64.decode(base64EncodedString, Base64.DEFAULT);

        // 执行解密操作
        byte[] decryptedBytes = cipher.doFinal(decodedBytes);

        // 将字节转换为字符串
        String str = new String(decryptedBytes, "UTF-8");

        Log.e("bond", "dot解密成功====" + str);
        return str;
    }


    private Integer offset = 0;
    // 解析 DNS 响应
    private void parseDNSResponse(byte[] data) {
        // 解析 DNS 头
        DNSHeader header = new DNSHeader(
                readUInt16(data),
                readUInt16(data),
                readUInt16(data),
                readUInt16(data),
                readUInt16(data),
                readUInt16(data)
        );
        Log.i("dns-dot","DNS Header: ID: " + header.id + ", Flags: " + header.flags +
                ", Questions: " + header.questionCount + ", Answers: " + header.answerCount +
                ", Authorities: " + header.authorityCount + ", Additionals: " + header.additionalCount);

        // 跳过问题部分
        for (int i = 0; i < header.questionCount; i++) {
            readQuestion(data);
        }
        LogUtils.d("dot获取成功====");
        // 解析答案部分
        for (int i = 0; i < header.answerCount; i++) {
            DNSRecord record = readRecord(data);
            if(!TextUtils.isEmpty(record.ipAddress)){
                NetBean netBean = new NetBean("dot", record.ipAddress, NetworkConstant.PORT);
                dotList.add(netBean);
            }
            Log.i("dns-dot","Answer: Name: " + record.name + ", Type: " + record.type +
                    ", TTL: " + record.ttl + ", Data: " + byteArrayToHex(record.data) +
                    ", IP: " + record.ipAddress);
            Log.e("bond", "dot-ip = " + record.ipAddress);
        }
        if (mCallback != null){
            mCallback.onSuccess(dotList);
        }
    }

    private  int readUInt16(byte[] data) {
        int value= ((data[offset] & 0xFF) << 8) | (data[offset + 1] & 0xFF);
        offset = offset+2;
        return value;
    }

    private String readDomainName(byte[] data) {
        StringBuilder domainName = new StringBuilder();
        while (offset < data.length) {
            int length = data[offset] & 0xFF; // 处理无符号值
            if (length == 0) {
                offset++; // 跳过零长度标签
                break;
            }
            offset++; // 移动到标签的开始位置
            String label = new String(data, offset, length); // 读取标签
            domainName.append(label).append("."); // 添加标签并加上分隔符
            offset += length; // 移动偏移量到下一个标签
        }
        // 移除最后一个点
        if (domainName.length() > 0) {
            domainName.setLength(domainName.length() - 1);
        }
        return domainName.toString();
    }

    private DNSRecord readRecord(byte[] bytes) {
        String name = readDomainName(bytes);
        int type = readUInt16(bytes);
        int classCode = readUInt16(bytes);
        long ttl = readUInt32(bytes);
        int dataLength = readUInt16(bytes);

        // 读取数据部分
        byte[] data = new byte[dataLength];
        System.arraycopy(bytes, offset, data, 0, dataLength);
        offset += dataLength; // 更新偏移量

        String ipAddress = "";
        if (data.length == 4) {
            // 格式化为字符串 IP 地址
            ipAddress = (data[0] & 0xFF) + "." + (data[1] & 0xFF) + "." + (data[2] & 0xFF) + "." + (data[3] & 0xFF);
        }
        return new DNSRecord(name, type, classCode, ttl, dataLength, data, ipAddress);
    }

    private long readUInt32(byte[] data) {
        long value= ((long)(data[offset] & 0xFF) << 24) |
                ((long)(data[offset + 1] & 0xFF) << 16) |
                ((long)(data[offset + 2] & 0xFF) << 8) |
                ((long)data[offset + 3] & 0xFF);
        offset = offset+4;
        return value;
    }

    private String byteArrayToHex(byte[] bytes) {
        StringBuilder hexString = new StringBuilder();
        for (byte b : bytes) {
            hexString.append(String.format("%02X ", b));
        }
        return hexString.toString().trim();
    }

    private void readQuestion(byte[] data) {
        String name = readDomainName(data);
        int type =  readUInt16(data);
        int classCode =  readUInt16(data);
        // 处理问题（可根据需要扩展）
        Log.i("dns-dot","readQuestion==="+name+"  "+type+"  "+classCode);
    }


    class DNSHeader {
        int id;
        int flags;
        int questionCount;
        int answerCount;
        int authorityCount;
        int additionalCount;
        DNSHeader(int id, int flags, int questionCount, int answerCount, int authorityCount, int additionalCount) {
            this.id = id;
            this.flags = flags;
            this.questionCount = questionCount;
            this.answerCount = answerCount;
            this.authorityCount = authorityCount;
            this.additionalCount = additionalCount;
        }
    }

    class DNSRecord {
        String name;
        int type;
        int classCode;
        long ttl;
        int dataLength;
        byte[] data;
        String ipAddress;

        DNSRecord(String name, int type, int classCode, long ttl, int dataLength, byte[] data, String ipAddress) {
            this.name = name;
            this.type = type;
            this.classCode = classCode;
            this.ttl = ttl;
            this.dataLength = dataLength;
            this.data = data;
            this.ipAddress = ipAddress;
        }
    }


}
