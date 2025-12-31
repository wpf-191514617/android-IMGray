package im.rightkinghts.ui.utils.picture;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.messenger.utils.DrawableUtils;
import im.rightkinghts.tgnet.ConnectionsManager;
import im.rightkinghts.tgnet.NativeByteBuffer;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.ui.components.toast.ToastUtils;

/**
 * Copyright (C), 2019,
 * <p>
 *
 *
 * version: 1.0
 * create-date:  2019/12/24 14:06
 * last-modify-date:  2019/12/24 14:06
 * description: 加载图片工具类
 */
public class PictureUtil {

    public interface CallBack {
        /**
         * @param success    是否成功
         * @param sourceData 获取到的源数据,失败时为null
         * @param bitmap     转换后的bitmap,失败时为null
         * @param reason     失败原因,当成功时为null
         */
        void loadPictureResult(boolean success, byte[] sourceData, Bitmap bitmap, String reason);
    }

    private static ConnectionsManager getConnectionsManager() {
        return ConnectionsManager.getInstance(UserConfig.selectedAccount);
    }

    /**
     * 通过文件id hash size 获取图片资源
     *
     * @param classGuid 用于页面绑定网络请求的id
     * @param fileId    文件id
     * @param fileHash  文件hash
     * @param fileSize  文件大小size
     * @param callBack  回调
     */
    public static void loadPictureByFileId(int classGuid, long fileId, long fileHash, int fileSize, CallBack callBack) {
        byte[] downloadBytes = new byte[fileSize];
        int chunkSize = fileSize > 1024 * 1024 ? 1024 * 128 : 1024 * 32;
        int count = fileSize / chunkSize + ((fileSize % chunkSize != 0) ? 1 : 0);
        for (int index = 0; index < count; index++) {
            TLRPC.TL_upload_getFile req = new TLRPC.TL_upload_getFile();
            req.location = new TLRPC.TL_inputDocumentFileLocation();
            req.location.file_reference = new byte[]{};
            req.location.thumb_size = "";
            req.location.access_hash = fileHash;
            req.location.id = fileId;
            req.offset = index * chunkSize;
            if (index == count - 1) {
                req.limit = fileSize - req.offset;
            } else {
                req.limit = chunkSize;
            }
            int finalIndex = index;
            getConnectionsManager().bindRequestToGuid(getConnectionsManager().sendRequest(req, (response, error) -> {
                if (response != null) {
                    if (response instanceof TLRPC.TL_upload_file) {
                        TLRPC.TL_upload_file upload_file = (TLRPC.TL_upload_file) response;
                        if (upload_file.bytes != null) {
                            NativeByteBuffer buffer = upload_file.bytes;
                            try {
                                byte[] array = buffer.readData(req.limit, true);
                                System.arraycopy(array, 0, downloadBytes, finalIndex * chunkSize, array.length);
                            } catch (Exception e) {
                                ToastUtils.show(R.string.LoadPictureFailed);
                                FileLog.e(e);
                                AndroidUtilities.runOnUIThread(() -> {
                                    if (callBack != null) {
                                        callBack.loadPictureResult(false, null, null, e.getMessage());
                                    }
                                });
                            }
                        }
                    }
                    if (finalIndex == count - 1) {
                        AndroidUtilities.runOnUIThread(() -> {
                            BitmapFactory.Options options = new BitmapFactory.Options();
                            if (callBack != null) {
                                callBack.loadPictureResult(true, downloadBytes, DrawableUtils.getPicFromBytes(downloadBytes, options), null);
                            }
                        });
                    }
                } else if (error != null) {
                    AndroidUtilities.runOnUIThread(() -> {
                        if (callBack != null) {
                            callBack.loadPictureResult(false, null, null, error.text);
                        }
                    });
                    ToastUtils.show(R.string.LoadPictureFailed);
                }
            }), classGuid);
        }
    }
}
