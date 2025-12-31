package im.rightkinghts.javaBean.fc;

import android.os.Parcel;
import android.os.Parcelable;

import com.bjz.comm.net.bean.FcEntitysBean;
import com.bjz.comm.net.bean.RespTopicBean;

import java.util.ArrayList;
import java.util.HashMap;

import im.rightkinghts.messenger.MediaController;


/**
 * 朋友页朋友圈
 */
//@Table("fc_unpublished")
public class PublishFcBean implements Parcelable {
//    @PrimaryKey(AssignType.AUTO_INCREMENT)
    private long id;
    private int ContentType;//1文字 2图片 3视频
    private String Content;
    private int Permission;
    private HashMap<String, RespTopicBean.Item> Topic;//发布的话题
    private HashMap<Integer, MediaController.PhotoEntry> selectedPhotos;//未发布的图片或视频
    private ArrayList<Integer> selectedPhotosOrder;
    private int currentSelectMediaType;
    private ArrayList<FcEntitysBean> Entitys = new ArrayList<>();

    public PublishFcBean() {
    }

    protected PublishFcBean(Parcel in) {
        id = in.readLong();
        ContentType = in.readInt();
        Content = in.readString();
        Permission = in.readInt();
        currentSelectMediaType = in.readInt();
    }

    public static final Creator<PublishFcBean> CREATOR = new Creator<PublishFcBean>() {
        @Override
        public PublishFcBean createFromParcel(Parcel in) {
            return new PublishFcBean(in);
        }

        @Override
        public PublishFcBean[] newArray(int size) {
            return new PublishFcBean[size];
        }
    };

    public int getContentType() {
        return ContentType;
    }

    public void setContentType(int contentType) {
        ContentType = contentType;
    }

    public String getContent() {
        return Content;
    }

    public void setContent(String content) {
        Content = content;
    }

    public int getPermission() {
        return Permission;
    }

    public void setPermission(int permission) {
        Permission = permission;
    }

    public HashMap<String, RespTopicBean.Item> getTopic() {
        return Topic;
    }

    public void setTopic(HashMap<String, RespTopicBean.Item> topic) {
        Topic = topic;
    }

    public HashMap<Integer, MediaController.PhotoEntry> getSelectedPhotos() {
        return selectedPhotos;
    }

    public void setSelectedPhotos(HashMap<Integer, MediaController.PhotoEntry> selectedPhotos) {
        this.selectedPhotos = selectedPhotos;
    }

    public ArrayList<Integer> getSelectedPhotosOrder() {
        return selectedPhotosOrder;
    }

    public void setSelectedPhotosOrder(ArrayList<Integer> selectedPhotosOrder) {
        this.selectedPhotosOrder = selectedPhotosOrder;
    }

    public int getCurrentSelectMediaType() {
        return currentSelectMediaType;
    }

    public void setCurrentSelectMediaType(int currentSelectMediaType) {
        this.currentSelectMediaType = currentSelectMediaType;
    }

    public ArrayList<FcEntitysBean> getEntitys() {
        return Entitys;
    }

    public void setEntitys(ArrayList<FcEntitysBean> entitys) {
        Entitys = entitys;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeLong(id);
        dest.writeInt(ContentType);
        dest.writeString(Content);
        dest.writeInt(Permission);
        dest.writeInt(currentSelectMediaType);
    }
}
