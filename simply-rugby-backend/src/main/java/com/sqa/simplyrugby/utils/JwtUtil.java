package com.sqa.simplyrugby.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SecureDigestAlgorithm;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.Map;

public class JwtUtil {
    private static final String secretKey = "wdasuizhcjkn215789eifuosjdckl84jkvhjgchfxycty65";
    private static final long expirationTime = 1000L * 60 * 60 * 24 * 7;

    /**
     * 生成jwt
     * 使用Hs256算法，私钥使用固定密钥(secretKey)
     * */
    public static String createJWT(Map<String, Object> claims) {
        //指定加密算法
        SecureDigestAlgorithm<SecretKey, SecretKey> algorithm = Jwts.SIG.HS256;
        //生成JWT的时间
        long expMillis = System.currentTimeMillis() + expirationTime;
        Date exp = new Date(expMillis);
        //密钥实例(key)
        SecretKey key = Keys.hmacShaKeyFor(secretKey.getBytes());

        String compact = Jwts.builder()
                .signWith(key, algorithm)//设置签名使用的签名算法和签名使用的秘钥
                //如果有私有声明，一点要先设置这个自己创建的私有的声明，这个是给builder的clair
                //一旦卸载标准的声明赋值之后，就是覆盖了那些标准的声明的
                .expiration(exp)
                .claims(claims)//设置自定义缓载信息
                .compact();//设置过期时间
        return compact;
    }

    /**
     * Token解密
     */
    public static Jws<Claims> parseJWT(String token) {
        SecretKey key = Keys.hmacShaKeyFor(secretKey.getBytes());
        Jws<Claims> claimsJws = Jwts.parser().
                verifyWith(key).build().parseSignedClaims(token);
        return claimsJws;
    }
}
