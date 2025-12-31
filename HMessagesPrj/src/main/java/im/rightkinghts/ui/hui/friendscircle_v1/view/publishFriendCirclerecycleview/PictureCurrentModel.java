package im.rightkinghts.ui.hui.friendscircle_v1.view.publishFriendCirclerecycleview;

import android.net.Uri;

/**
 * 动态和反馈信息临时图片类
 * <p>
 * create by supre
 * Created on 2018/8/14
 * edit last time 2018/8/14
 */
public class PictureCurrentModel{

    private Uri uri;

    private String filePath;

    //是否使用原图
    private boolean useSource;

    //图片类型
    private String type;

    public Uri getUri() {
        return uri;
    }

    public PictureCurrentModel setUri(Uri uri) {
        this.uri = uri;
        return this;
    }

    public String getType() {
        return type;
    }

    public PictureCurrentModel setType(String type) {
        this.type = type;
        return this;
    }

    public String getFilePath() {
        return filePath;
    }

    public PictureCurrentModel setFilePath(String filePath) {
        this.filePath = filePath;
        return this;
    }

    public boolean isUseSource() {
        return useSource;
    }

    public PictureCurrentModel setUseSource(boolean useSource) {
        this.useSource = useSource;
        return this;
    }
}
