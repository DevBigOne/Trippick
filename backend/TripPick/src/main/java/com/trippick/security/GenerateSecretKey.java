package com.trippick.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Encoders;
import javax.crypto.SecretKey;

public class GenerateSecretKey {
	
     public static void main(String[] args) {
         // 최신 API를 사용하여 HS512 알고리즘용 키 생성
         SecretKey key = Jwts.SIG.HS512.key().build();

         // 생성된 키를 Base64 문자열로 인코딩
         String base64Key = Encoders.BASE64.encode(key.getEncoded());

         System.out.println("생성된 Base64 비밀 키:");
         System.out.println(base64Key);
     }
}