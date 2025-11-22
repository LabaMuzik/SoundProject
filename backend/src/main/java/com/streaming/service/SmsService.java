package com.streaming.service;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class SmsService {
    private final Map<String,String> codes = new ConcurrentHashMap<>();
    private final Random rnd = new Random();

    public void sendCode(String phone){
        String code = String.format("%06d", rnd.nextInt(1_000_000));
        codes.put(phone, code);
        System.out.println("[SMS-STUB] code for "+phone+" => "+code);
        // In prod: integrate with Twilio or other provider here.
    }

    public boolean verifyCode(String phone, String code){
        return code != null && code.equals(codes.get(phone));
    }
}
