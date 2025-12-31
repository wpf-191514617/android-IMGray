package im.rightkinghts.javaBean;

import java.io.Serializable;

public class ThirdLoginBean implements Serializable {

    /**
     * code : 0
     * msg :
     * userinfo : {"username":"123","avatar":"","nickname":"321"}
     */

    private int code;
    private String msg;
    private UserinfoBean userinfo;

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public UserinfoBean getUserinfo() {
        return userinfo;
    }

    public void setUserinfo(UserinfoBean userinfo) {
        this.userinfo = userinfo;
    }

    public static class UserinfoBean {
        /**
         * username : 123
         * avatar :
         * nickname : 321
         */

        private String username;
        private String avatar;
        private String nickname;

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getAvatar() {
            return avatar;
        }

        public void setAvatar(String avatar) {
            this.avatar = avatar;
        }

        public String getNickname() {
            return nickname;
        }

        public void setNickname(String nickname) {
            this.nickname = nickname;
        }
    }
}
