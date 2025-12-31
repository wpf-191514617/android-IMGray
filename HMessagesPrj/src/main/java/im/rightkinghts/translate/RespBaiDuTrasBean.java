package im.rightkinghts.translate;

import java.util.List;

/**
 * Copyright (C), 2020,
 *
 *
 *
 * @version: 1.0
 * @create-date: 2020/8/25 10:04
 * @last-modify-date: 2020/8/25 10:04
 * @description:
 */
public class RespBaiDuTrasBean {

      private String from;
      private String to;
      private List<TransResult> trans_result;
      private String error_code;


      public class TransResult{

          private String src;
          private String dst;

          public String getSrc() {
              return src;
          }

          public void setSrc(String src) {
              this.src = src;
          }

          public String getDst() {
              return dst;
          }

          public void setDst(String dst) {
              this.dst = dst;
          }

          @Override
          public String toString() {
              return "TransResult{" +
                      "src='" + src + '\'' +
                      ", dst='" + dst + '\'' +
                      '}';
          }
      }

    public String getFrom() {
        return from;
    }

    public String getTo() {
        return to;
    }

    public void setTo(String to) {
        this.to = to;
    }

    public List<TransResult> getTrans_result() {
        return trans_result;
    }

    public void setTrans_result(List<TransResult> trans_result) {
        this.trans_result = trans_result;
    }

    public String getError_code() {
        return error_code;
    }

    public void setError_code(String error_code) {
        this.error_code = error_code;
    }

    public void setFrom(String from) {
        this.from = from;
    }

    @Override
    public String toString() {
        return "RespBaiDuTrasBean{" +
                "from='" + from + '\'' +
                ", to='" + to + '\'' +
                ", trans_result=" + trans_result +
                ", error_code='" + error_code + '\'' +
                '}';
    }
}
