package com.ots;


import com.fasterxml.jackson.databind.JsonNode;
import lombok.extern.slf4j.Slf4j;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Base64;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import static java.nio.charset.StandardCharsets.UTF_8;

@Slf4j
public class decryption {
	private static final Logger log = LogManager.getLogger(decryption.class);
    /**
     * Decrypts a given input string using AES encryption with the provided key and IV.
     *
     * @param inputStr the string to be decrypted, base64-encoded
     * @param hashPassword the base64-encoded AES key
     * @param ivString the initialization vector (IV) for AES encryption
     * @return the decrypted string
     */
    public static String decryptAes(String inputStr, String hashPassword, String ivString) {
        final IvParameterSpec iv = new IvParameterSpec(ivString.getBytes());
        final Key key = new SecretKeySpec(Base64.getDecoder().decode(hashPassword), "AES");
        String decryptedString = inputStr.replace(" ","");
        try {
            byte[] content = Base64.getDecoder().decode(inputStr.replace(" ",""));
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.DECRYPT_MODE, key, iv);
            content = cipher.doFinal(content);
            decryptedString = new String(content, StandardCharsets.UTF_8);
        } catch (Exception e) {
            log.error("Error occurred while decrypting string: {}");
        }
        return decryptedString;
    }
    
    /**
     * Decrypts a given input string using AES encryption with the provided key and IV.
     *
     * @param inputStr the string to be decrypted, base64-encoded
     * @param hashPassword the base64-encoded AES key
     * @param ivString the initialization vector (IV) for AES encryption
     * @return the decrypted string
     */
    public static String decryptHexAes(String inputStr, String hashPassword, String ivString) {
        String decryptedMsg = inputStr;
        try {
            final byte[] inBytes = Base64.getDecoder().decode(inputStr);
            final byte[] keyValue = javax.xml.bind.DatatypeConverter.parseHexBinary(hashPassword);
            final SecretKeySpec key = new SecretKeySpec(keyValue, "AES");
            final byte[] iv = javax.xml.bind.DatatypeConverter.parseHexBinary(ivString);
            final Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.DECRYPT_MODE, key, new IvParameterSpec(iv));
            final byte[] clear = cipher.doFinal(inBytes);
            decryptedMsg = new String(clear, UTF_8);
        } catch (Exception e) {
            log.error("Error occurred while decrypting string: {}");
        }
        return decryptedMsg.trim();
    }
    
    /**
     * Decrypts the specified fields in a JSON object using AES encryption with the provided key and IV.
     *
     * @param jsonNode the JSON object to be decrypted
     * @param hashPassword the base64-encoded AES key
     * @param ivString the initialization vector (IV) for AES encryption
     * @param fields the fields to be decrypted
     */
    public static void decryptJson(JsonNode jsonNode, String hashPassword, String ivString, String... fields) {
        try {
            switch (jsonNode.getNodeType()) {
                case ARRAY:
                    for (JsonNode node : jsonNode) {
                        decryptJson(node, hashPassword, ivString, fields);
                    }
                    break;
                case OBJECT:
                    for (String field : fields) {
                        JsonNode node = jsonNode.get(field);
                        if (node == null) {
                            continue;
                        }
                        switch (node.getNodeType()) {
                            case STRING:
                                String decrypted = decryptAes(node.asText(), hashPassword, ivString);
                                ((com.fasterxml.jackson.databind.node.ObjectNode) jsonNode).put(field, decrypted);
                                break;
                            case OBJECT:
                                decryptJson(node, hashPassword, ivString, fields);
                                break;
                            case ARRAY:
                                for (JsonNode n : node) {
                                    decryptJson(n, hashPassword, ivString, fields);
                                }
                                break;
                            default:
                                break;
                        }
                    }
                    break;
                default:
                    break;
            }
        } catch (Exception e) {
            log.error("Error occurred while decrypting JSON: {}");
        }
    }
}

