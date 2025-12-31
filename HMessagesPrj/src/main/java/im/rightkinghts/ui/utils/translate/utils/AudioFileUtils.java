package im.rightkinghts.ui.utils.translate.utils;

import android.text.TextUtils;

import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

import im.rightkinghts.messenger.ApplicationLoader;
import im.rightkinghts.messenger.FileLog;

public class AudioFileUtils {
    public static final String SAVE_AUDIO_FOLDER = "/audio_cache";

    /**
     * 获取音频编辑文件夹的目录
     */
    public static String getAudioEditStorageDirectory() {

        return ApplicationLoader.applicationContext.getCacheDir().getAbsolutePath() + SAVE_AUDIO_FOLDER;
    }

    /**
     * 确保目录存在,没有则创建
     */
    public static boolean confirmFolderExist(String folderPath) {

        File file = new File(folderPath);
        if (!file.exists()) {
            return file.mkdirs();
        }

        return false;
    }

    /**
     * 复制单个文件
     *
     * @param srcPath  String 原文件路径
     * @param destPath String 复制后路径
     * @return boolean
     */
    public static void copyFile(String srcPath, String destPath) {
        FileInputStream fis = null;
        FileOutputStream fos = null;
        try {
            if (TextUtils.isEmpty(srcPath) || TextUtils.isEmpty(destPath) || TextUtils.equals(srcPath,
                    destPath)) {
                return;
            }

            FileLog.e("-----------" + new File(destPath).exists());
            File destFile = new File(destPath);
            if (!destFile.getParentFile().exists()) {
                FileLog.e("-----------" + new File(destPath).exists());
                destFile.getParentFile().mkdirs();
            }
            new File(destPath).delete();
            String tempPath = srcPath + ".temp";
            File oldfile = new File(srcPath);
            if (oldfile.exists()) { //文件存在时
                fis = new FileInputStream(srcPath); //读入原文件
                fos = new FileOutputStream(tempPath);
                byte[] buffer = new byte[1024];
                int length = 0;
                while ((length = fis.read(buffer)) != -1) {
                    fos.write(buffer, 0, length);
                }
            }

            fos.close();
            fis.close();

            FileLog.e("-----------" + new File(tempPath).renameTo(new File(destPath)));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 删除文件夹所有内容
     */
    public static void deleteFile(File file) {
        if (file != null && file.exists()) { // 判断文件是否存在
            if (file.isDirectory()) { // 否则如果它是一个目录
                File files[] = file.listFiles(); // 声明目录下所有的文件 files[];
                if (files != null) {
                    for (File childFile : files) { // 遍历目录下所有的文件
                        deleteFile(childFile); // 把每个文件 用这个方法进行迭代
                    }
                }
            }

            //安全删除文件
            deleteFileSafely(file);
        }
    }

    public static boolean checkFileExist(String filePath) {
        if (TextUtils.isEmpty(filePath)) {
            return false;
        }
        return new File(filePath).exists();
    }

    /**
     * 安全删除文件.防止删除后重新创建文件，报错 open failed: EBUSY (Device or resource busy)
     */
    public static boolean deleteFileSafely(File file) {
        if (file != null) {
            String tmpPath = file.getParent() + File.separator + System.currentTimeMillis();
            File tmp = new File(tmpPath);
            file.renameTo(tmp);
            return tmp.delete();
        }
        return false;
    }

  public static void saveFile(String url, String content) {
    saveFile(url, content, true, false);
  }

  public static void saveFile(String url, String content, boolean cover, boolean append) {
    FileOutputStream out = null;
    File file = new File(url);

    try {
      if (file.exists()) {
        if (cover) {
          file.delete();
          file.createNewFile();
        }
      } else {
        file.createNewFile();
      }

      out = new FileOutputStream(file, append);
      out.write(content.getBytes());
      out.close();
      FileLog.e("保存文件" + url + "保存文件成功");
    } catch (Exception e) {
      FileLog.e("保存文件" + url, e);

      if (out != null) {
        try {
          out.close();
        } catch (IOException e1) {
          e1.printStackTrace();
        }
      }
    }
  }

  public static BufferedOutputStream getBufferedOutputStreamFromFile(String fileUrl) {
    BufferedOutputStream bufferedOutputStream = null;

    try {
      File file = new File(fileUrl);

      if (file.exists()) {
        file.delete();
      }

      file.createNewFile();

      bufferedOutputStream = new BufferedOutputStream(new FileOutputStream(file));
    } catch (Exception e) {
      FileLog.e("GetBufferedOutputStreamFromFile异常", e);
    }

    return bufferedOutputStream;
  }

  public static void renameFile(String oldPath, String newPath) {
    if (!TextUtils.isEmpty(oldPath) && !TextUtils.isEmpty(newPath)) {
      File newFile = new File(newPath);

      if (newFile.exists()) {
        newFile.delete();
      }

      File oldFile = new File(oldPath);

      if (oldFile.exists()) {
        try {
          oldFile.renameTo(new File(newPath));
        } catch (Exception e) {
          FileLog.e("删除本地文件失败", e);
        }
      }
    }
  }

}
