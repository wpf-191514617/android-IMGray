package im.rightkinghts.ui.fragments;

import com.google.android.exoplayer2.util.Log;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import im.rightkinghts.messenger.ApplicationLoader;
import im.rightkinghts.messenger.BuildVars;
import im.rightkinghts.messenger.Utilities;
import im.rightkinghts.ui.components.toast.ToastUtils;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class LogUpLoad {

    private static final MediaType MEDIA_TYPE_TEXT = MediaType.parse("text/plain; charset=utf-8");
    private static final MediaType MEDIA_TYPE_BINARY = MediaType.parse("application/octet-stream");

    public static void uploadLogFile(int uid) {
        Log.d("bond", "开始日志上传");
        Utilities.globalQueue.postRunnable(() -> {
            try {
                File sdCard = ApplicationLoader.applicationContext.getExternalFilesDir(null);
                File dir = new File(sdCard.getAbsolutePath() + "/logs");

                File zipFile = new File(dir, "logs.zip");
                if (zipFile.exists()) {
                    zipFile.delete();
                }

                File[] files = dir.listFiles();

                boolean[] finished = new boolean[1];

                BufferedInputStream origin = null;
                ZipOutputStream out = null;
                try {
                    FileOutputStream dest = new FileOutputStream(zipFile);
                    out = new ZipOutputStream(new BufferedOutputStream(dest));
                    byte[] data = new byte[1024 * 64];

                    for (int i = 0; i < files.length; i++) {
                        FileInputStream fi = new FileInputStream(files[i]);
                        origin = new BufferedInputStream(fi, data.length);

                        ZipEntry entry = new ZipEntry(files[i].getName());
                        out.putNextEntry(entry);
                        int count;
                        while ((count = origin.read(data, 0, data.length)) != -1) {
                            out.write(data, 0, count);
                        }
                        if (origin != null) {
                            origin.close();
                            origin = null;
                        }
                    }
                    finished[0] = true;
                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    if (origin != null) {
                        origin.close();
                    }
                    if (out != null) {
                        out.close();
                    }
                }
                Log.d("bond", "开始日志上传111");


                Log.d("bond", "日志不为空");
                RequestBody requestFile = RequestBody.create(MEDIA_TYPE_BINARY, zipFile);
                MultipartBody.Part body = MultipartBody.Part.createFormData("file", zipFile.getName(), requestFile);
                RequestBody requestBody = new MultipartBody.Builder()
                        .setType(MultipartBody.FORM)
                        .addFormDataPart("tag", BuildVars.COMPANY_TAG)
                        .addFormDataPart("uid", uid+ "")
                        .addPart(body)
                        .build();

                Request request = new Request.Builder()
                        .url("https://asda.vajsjnasbnjkdba.com/upload")
                        .post(requestBody)
                        .build();

                try {
                    OkHttpClient client = new OkHttpClient();
                    Response response = client.newCall(request).execute();
                    if (response.isSuccessful()) {
                        Log.d("bond", "日志上传成功");
                        ToastUtils.show("日志上传成功");
                    } else {
                        Log.d("bond", "日志上传失败 = " + response);
                        ToastUtils.show("日志上传成功 " + response.message());
                    }
                } catch (IOException exception) {
                    Log.d("bond", "日志上传错误 = " + exception.getMessage());
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });

    }

}
