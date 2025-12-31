package im.rightkinghts.messenger;

import android.text.TextUtils;

import im.rightkinghts.messenger.R;
import im.rightkinghts.tgnet.TLRPC;


/**
 * Copyright (C), 2020,
 *
 * @date: 2020/7/21 16:15
 * @description: 用户对象，用户判断用户的各种状态
 */
public class UserObject {

    /**
     * 是否被删除用户
     *
     * @param user 需要判断的用户
     * @return boolean
     */
    public static boolean isDeleted(TLRPC.User user) {
        return user == null || user instanceof TLRPC.TL_userDeleted_old2 || user instanceof TLRPC.TL_userEmpty || user.deleted;
    }

    /**
     * 是否自己的联系人
     *
     * @param user 需要判断的用户
     * @return boolean
     */
    public static boolean isContact(TLRPC.User user) {
        return user != null && (user instanceof TLRPC.TL_userContact_old2 || user.contact || user.mutual_contact);
    }

    /**
     * 是否是临时会话（非好友关系） 弃用，不准确
     *
     * @param user 需要判断的用户
     * @return true：临时会话   false：好友会话
     */
    @Deprecated
    public static boolean isTempConversation(TLRPC.User user) {
        return user != null && !(user instanceof TLRPC.TL_userContact_old2) && !user.bot && !user.support && !user.verified && !user.self && !user.mutual_contact;
    }

    /**
     * 是否时用户自己
     *
     * @param user 需要判断的用户
     * @return boolean
     */
    public static boolean isUserSelf(TLRPC.User user) {
        return user != null && (user instanceof TLRPC.TL_userSelf_old3 || user.self);
    }

    public static String getUserName(TLRPC.User user) {
//        if (user == null || isDeleted(user)) {
//            return LocaleController.getString("HiddenName", R.string.HiddenName);
//        }
//        String name = ContactsController.formatName(user.first_name, user.last_name);
//        return name.length() != 0 || user.phone == null || user.phone.length() == 0 ? name : PhoneFormat.getInstance().format("+" + user.phone);
        if (user == null || isDeleted(user)) {
            return LocaleController.getString("HiddenName", R.string.HiddenName);
        }
        if (user.id == 777000 && BuildVars.ENABLE_CHANGE_SYSTEM_NAME) {
            user.first_name = BuildVars.SYSTEM_NAME;
            user.last_name = BuildVars.SYSTEM_NAME;
        }
        if (!TextUtils.isEmpty(user.username)) {
            return user.username;
        }
        return LocaleController.getString("UnKnown", R.string.UnKnown);
    }

    public static String getName(TLRPC.User user) {

        if (user == null || isDeleted(user)) {
            return LocaleController.getString("HiddenName", R.string.HiddenName);
        }

        if (user.id == 777000 && BuildVars.ENABLE_CHANGE_SYSTEM_NAME) {
            user.first_name = BuildVars.SYSTEM_NAME;
            user.last_name = BuildVars.SYSTEM_NAME;
        }

//        if (!TextUtils.isEmpty(user.last_name)) {
//            return user.last_name;
//        }
        if (!TextUtils.isEmpty(user.first_name)) {
            return user.first_name;
        }
        return LocaleController.getString("UnKnown", R.string.UnKnown);
    }


    public static String getName(TLRPC.User user, int len) {
        String name = getName(user);
        if (name.length() > len) {
            name = name.substring(0, len);
            name = name + "...";
        }
        return name;
    }

    public static String getFirstName(TLRPC.User user) {
        return getFirstName(user, true);
    }

    public static String getFirstName(TLRPC.User user, boolean allowShort) {
        if (user == null || isDeleted(user)) {
            return "DELETED";
        }
        String name = user.first_name;
        if (TextUtils.isEmpty(name)) {
            name = user.last_name;
        }
//        else if (!allowShort && name.length() <= 2) {
//            return ContactsController.formatName(user.first_name, user.last_name);
//        }
        return !TextUtils.isEmpty(name) ? name : LocaleController.getString("HiddenName", R.string.HiddenName);
    }

    /**
     * 根据不同的国家获取相应写法的用户全名
     *
     * @param user 用户
     * @return 用户全名
     */
    public static String getFullName(TLRPC.User user) {
        if (user == null || isDeleted(user)) {
            return LocaleController.getString("HiddenName", R.string.HiddenName);
        }
        String firstName = user.first_name;
        if (firstName != null) {
            firstName = firstName.trim();
        }
        String lastName = user.last_name;
        if (lastName != null) {
            lastName = lastName.trim();
        }
        String result;
        if (!TextUtils.isEmpty(lastName)) {
            result = lastName;
        } else {
            if (!TextUtils.isEmpty(firstName)) {
                result = firstName.trim();
            } else {
                result = LocaleController.getString("UnKnown", R.string.UnKnown);
            }
        }
        /*if ((firstName == null || firstName.length() == 0) && (lastName == null || lastName.length() == 0)) {
            return LocaleController.getString("HiddenName", R.string.HiddenName);
        }*/
//        StringBuilder result = new StringBuilder((firstName != null ? firstName.length() : 0) + (lastName != null ? lastName.length() : 0) + 1);
//        if (LocaleController.nameDisplayOrder == 1) {
//            if (firstName != null && firstName.length() > 0) {
//                result.append(firstName);
//                if (lastName != null && lastName.length() > 0) {
//                    result.append(" ");
//                    result.append(lastName);
//                }
//            } else if (lastName != null && lastName.length() > 0) {
//                result.append(lastName);
//            }
//        } else {
//            if (lastName != null && lastName.length() > 0) {
//                result.append(lastName);
//                if (firstName != null && firstName.length() > 0) {
//                    result.append(" ");
//                    result.append(firstName);
//                }
//            } else if (firstName != null && firstName.length() > 0) {
//                result.append(firstName);
//            }
//        }
//        if ((result.length()) <= 1) {
//            result.append(LocaleController.getString("UnKnown", R.string.UnKnown));
//        }
        return result.toString();
    }
}
