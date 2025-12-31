package im.rightkinghts.ui.hui.login;

import android.text.Editable;
import android.text.TextWatcher;

/**
 * @author: S
 * @last-modifier: S
 * @version: 1.0
 * @create-date: 2021/7/15 10:22
 * @last-modified-date: 2021/7/15 10:22
 * @description:
 */
public class PhoneSpaceWatcher implements TextWatcher {

    private int start;
    private int characterAction = -1;
    private int actionPosition;
    private boolean ignoreOnPhoneChange;

    //手机号格式，类似：--- ---- ----
    private String phoneNumberFormat;


    public PhoneSpaceWatcher(String phoneNumberFormat) {
        this.phoneNumberFormat = phoneNumberFormat;
    }

    @Override
    public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        if (count == 0 && after == 1) {
            characterAction = 1;
        } else if (count == 1 && after == 0) {
            if (s.charAt(start) == ' ' && start > 0) {
                characterAction = 3;
                actionPosition = start - 1;
            } else {
                characterAction = 2;
            }
        } else {
            characterAction = -1;
        }
    }

    @Override
    public void onTextChanged(CharSequence s, int start, int before, int count) {
        this.start = start;
    }

    @Override
    public void afterTextChanged(Editable s) {
        if (ignoreOnPhoneChange) {
            return;
        }
        int start = this.start;
        String phoneChars = "0123456789";
        String str = s.toString();
        if (characterAction == 3) {
            str = str.substring(0, actionPosition) + str.substring(actionPosition + 1);
            start--;
        }
        StringBuilder builder = new StringBuilder(str.length());
        for (int a = 0; a < str.length(); a++) {
            String ch = str.substring(a, a + 1);
            if (phoneChars.contains(ch)) {
                builder.append(ch);
            }
        }
        ignoreOnPhoneChange = true;
        if (phoneNumberFormat != null) {
            for (int a = 0; a < builder.length(); a++) {
                if (a < phoneNumberFormat.length()) {
                    if (phoneNumberFormat.charAt(a) == ' ') {
                        builder.insert(a, ' ');
                        a++;
                        if (start == a && characterAction != 2 && characterAction != 3) {
                            start++;
                        }
                    }
                } else {
                    builder.insert(a, ' ');
                    if (start == a + 1 && characterAction != 2 && characterAction != 3) {
                        start++;
                    }
                    break;
                }
            }
        }
        s.replace(0, s.length(), builder);
        ignoreOnPhoneChange = false;
    }

    public void setPhoneNumberFormat(String phoneNumberFormat) {
        this.phoneNumberFormat = phoneNumberFormat;
    }
}
