package com.test;

import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

import javax.crypto.Cipher;
import javax.crypto.NoSuchPaddingException;

import com.ots.config;
import com.ots.decryption;
import com.ots.encryption;
import com.ots.piiEncrypter;
import com.util.UtilConnection;

public class NovaX_test {

	public static void main(String[] args) throws NoSuchAlgorithmException, NoSuchPaddingException {
		// TODO Auto-generated method stub
		
//		UtilConnection utilconn = new UtilConnection();
//		try {
//			System.out.println(utilconn.getConnection());
//			System.out.println("连接成功");
//		} catch (SQLException e) {
//			// TODO Auto-generated catch block
//			e.printStackTrace();
//		}

		String str = "123";
//		String hashpass = "10101010101010101010101010101010";
////		String iv = "1256345knhgv56jy";
//		piiEncrypter pii = new piiEncrypter();
//		String iv = pii.nextRandomIV();
//		

//				
//		encryption en = new encryption();
//		String encrypt = en.encryptAes(str, hashpass, iv);
//		System.out.println(encrypt);
//		System.out.println(iv);
//		System.out.println(quarter);
//		
//		decryption de = new decryption();
//		String decrypt = de.decryptAes(encrypt, hashpass, iv);
//		System.out.println(decrypt);
		
		config config = new config();
		
	    LocalDate currentDate = LocalDate.now();
   	    int currentMonth = currentDate.getMonthValue();
	    //int currentMonth = 5;
		String quarter = config.getQuarter(currentMonth);
		System.out.println("key_label:"+quarter);
		
		
		String key_label = "CIM_Q1:DmEf94/lDPXhFW2eg4ZTJYPY2DGbQl7uAu7M9cMY1Q0=,CIM_Q2:3DYu/Ib5xbMYPONUNYcEJgddJ8HTGkRW8vTw0WmmAmM=,CIM_Q3:UceFw0jHQRQd1SC22gh3M5abfncxnpoLy0A3ZpHKAfU=,CIM_Q4:j/Qg93cm9ym+eVWHTsEjm5CvELfySUP9WyIMX+m1Y2E=";
//		Map<String,String> apikey = config.extractKeyLabels(key_label);
	    Map<String, String> apikey = config.parseCIMString(key_label);
		String keylabel = apikey.get(quarter);
		System.out.println("key:"+keylabel);
		
		piiEncrypter pii = new piiEncrypter();
		String iv = pii.nextRandomIV();
		System.out.println("iv:"+iv);
		
		
		
		encryption en = new encryption();
//		String encrypt = en.encryptAes("TEST2", keylabel, iv);
//		System.out.println("encrypt:"+encrypt);
//		String Bo = en.encryptAes("1200032444", keylabel, iv);
//		System.out.println("Bo:"+Bo);
//		String nowTv = en.encryptAes("1200032457", keylabel, iv);
//		System.out.println("nowTv:"+nowTv);
//		String number = en.encryptAes("21000376000363", keylabel, iv);
//		System.out.println("number:"+number);
//		String FIxline = en.encryptAes("23322654", keylabel, iv);
//		System.out.println("FIxline:"+FIxline);
//		String HKID = en.encryptAes("R325518(1)", keylabel, iv);
//		System.out.println("HKID:"+HKID);
//		String HKID1 = en.encryptAes("A667053(1)", keylabel, iv);
//		System.out.println("HKID:"+HKID1);
//		
//		String MobileNum = en.encryptAes("69159980", keylabel, iv);
//		System.out.println("MobileNum:"+MobileNum);
//		
//		String MobileNum1 = en.encryptAes("80897330", keylabel, iv);
//		System.out.println("MobileNum:"+MobileNum1);
		
		System.out.println("==============================================");
		
		
		decryption de = new decryption();
//		String decrypt = de.decryptAes("eHuBvKTA6dWXkLQ/nlNxew==", "3DYu/Ib5xbMYPONUNYcEJgddJ8HTGkRW8vTw0WmmAmM=", "3KAvg9VBIGFkGB7B");
//		String decrypt1 = de.decryptAes("aZwViqygdehoMLmeYHV18Q==", "DmEf94/lDPXhFW2eg4ZTJYPY2DGbQl7uAu7M9cMY1Q0=", "VIxGFeV/mwonF51n");
//		System.out.println("docNum:"+decrypt1);
//		String decrypt2 = de.decryptAes("utjPrfUrzRyhq0JbKnjD0g==", "DmEf94/lDPXhFW2eg4ZTJYPY2DGbQl7uAu7M9cMY1Q0=", "/IzZB2/GhSoBNTGK");
//		System.out.println("lastName:"+decrypt2);
//		String decrypt3 = de.decryptAes("275sZe/iGPspX3BTW00JhQ==", "DmEf94/lDPXhFW2eg4ZTJYPY2DGbQl7uAu7M9cMY1Q0=", "/IzZB2/GhSoBNTGK");
//		System.out.println("firstName:"+decrypt3);
//		String decrypt4 = de.decryptAes("wvGeE2h6o/Qye2ABkOhtHA==", "DmEf94/lDPXhFW2eg4ZTJYPY2DGbQl7uAu7M9cMY1Q0=", "KYJXkUejM137OOOJ");
//		System.out.println("value:"+decrypt4);
//		String decrypt5 = de.decryptAes("WDo/uIbvmfFiswkTxY810A==", "DmEf94/lDPXhFW2eg4ZTJYPY2DGbQl7uAu7M9cMY1Q0=", "8vJvlh9OJE4hYUA6");
//		System.out.println("value:"+decrypt5);
		
		System.out.println("==============================================");
		
//		---------floor

//		String floor1 = de.decryptAes("yxJfAVkQDDB9Qda5jMu9Rw==", "DmEf94/lDPXhFW2eg4ZTJYPY2DGbQl7uAu7M9cMY1Q0=", "GA9tOSJFyCb1MNto");
//		System.out.println("floor1:"+floor1);
//		String floor7 = de.decryptAes("F/NjZ1qH9H1E5uVsCaNdUQ==", "DmEf94/lDPXhFW2eg4ZTJYPY2DGbQl7uAu7M9cMY1Q0=", "B8rg6n3zmCIfTTHH");
//		System.out.println("floor7:"+floor7);
//		String floor8 = de.decryptAes("h01N486iZCxI0pBEuAGGKg==", "DmEf94/lDPXhFW2eg4ZTJYPY2DGbQl7uAu7M9cMY1Q0=", "B8rg6n3zmCIfTTHH");
//		System.out.println("floor8:"+floor8);
//		String floor9 = de.decryptAes("s2QHxdi/ekO7Fc14RENoeA==", "DmEf94/lDPXhFW2eg4ZTJYPY2DGbQl7uAu7M9cMY1Q0=", "B8rg6n3zmCIfTTHH");
//		System.out.println("floor9:"+floor9);
		
		String floor9 = de.decryptAes("s2QHxdi/ekO7Fc14RENoeA==", "DmEf94/lDPXhFW2eg4ZTJYPY2DGbQl7uAu7M9cMY1Q0=", "B8rg6n3zmCIfTTHH");
		System.out.println("floor9:"+floor9);

	}
}
