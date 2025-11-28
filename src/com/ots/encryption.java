package com.ots;


import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.core.Logger;

import com.fasterxml.jackson.databind.JsonNode;

import lombok.extern.slf4j.Slf4j;

import java.security.Key;
import java.util.Base64;

@Slf4j
public class encryption {
    /**
     * Encrypts a given input string using AES encryption with the provided key and IV.
     *
     * @param inputStr the string to be encrypted
     * @param hashPassword the base64-encoded AES key
     * @param ivString the initialization vector (IV) for AES encryption
     * @return the encrypted string, base64-encoded
     */
	
	private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(encryption.class);
	
    public static String encryptAes(String inputStr, String hashPassword, String ivString) {
        final IvParameterSpec iv = new IvParameterSpec(ivString.getBytes());
        final Key key = new SecretKeySpec(Base64.getDecoder().decode(hashPassword), "AES");
        String encryptString = cleanBase64ForUrl(inputStr);
        try {
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.ENCRYPT_MODE, key, iv);
            encryptString = Base64.getEncoder().encodeToString(cipher.doFinal(inputStr.getBytes()));
        } catch (Exception e) {
            log.error("Error occurred while encrypting string: {}");
        }
        return encryptString;
    }
    
    /**
     * 清理用于URL传输的Base64字符串
     * 主要处理：空格转回+号，并移除其他可能存在的非法字符
     */
    private static String cleanBase64ForUrl(String base64Str) {
        if (base64Str == null) {
            return null;
        }
        
        // 1. 将URL中可能被转换的空格恢复为+号
        String cleaned = base64Str.replace(" ", "+");
        
        // 2. 移除所有非Base64标准字符（可选，增加健壮性）
        cleaned = cleaned.replaceAll("[^A-Za-z0-9+/=]", "");
        
        return cleaned;
    }

    /**
     * Encrypts the specified fields in a JSON object using AES encryption with the provided key and IV.
     *
     * @param jsonNode the JSON object to be encrypted
     * @param hashPassword the base64-encoded AES key
     * @param ivString the initialization vector (IV) for AES encryption
     * @param fields the fields to be encrypted
     */
    public static void encryptJson(JsonNode jsonNode, String hashPassword, String ivString, String... fields) {
        try {
            switch (jsonNode.getNodeType()) {
                case OBJECT:
                    for (String field : fields) {
                        JsonNode node = jsonNode.get(field);
                        if (node == null) {
                            continue;
                        }
                        switch (node.getNodeType()) {
                            case STRING:
                                String decrypted = encryptAes(node.asText(), hashPassword, ivString);
                                ((com.fasterxml.jackson.databind.node.ObjectNode) jsonNode).put(field, decrypted);
                                break;
                            case OBJECT:
                                encryptJson(node, hashPassword, ivString, fields);
                                break;
                            case ARRAY:
                                for (JsonNode n : node) {
                                    encryptJson(n, hashPassword, ivString, fields);
                                }
                                break;
                            default:
                                break;
                        }
                    }
                    break;
                case ARRAY:
                    for (JsonNode node : jsonNode) {
                        encryptJson(node, hashPassword, ivString, fields);
                    }
                    break;
                default:
                    break;
            }
        } catch (Exception e) {
            log.error("Error occurred while encrypting JSON: {}");
        }
    }
}
