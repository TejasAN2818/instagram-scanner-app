package com.example.instascanner.service;

import com.example.instascanner.entity.InstagramProfile;
import com.example.instascanner.repository.InstagramProfileRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.util.Base64;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.web.client.RestTemplate;

@Service
public class ScannerService {

        @Autowired
        private InstagramProfileRepository repository;

        @Value("${gemini.api.key}")
        private String geminiApiKey;

        public String scan(MultipartFile file) {

                try {

                        System.out.println("=========== START SCAN ===========");

                        // IMAGE TO BASE64

                        String base64Image = Base64.getEncoder()
                                        .encodeToString(
                                                        file.getBytes());

                        System.out.println("IMAGE CONVERTED TO BASE64");

                        // PROMPT

                        String prompt = "Analyze this Instagram profile screenshot. " +
                                        "Extract username, fullName, bio, followers, " +
                                        "followingCount, posts, category. " +
                                        "If category is null, detect category from bio. " +
                                        "Return ONLY valid JSON.";

                        // REQUEST BODY

                        String requestBody = "{\n" +
                                        "  \"contents\": [\n" +
                                        "    {\n" +
                                        "      \"parts\": [\n" +
                                        "        {\n" +
                                        "          \"text\": \"" + prompt + "\"\n" +
                                        "        },\n" +
                                        "        {\n" +
                                        "          \"inline_data\": {\n" +
                                        "            \"mime_type\": \"image/png\",\n" +
                                        "            \"data\": \"" + base64Image + "\"\n" +
                                        "          }\n" +
                                        "        }\n" +
                                        "      ]\n" +
                                        "    }\n" +
                                        "  ]\n" +
                                        "}";

                        System.out.println("=========== REQUEST BODY CREATED ===========");

                        RestTemplate restTemplate = new RestTemplate();

                        HttpHeaders headers = new HttpHeaders();

                        headers.setContentType(
                                        MediaType.APPLICATION_JSON);

                        HttpEntity<String> entity = new HttpEntity<>(
                                        requestBody,
                                        headers);

                        String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-flash-latest:generateContent?key="
                                        + geminiApiKey;

                        System.out.println("=========== GEMINI URL ===========");
                        System.out.println(url);

                        ResponseEntity<String> response = null;

                        int retryCount = 0;

                        while (retryCount < 5) {

                                try {

                                        response = restTemplate.exchange(
                                                        url,
                                                        HttpMethod.POST,
                                                        entity,
                                                        String.class);

                                        break;

                                } catch (Exception ex) {

                                        retryCount++;

                                        System.out.println(
                                                        "Retry Attempt: " + retryCount);

                                        Thread.sleep(5000);
                                }
                        }

                        System.out.println("=========== RESPONSE STATUS ===========");
                        System.out.println(response.getStatusCode());

                        String result = response.getBody();

                        System.out.println("=========== FULL GEMINI RESPONSE ===========");
                        System.out.println(result);

                        // EXTRACT AI RESPONSE TEXT

                        String aiText = extractAiText(result);

                        System.out.println("=========== EXTRACTED AI TEXT ===========");
                        System.out.println(aiText);

                        InstagramProfile profile = new InstagramProfile();

                        profile.setUsername(
                                        extractValue(
                                                        aiText,
                                                        "username"));

                        profile.setFullName(
                                        extractValue(
                                                        aiText,
                                                        "fullName"));

                        profile.setBio(
                                        extractValue(
                                                        aiText,
                                                        "bio"));

                        profile.setCategory(
                                        extractValue(
                                                        aiText,
                                                        "category"));

                        // FIXED EXTRACTION

                        profile.setFollowers(
                                        parseLong(
                                                        extractRawValue(
                                                                        aiText,
                                                                        "followers")));

                        profile.setFollowingCount(
                                        parseLong(
                                                        extractRawValue(
                                                                        aiText,
                                                                        "followingCount")));

                        profile.setPosts(
                                        parseInt(
                                                        extractRawValue(
                                                                        aiText,
                                                                        "posts")));

                        System.out.println("=========== CHECKING DUPLICATE ===========");

                        boolean alreadyExists = repository.existsByUsername(
                                        profile.getUsername());

                        if (alreadyExists) {

                                System.out.println("USERNAME ALREADY EXISTS");

                                return "ALREADY_EXISTS";
                        }

                        System.out.println("=========== SAVING TO DATABASE ===========");

                        repository.save(profile);

                          System.out.println("=========== SAVING TO Google sheet ===========");

                        sendToGoogleSheets(profile);

                        System.out.println("=========== SAVE SUCCESS ===========");

                        return "SUCCESS";

                } catch (Exception e) {

                        System.out.println("=========== ERROR OCCURRED ===========");

                        e.printStackTrace();

                        return "ERROR : " + e.getMessage();
                }
        }

        // Share to Google sheet

        private void sendToGoogleSheets(
                        InstagramProfile profile) {

                try {

                        String scriptUrl = "https://script.google.com/macros/s/AKfycbw36ZypuTV1Li1M6jSdNs55F-gJ4sOC3JvFmNaXPpMHPSWxXmNnhhCVeLxMxfMxy-_G/exec";

                        RestTemplate restTemplate = new RestTemplate();

                        HttpHeaders headers = new HttpHeaders();

                        headers.setContentType(
                                        MediaType.APPLICATION_JSON);

                        String json = "{"
                                        + "\"username\":\"" + profile.getUsername() + "\","
                                        + "\"fullName\":\"" + profile.getFullName() + "\","
                                        + "\"followers\":\"" + profile.getFollowers() + "\","
                                        + "\"followingCount\":\"" + profile.getFollowingCount() + "\","
                                        + "\"posts\":\"" + profile.getPosts() + "\","
                                        + "\"category\":\"" + profile.getCategory() + "\","
                                        + "\"bio\":\"" + profile.getBio() + "\""
                                        + "}";

                        HttpEntity<String> request = new HttpEntity<>(
                                        json,
                                        headers);

                        restTemplate.postForObject(
                                        scriptUrl,
                                        request,
                                        String.class);

                        System.out.println(
                                        "GOOGLE SHEETS SUCCESS");

                } catch (Exception e) {

                        System.out.println(
                                        "GOOGLE SHEETS FAILED");

                        e.printStackTrace();
                }
        }

        // EXTRACT AI TEXT

        private String extractAiText(
                        String response) {

                try {

                        ObjectMapper mapper = new ObjectMapper();

                        JsonNode root = mapper.readTree(response);

                        String text = root
                                        .get("candidates")
                                        .get(0)
                                        .get("content")
                                        .get("parts")
                                        .get(0)
                                        .get("text")
                                        .asText();

                        text = text
                                        .replace("```json", "")
                                        .replace("```", "")
                                        .trim();

                        return text;

                } catch (Exception e) {

                        e.printStackTrace();

                        return "";
                }
        }

        // EXTRACT STRING VALUE

        private String extractValue(
                        String json,
                        String key) {

                try {

                        Pattern pattern = Pattern.compile(
                                        "\"" + key +
                                                        "\"\\s*:\\s*\"(.*?)\"");

                        Matcher matcher = pattern.matcher(json);

                        if (matcher.find()) {

                                return matcher.group(1);
                        }

                        return "";

                } catch (Exception e) {

                        return "";
                }
        }

        // EXTRACT RAW VALUE

        private String extractRawValue(
                        String json,
                        String key) {

                try {

                        ObjectMapper mapper = new ObjectMapper();

                        JsonNode root = mapper.readTree(json);

                        JsonNode valueNode = root.get(key);

                        if (valueNode == null) {
                                return "0";
                        }

                        return valueNode.asText();

                } catch (Exception e) {

                        return "0";
                }
        }

        // PARSE LONG

        private Long parseLong(
                        String value) {

                try {

                        value = value
                                        .replace(",", "")
                                        .trim()
                                        .toUpperCase();

                        if (value.contains("K")) {

                                double num = Double.parseDouble(
                                                value.replace("K", ""));

                                return (long) (num * 1000);
                        }

                        if (value.contains("M")) {

                                double num = Double.parseDouble(
                                                value.replace("M", ""));

                                return (long) (num * 1000000);
                        }

                        return Long.parseLong(value);

                } catch (Exception e) {

                        return 0L;
                }
        }

        // PARSE INTEGER

        private Integer parseInt(
                        String value) {

                try {

                        value = value
                                        .replace(",", "")
                                        .trim();

                        return Integer.parseInt(value);

                } catch (Exception e) {

                        return 0;
                }
        }
}