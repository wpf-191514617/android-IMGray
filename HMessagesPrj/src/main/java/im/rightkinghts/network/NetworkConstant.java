package im.rightkinghts.network;

/**
 * 网络相关配置常量
 */
public class NetworkConstant {

    // 端口
    public static final String PORT = "30755";
    // 域名
    public static final String DOMAIN = "127.0.0.1";


    /////////    oss    ////////////
    // 是否支持oss
    public static final boolean isSpportOSS = false;
    //oss当前环境
    public static final String ENABLE_SETTING ="BW-755-";
    //oss请求域名
    public static final String OSS_URL = "sdfkjn755fvb.com";



    ////////     doh   ////////////
    // 是否支持oss
    public static final boolean isSpportDOH = false;
    // 是否是加密doh
    public static final boolean isEncryptionDOH = false;
    // doh
    public static final String[] HOST = {"https://d299v3a2yb1xsm.cloudfront.net/dns-query", "https://d3v6elax59b8nz.cloudfront.net/dns-query"};
    // doh域名
    public static final String dohDomain = "cn.bw755.com";
    //DOH解密KEY
    public static final String DOH_AEC_KEY = "2Xfh9wHOyXMPb5Th";
    //DOH解密IV
    public static final String DOH_AEC_IV_KEY = "GyVqLZYgo8HGdwl1";



    ////////      dot    ////////////
    // 是否支持dot
    public static final boolean isSpportDOT = false;
    public static final String dotDomain = "cn.bw677.com";
    public static final String dotHost="43.198.114.85";
    public static final Integer dotPort = 1153;
    public static final String dotBS = "47im"; // dot标识
    // 是否加密
    public static final boolean isEncryption = true;
    // dot解密key
    public static final String dotKey = "xB5bh6gkckFAvucj";
    // dot解密iv
    public static final String dotIv = "Jhh9KeRYSrq389Vd";



    /// ////////////// 游戏盾相关 /////////////////////
    // 千鸟游戏盾
    public static final boolean isA = true;
    // 千鸟游戏盾key
    public static final String AKEY = "ZnhMQklURllQdm9oOGEvSmxCUFhVRklycG1RTEgzZ2ZOcGQzbkpRWHVDQXhNUjlubWhhN2ptQ00rUloweEFmdGd2N25KR3psN1QzMWx1VHZlbmh5RnFpNUlRWWxtRW1wd0ZzRk1HNERYMzJheVdiV0dNTlZKVWk2dWMySGlYcmZqeDlrVlMzUllpTCtnZWxCOVZia1dqZ280ejdrbENSYTRaSk1BdFM4aDdlNnNsbGJnMUh1R21wT0NLSWs4UDZOZGh0OE1MNDJBdG8rY3l5emtIUVVuTHI0RzBRbFhxdE50NXlyTGMydnZIWVplNURiOTYzbzZZcS9DQVBGR1JvUW10ekRta0lrSkdrVERzV1M2Z09MKzZ3NXFTbWcvOEtOWmVlYk40QXdUYWhEZVRWZHAxbmY2eitrQmc3ZU9xc2piU1h6VStIcWhqSFIvcmtjMHZQQ1REYTN4Y0lhMk1xTkR2Rmc4RmhFTnN2ckJ6K0ozTHozdjlrU2RwWTZYcC9CTlJEalRNdmtVblBOejZCQndsVk5uYWcwYldrb2lLaXR0Y2xqVmE3LzJ2NVBrZ3o5UzZtczByUzlFdXdKZTlubis2cmlMUTM0c0N2MnNQUGhHbmJQbDBjc1JPUVRPeGUxL2pvSklVaXNsSTczOTB0bHFYanRjWTU2OUV1b2thYXRuTlBIMm5UNCtxa0czUzBCTm9iZC9odkUxVnd5WHl6TzdBaFMvbVpJenNzL0tOcE1DRkgvZ0w0K2lYN0NWa1VuTFVrSXVjbVBzTGxsRE9jT0xXT1NYOHY3U20yTzR2Vm9SYUVUSG1hTjlia09uRlVWYkdROEFRYkhYWVZya3JZS0ovU0xJUVJmbWMvdlhkVDJ0YTRFdUIxeHhqV09yVlZFbVJzYTNhRHBkNGlhZmxQejNRNkoyUHRHQnhtUU8rSU1BczYvS0NVcUQ1c2s2RUtPUVdyUml0ZExLMlFoZDNSK3VKRTRIdjloWU5kZEIxZWQ5NEhiMWhuWkVJaW5IUjI2UDQyeUdFMytLTnQ5MXdMT2dFWk5tQ0QzTTBsSEdGNVhUald2SnVkc3ZvZ3pJYjJpZXd5d20rWVJuNTgxL3JSM3VWbmFwUmZ2SHFMalF3YXd6SzFaTmw0SEEwSUVqYnZ3bS82azU3S1NnaHFGL1lnNkZOd0ExWDBVUjgya1BIRzhGWVZGY1FZcDdaSDFaOUlIWmtvN2h0anJ0b0RManJ4aGs4Ly9vVnBmUUFHNW81aGlLaHhpNjAvc1dPcVVENEY4d2VWK0FvV3hZcWlhMmZoRUROQUNrTWV6V3l5WlhPZERsV3FxalMzWk04OU9CRFFid1ltSEhmNE1iQkNmSEg0cElIRitLTlgvZmY0bzJJT3hzMkJpQVM3YkRjcGVGemtzcFB0cFlKN2R3czgzY3BmYk43L1dmWmxUOGhMV0cwcmNsWHFpa3JnSnFHTjNLRWppb3Z5STRDSVFpenV0dlZ0NFJCTmVqQ2FFcTNQVjl4RG1pbWluWDQwZHBMZzZZRHVoZERYb1ZyUkplcHJuODlhaTdhbkowZFhoMDQ0enJUMGYxbTU2eXRyWEpqaW1odzNlNWdDV2x4ZzBpN0xaNm5rc3JSVU45bFo2VENUajFiRFgrV1RmM0dQWElsRFVDQjBUd0I5SDRaZ01Ec3BZcHVIc2VGdTZ1OHYwc0lyZ3gyOU82Nkhud2IxYjZIV0ppQ3Y4c294V2JnPT0=";
    // 游戏盾IP
    public static final String QNIPAddress = "127.0.0.1";
    //游戏盾端口
    public static final int APORT = 30755;



    //////////////////// 迈克游戏盾 ////////////////////////
    public static final boolean isB = false;
    // 迈克游戏盾key
    public static final String BKEY = "CIMSEAEYz77i/AMov5aVwQYwzQ06zQ3EncvW0tqdhY6Ii4iNiIuKioaTnd7Pz+DW252Fnd3a2YuOjIbZkoneioeSi4fZjpLdjoaNko+LjY2Mjt7ZhoiK2p2Tnczc19rb4M3K09qdheTEncvGz9qdhZ378PL+9vHg7erz+p2Tncne08ranYWd7dDd2o+LiIiOi5Kc+5ySnO2Oj5yE18vLz8yFkJCc9PrmnJKOjIqHh4aHiY+HkdzQzJHez5LYyt7R2MXX0MqR0sbO3NPQytuR3NDSkJz0+uacnZOd1NrG4NPW0tbLnYWOjcKTxJ3Lxs/anYWd+/Dy/vbx4O3q8/qdk53J3tPK2p2Fnd7IzI6Okpz7nJKc7Y6PnITXy8vPzIWQkMyMkd7PktrezMuSjpHe0t7F0NHeyMyR3NDSkJz0+uackJz0+uacnZOd1NrG4NPW0tbLnYWPwpPEncvGz9qdhZ327+D79u36/Oudk53J3tPK2p2F5J2OjoaRho6RjoyGkY6IhYeNh42dk52LjZGOhoyRjY2JkY6Ji4WHjYeNnZOdi4yRjoyHkY6NhpGOiIuFh42HjZ2TnYuMkY6MhpGNjI+Rh4uFh42HjZ2TnYuMkY6MhpGKi5GJjIWHjYeNneKTndTaxuDT1tLWy52Fj8KTxJ3Lxs/anYWd+/Dy/vbx4O3q8/qdk53J3tPK2p2FnevextPQi4qIiJKc+5ySnO2Oj5yE18vLz8yFkJCc9PrmnJKOjIqHh4aGiImHkdzQzJHez5Ld2tbV1tHYkdLGztzT0MrbkdzQ0pCc9PrmnJ2TndTaxuDT1tLWy52Fjo3Ck8Sdy8bP2p2Fnfbv4Pv27fr8652Tncne08ranYXknY6RjoqRjYuMkYeIhYeNh42dk52Ojo6RjYyOkYmHkY2MhoWHjYeNnZOdjoqPkY6Kh5GKjpGIjYWHjYeNnZOdjoiKkY2LkY6LkYaPhYeNh42dk52HjpGJhpGOiZGOjY2Fh42HjZ3ik53U2sbg09bS1sudhY/Ck8Sdy8bP2p2Fnfvw8v728eDt6vP6nZOdyd7TytqdhZ3b2sna09DPiI6SnPeckpztjo+chNfLy8/MhZCQzIyR3s+S2t7My5KOkd7S3sXQ0d7IzJHc0NKQnPT65pyQnPT65pydk53U2sbg09bS1sudhY/Ck8Sdy8bP2p2Fnfvw8v728eDt6vP6nZOdyd7TytqdhZ3b2sna09DPiIzL0NTG0JKc+5ySnO2Oj5yE18vLz8yFkJDMjJHez5LR0M3L19rezMuSjpHe0t7F0NHeyMyR3NDSkJz0+uackJz0+uacnZOd1NrG4NPW0tbLnYWPwpPEncvGz9qdhZ378PL+9vHg7erz+p2Tncne08ranYWd8trN2tuGiomSnPuckpztjo+chNfLy8/MhZCQnPT65pySjoyKh4aPj4uPjZHc0MyR3s+SzNfe0djX3taR0sbO3NPQytuR3NDSkJz0+uacnZOd1NrG4NPW0tbLnYWOjcKTxJ3Lxs/anYWd9u/g+/bt+vzrnZOdyd7TytqdheSdjo+OkYuMkY2KjZGOjY+Fh42HjZ2TnY6KjZGOjImRhomRjY+IhYeNh42dk52LhpGNjI2Rh4uRiomFh42HjZ2TnYmNkY2Mi5GJj5GOjoaFh42HjZ2TnYeNkY6KiZGOi5GOj4mFh42HjZ3ik53U2sbg09bS1sudhY/Ck8Sdy8bP2p2Fnfvw8v728eDt6vP6nZOdyd7TytqdhZ3H0sbX1dzPxcnOkpz7nJKc7Y6PnITXy8vPzIWQkMyMkd7PktrezMuSjpHe0t7F0NHeyMyR3NDSkJz0+uackJz0+uacnZOd1NrG4NPW0tbLnYWPwpPEncvGz9qdhZ378PL+9vHg7erz+p2Tncne08ranYWd/M3eyNmKh4eJkpz7nJKc7Y6PnITXy8vPzIWQkJz0+uacko6MioeGj42Pj4uR3NDMkd7PktzX2tHY28qR0sbO3NPQytuR3NDSkJz0+uacnZOd1NrG4NPW0tbLnYWOjcKTxJ3Lxs/anYWd+/Dy/vbx4O3q8/qdk53J3tPK2p2FndvaydrT0M+IjczQytOSnPuckpztjo+chNfLy8/MhZCQzIyR3s+S0dDNy9fa3szLko2R3tLexdDR3sjMkdzQ0pCc9PrmnJCc9PrmnJ2TndTaxuDT1tLWy52Fj8KTxJ3Lxs/anYWd+/Dy/vbx4O3q8/qdk53J3tPK2p2FndnN2trX1JKc+5ySnO2Oj5yE18vLz8yFkJCc9PrmnJHQzMyS3NGS19DR2NTQ0diR3tPWxsrR3MyR3NDSkJz0+uacnZOd1NrG4NPW0tbLnYWPwuLC";
    // 游戏盾IP
    public static final String MKNIPAddress = "127.0.0.1";
    //游戏盾端口
    public static final int BPORT = 30816;

}
