package im.rightkinghts.tgnet;

import java.util.ArrayList;

/**
 * Copyright (C), 2019,
 * <p>
 * version: 1.0
 * create-date:  2020 02/18
 * description: 朋友圈地址获取配置
 */
public class TLRPCFriendsHub {

    /*
    public static final String CHECK_TOKEN = "momentsetting/checktoken";         //检验token是否过期
    public static final String REFRESH_TOKEN = "momentsetting/refreshtoken";        //刷新token
    public static final String GET_TOKEN = "momentsetting/token";//获取token  ?UserID=1213123
    public static final String BASE_FILE_URL = BASE_URL + "momentdownload/downloadfile/";
    public static final String GET_IP_LOCATION = "http://ip-api.com/json/";//判断ip在国内还是国外
    public static final String GET_UPLOAD_ADDR = "momentsetting/upload/get";//获取上传的地址
    public static final String PUBLISH_FILE_UPLOAD_URL = "/momentupload/uploadfile";//文件上传
    public static final String PUBLISH_URL = "momentforum/forum/PostForum";//发布朋友圈
    public static final String ACTIVATE_FC = "momentforum/userstate/check";//激活朋友圈
    public static final String HAS_UNREAD = "momentforum/forum/checknews";//是否有新的消息 包括 动态 点赞 评论
    public static final String GET_FC_LIST = "momentforum/forum/main";//首页列表
    public static final String GET_FC_ATTENTION_LIST = "momentforum/forum/focusmain";//获取关注用户帖子列表
    public static final String GET_FC_ATTENTION_USER_LIST = "momentforum/focususer/list";//获取关注用户列表
    public static final String GET_FC_LIST_MINE = "momentforum/forum/self";//获取我的朋友圈主页
    public static final String GET_FC_LIST_USER = "momentforum/forum/friendmain";//其他人的朋友圈
    public static final String GET_FC_DETAIL = "momentforum/forum/get";//朋友圈详情
    public static final String REPLY_FC = "momentforum/reployforum/postreplyforum";//回复
    public static final String GetForumReply = "momentforum/reployforum/list";//获得帖子回复
    public static final String DELETE_ForumReply = "momentforum/reployforum/deletereplyforum";//删除回复http://127.0.0.1:9192/v1/reployforum/deletereplyforum?UserID=8&ForumID=22&SourceForumID=686
    public static final String LIKE_FC = "momentforum/likeforum/like";//点赞
    public static final String CANCEL_LIKE_FC = "momentforum/likeforum/unlike";//取消点赞
    public static final String DELETE_FC = "momentforum/forum/delete";// 删除该朋友圈
    public static final String REPORT_FC = "momentforum/report/add";//举报
    public static final String FOCUS_FC = "momentforum/focususer/add";//关注用户
    public static final String CANCEL_FOCUS_FC = "momentforum/focususer/cancel";//取消关注用户
    public static final String NO_READ_MSG_FC_TOP = "momentforum/unread/top";//未读消息 首页 提示
    public static final String NO_READ_MSG_FC = "momentforum/unread/all";//未读消息
    public static final String GetUserAndForumsList = "v1/GetUserAndForumsList";//通过id查到朋友圈信息
    public static final String MARK_ALLREADED = "v1/ignore/UpdateUserStatus";//标记未读为已读
    public static final String GET_FRONT_PAGE = "momentforum/frontpage/get";//获取封面
    public static final String CHANGE_FRONT_PAGE = "momentforum/frontpage/add";//修改封面
    public static final String SET_FC_PRIVATE = "momentforum/forum/private";//设置帖子为私密
    public static final String GET_IS_ATTENTION = "momentforum/focususer/check";//查看某用户是否关注
    public static final String GET_USER_IGNORE_SETTING = "momentsetting/ignore/get";  //获取用户对好友设置的朋友圈屏蔽信息
    public static final String UPDATE_USER_IGNORE_SETTING = "momentsetting/ignore/set";  //设置用户好友的朋友圈屏蔽
    public static final String GET_ACTION_COUNT = "momentforum/userstate/get";  //获取数据的统计
    public static final String GetUserFocusFirend = "momentforum/focususer/top";  //获取最新的发朋友圈的用户*/


    public static class TL_GetOtherConfig extends TLObject {
        public static int constructor = 0x783b727b;


        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TLRPCFriendsHub.TL_OtherConfig.TLdeserialize(stream, constructor, exception);
        }

        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
        }
    }

    //返回数据
    //otherConfig#73093373 moment_addr:vector<string> data:DataJSON= OtherConfig;
    public static class TL_OtherConfig extends TLObject {

        public static int constructor = 0x73093373;

        public ArrayList<String> addrs = new ArrayList<>();
        public TLRPC.TL_dataJSON data;

        public static TLRPCFriendsHub.TL_OtherConfig TLdeserialize(AbstractSerializedData stream, int constructor, boolean exception) {

            if (TL_OtherConfig.constructor != constructor) {
                if (exception) {
                    throw new RuntimeException(String.format("------->can't parse magic %x in TL_PaymentOrderList", constructor));
                } else {
                    return null;
                }
            }

            TL_OtherConfig order = new TL_OtherConfig();
            order.readParams(stream, exception);
            return order;
        }

//        @Override
//        public void serializeToStream(AbstractSerializedData stream) {
//            stream.writeInt32(constructor);
//            order_info.serializeToStream(stream);
//            int size = users.size();
//            stream.writeInt32(size);
//            for (TLRPC.User user : users) {
//                user.serializeToStream(stream);
//            }
//        }

        public void readParams(AbstractSerializedData stream, boolean exception) {

            int magic = stream.readInt32(exception);
            if (magic != 0x1cb5c415) {
                if (exception) {
                    throw new RuntimeException(String.format("wrong Vector magic, got %x", magic));
                }
                return;
            }

            int size = stream.readInt32(exception);
            for (int i = 0; i < size; i++) {
                String addr = stream.readString(exception);
                addrs.add(addr);
            }

            data = TLRPC.TL_dataJSON.TLdeserialize(stream, stream.readInt32(exception), exception);

        }
    }
}