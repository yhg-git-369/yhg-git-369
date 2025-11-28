package com.ots;

import org.apache.commons.lang3.tuple.Pair;

import javax.crypto.Cipher;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Map;

public class piiEncrypter {
    private static String CIM_Q1 = "DmEf94/lDPXhFW2eg4ZTJYPY2DGbQl7uAu7M9cMY1Q0=";
    private static String CIM_Q2 = "3DYu/Ib5xbMYPONUNYcEJgddJ8HTGkRW8vTw0WmmAmM=";
    private static String CIM_Q3 = "UceFw0jHQRQd1SC22gh3M5abfncxnpoLy0A3ZpHKAfU";
    private static String CIM_Q4 = "j/Qg93cm9ym+eVWHTsEjm5CvELfySUP9WyIMX+m1Y2E=";


//    public static void main(String[] args) throws Exception {
//        String plainText = "xxx";
//        Pair<String, String> keyTuple = getKey();
//        String iv = nextRandomIV();
//        String encryptedData = encrypt(plainText, keyTuple.getRight(), iv);
//
//        Map<String, String> headers = Map.of(
//                "encryptedData", encryptedData,
//                "iv", iv,
//                "keyLabel", keyTuple.getLeft()
//                );
//    }

    /**
     * Get the key based on the current quarter of the year
     *
     * @return Pair of key label and key value
     */
    private static Pair<String, String> getKey() {
        // get quarter number of the year
        int quarter = (int) Math.ceil((double) java.time.LocalDate.now().getMonthValue() / 3);
        switch (quarter) {
            case 1:
                return Pair.of("NGCC_Q1", CIM_Q1);
            case 2:
                return Pair.of("NGCC_Q2", CIM_Q2);
            case 3:
                return Pair.of("NGCC_Q3", CIM_Q3);
            case 4:
                return Pair.of("NGCC_Q4", CIM_Q4);
            default:
                return Pair.of("NGCC_Q1", CIM_Q1);
        }
    }

    /**
     * AES/CBC/PKCS5Padding encrypt the input string with the given key and iv
     */
    static String encrypt(String inputStr, String keyInBase64, String ivString) throws Exception {
        final IvParameterSpec iv = new IvParameterSpec(ivString.getBytes());
        final Key encryptionKey = new SecretKeySpec(Base64.getDecoder().decode(keyInBase64), "AES");

        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.ENCRYPT_MODE, encryptionKey, iv);
        byte[] content = cipher.doFinal(inputStr.getBytes());
        content = Base64.getEncoder().encode(content);
        return new String(content, StandardCharsets.UTF_8);
    }

    /**
     * Generate a random IV for AES/CBC/PKCS5Padding
     */
    public String nextRandomIV() throws NoSuchAlgorithmException, NoSuchPaddingException {
        SecureRandom random = SecureRandom.getInstance("SHA1PRNG");
        int blockSize = Cipher.getInstance("AES/CBC/PKCS5Padding").getBlockSize();
        byte[] b = new byte[blockSize];
        random.nextBytes(b);
        String base64Iv = Base64.getEncoder().encodeToString(b);
        return toBeSize(blockSize, base64Iv);
    }

    static String toBeSize(int size, String beChanged) {
        StringBuilder finalString = new StringBuilder();
        if (beChanged.length() < size) {
        	for (int i = 0; i < (size - beChanged.length()); i++) {
        	    finalString.append("0");
        	}
            return beChanged + finalString;
        } else if (beChanged.length() > size) {
            finalString = new StringBuilder(beChanged.substring(0, size));
            return finalString.toString();
        } else {
            return beChanged;
        }
    }
  
}