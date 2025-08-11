package com.svt.crypto;

import com.svt.utils.common.Constants;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.Key;
import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;

@Repository
public class HybridEncrDecr {
	
	private static final Logger logger = LoggerFactory.getLogger(HybridEncrDecr.class);
	
	public static String getEncryptedRequestPacket(String requestPacket) throws IOException, NoSuchAlgorithmException, InvalidKeySpecException, NoSuchPaddingException, InvalidKeyException, InvalidAlgorithmParameterException, IllegalBlockSizeException, BadPaddingException {
      
		Map<String, Object> finalMap = new HashMap<>();
        Gson gson = new GsonBuilder().disableHtmlEscaping().create();
        SecretKey secretKey = generateSecretKey(generate16DigitRandomNumber());
        byte[] ivBytes = generateIv();
        finalMap.put("requestId", "");
        finalMap.put("service", "SVT");
        finalMap.put("encryption", true); 
        finalMap.put("encryptedKey", getEncodedData(encryptRSA(secretKey.getEncoded(), (PublicKey) getAsymmetricKey("REQUEST_PUBLIC_KEY"))));
        finalMap.put("oaepHashingAlgorithm", "NONE"); 
        finalMap.put("iv", getEncodedData(ivBytes));
        finalMap.put("encryptedData", getEncodedData(encryptAES(requestPacket.getBytes(), secretKey, new IvParameterSpec(ivBytes))));
        finalMap.put("clientInfo", "");
        finalMap.put("optionalParam", "");
        logger.info("In getEncryptedRequestPacket before to json finalMap"+ finalMap);
        return gson.toJson(finalMap);
        
    }
		   
    
    public static String getDecryptedResponsePacket(String encryptedResponsePacket) throws IOException, NoSuchAlgorithmException, InvalidKeySpecException, NoSuchPaddingException, InvalidKeyException, InvalidAlgorithmParameterException, IllegalBlockSizeException, BadPaddingException {
        JsonObject jsonObject = new JsonParser().parse(encryptedResponsePacket).getAsJsonObject();
        byte[] decryptedAESKey = decryptRSA(getDecodedData(jsonObject.get("encryptedKey").getAsString()),
                (PrivateKey) getAsymmetricKey("RESPONSE_PRIVATE_KEY")),
                decryptedData = decryptAES(getDecodedData(jsonObject.get("encryptedData").getAsString()),
                        new SecretKeySpec(decryptedAESKey, 0, decryptedAESKey.length, "AES"),
                        new IvParameterSpec(getDecodedData(jsonObject.get("iv").getAsString())));
    	logger.info("Response decryptedData::::::" + decryptedData);
    	String afterDecrypt = new String(decryptedData);
		String newDecrypteddata = afterDecrypt.substring(afterDecrypt.indexOf("{\""));
        JsonNode result = extractValidJson(new String(newDecrypteddata));
        if (result != null) {
        	logger.info("Extracted JSON::::::" + result.toPrettyString());
        }
        return result.toPrettyString();
    }

    private static Key getAsymmetricKey(String keyName) throws IOException, NoSuchAlgorithmException, InvalidKeySpecException {
        Properties properties = new Properties();
        String filePath = Constants.getFilepath()  + File.separator + "SVT_LSM_MON_Keys.properties";
//        String filePath = "D:\\Intekhab\\Weblogic\\user_projects\\domains\\base_domain\\SRVConfig\\CPCS_MDM_Keys.properties";
        try (FileInputStream fis = new FileInputStream(filePath)) {
            properties.load(fis);
        }
        String encodedKey = properties.getProperty(keyName);
        return (keyName.contains("PUBLIC_KEY")) ? getPublicKey(encodedKey) : getPrivateKey(encodedKey);
    //	return getPrivateKey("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");

    }

    private static SecretKey generateSecretKey(String randomNumber) {
        return new SecretKeySpec(randomNumber.getBytes(), "AES");
    }

    public static byte[] encryptAES(byte[] requestPaacket, SecretKey secretKey, IvParameterSpec iv) throws NoSuchAlgorithmException, NoSuchPaddingException, InvalidKeyException, InvalidAlgorithmParameterException, IllegalBlockSizeException, BadPaddingException {
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.ENCRYPT_MODE, secretKey, iv);
        return cipher.doFinal(requestPaacket);
    }

    public static byte[] decryptAES(byte[] encryptedPayload, SecretKey secretKey, IvParameterSpec iv) throws NoSuchAlgorithmException, NoSuchPaddingException, InvalidKeyException, InvalidAlgorithmParameterException, IllegalBlockSizeException, BadPaddingException {
//        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.DECRYPT_MODE, secretKey, iv);
        return cipher.doFinal(encryptedPayload);
    }

    public static byte[] encryptRSA(byte[] encodedSecretKey, PublicKey publicKey) throws NoSuchAlgorithmException, NoSuchPaddingException, InvalidKeyException, InvalidAlgorithmParameterException, IllegalBlockSizeException, BadPaddingException {
        Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
        cipher.init(Cipher.ENCRYPT_MODE, publicKey);
        return cipher.doFinal(encodedSecretKey);
    }

    public static byte[] decryptRSA(byte[] input, PrivateKey privateKey) throws InvalidKeyException, NoSuchAlgorithmException, NoSuchPaddingException, IllegalBlockSizeException, BadPaddingException {
        Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");  //reverted 13-05-2025
        cipher.init(Cipher.DECRYPT_MODE, privateKey);
        return cipher.doFinal(input);
    }

    private static byte[] generateIv() {
        byte[] ivBytes = new byte[16];
        new SecureRandom().nextBytes(ivBytes);
        return ivBytes;
    }

    private static String getEncodedData(byte[] byteArray) {
        return Base64.getEncoder().encodeToString(byteArray);
    }

    private static byte[] getDecodedData(String data) {
        return Base64.getDecoder().decode(data);
    }

    private static PublicKey getPublicKey(String encodedPublicKey) throws NoSuchAlgorithmException, InvalidKeySpecException {
        return KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(getDecodedData(encodedPublicKey)));
    }

    private static PrivateKey getPrivateKey(String encodedPrivateKey) throws NoSuchAlgorithmException, InvalidKeySpecException {
        return KeyFactory.getInstance("RSA").generatePrivate(new PKCS8EncodedKeySpec(getDecodedData(encodedPrivateKey)));
    }

    private static String generate16DigitRandomNumber() {
        SecureRandom random = new SecureRandom();
        long min = 1_000_000_000_000_000L, max = 9_999_999_999_999_999L;
        long number = min + ((long) (random.nextDouble() * (max - min + 1)));
        return Long.toString(number);
    }
    
    public static  JsonNode extractValidJson(String packet) {
        try {
            // Locate first '{' and last '}'
            int start = packet.indexOf('{');
            int end = packet.lastIndexOf('}');

            if (start != -1 && end != -1 && end > start) {
                // Strip off junk before first '{' and after last '}'
                String cleanJson = packet.substring(start, end + 1);
            	logger.info("cleanJson we got::::::"+cleanJson);

                // Parse JSON
                ObjectMapper mapper = new ObjectMapper();
                return mapper.readTree(cleanJson);
            } else {
            	logger.info("JSON start/end not found.");
            }
        } catch (Exception e) {
        	logger.info("JSON parsing error: " + e.getMessage());
        }
        return null;
    }
    
    public  String  cleanJSON(String packet) throws JsonMappingException, JsonProcessingException {
    	 ObjectMapper mapper = new ObjectMapper();

    	    // Remove non-breaking spaces and other invisible unicode characters
    	    String cleanedPacket = packet.replaceAll("[\\u00A0\\u2007\\u202F]", " ");  // non-breaking spaces
    	    cleanedPacket = cleanedPacket.replaceAll("[^\\x20-\\x7E\\x0A\\x0D]", ""); // remove non-ASCII (except line breaks)
    	    cleanedPacket = cleanedPacket.replaceAll("\\s+", " ").trim();

    	    logger.info("cleanedPacket::::" + cleanedPacket);

    	    JsonNode node = mapper.readTree(cleanedPacket);
    	    String compactJson = mapper.writeValueAsString(node);

    	    logger.info("compactJson::::" + compactJson);
	return compactJson;  
    }
    
//  public static void main(String[] args) throws Exception {
////String requestPacket = "abcd";
////String finalRequestPacket = getEncryptedRequestPacket(requestPacket);
////System.out.println("getEncryptedRequestPacket : " + finalRequestPacket);
//String encryptedRresponsePacket = new String(Files.readAllBytes(Paths.get(
//        "D:\\Intekhab\\Weblogic\\user_projects\\domains\\base_domain\\CLB\\CPCS_Response_Encrypted.txt")));
//String getDecryptedResponsePacket = getDecryptedResponsePacket(encryptedRresponsePacket);
//System.out.println("\n\n\n getDecryptedResponsePacket : " + getDecryptedResponsePacket);
//}

}
