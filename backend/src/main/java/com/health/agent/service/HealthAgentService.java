package com.health.agent.service;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

@Service
public class HealthAgentService {

    @Value("${openai.api-key:your-api-key}")
    private String apiKey;

    @Value("${openai.base-url:https://api.openai.com}")
    private String baseUrl;

    @Autowired
    private SystemConfigService systemConfigService;

    private final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(120, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build();

    private String getEffectiveApiKey() {
        String dbKey = systemConfigService.getConfigValue("api_key");
        return (dbKey != null && !dbKey.isBlank()) ? dbKey : apiKey;
    }

    private String getEffectiveBaseUrl() {
        String dbUrl = systemConfigService.getConfigValue("api_base_url");
        return (dbUrl != null && !dbUrl.isBlank()) ? dbUrl : (baseUrl + "/v1");
    }

    private String getEffectiveModel() {
        String dbModel = systemConfigService.getConfigValue("api_model");
        return (dbModel != null && !dbModel.isBlank()) ? dbModel : "gpt-3.5-turbo";
    }

    private String chat(String prompt) {
        JSONObject body = new JSONObject();
        body.put("model", getEffectiveModel());

        JSONArray messages = new JSONArray();
        JSONObject message = new JSONObject();
        message.put("role", "user");
        message.put("content", prompt);
        messages.add(message);
        body.put("messages", messages);

        Request request = new Request.Builder()
            .url(getEffectiveBaseUrl() + "/chat/completions")
            .header("Authorization", "Bearer " + getEffectiveApiKey())
            .header("Content-Type", "application/json")
            .post(RequestBody.create(body.toJSONString(), MediaType.get("application/json")))
            .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                return "AI 服务暂时不可用，请稍后再试。";
            }
            String responseBody = response.body().string();
            JSONObject json = JSON.parseObject(responseBody);
            return json.getJSONArray("choices")
                .getJSONObject(0)
                .getJSONObject("message")
                .getString("content");
        } catch (IOException e) {
            return "AI 服务连接失败：" + e.getMessage();
        }
    }

    public String analyzeHealthProfile(Map<String, Object> profileData) {
        String prompt = String.format("""
            你是一位专业的健康顾问。请分析以下用户的健康档案，识别可能的健康风险。

            用户信息：
            - 姓名：%s
            - 年龄：%s
            - 性别：%s
            - 既往病史：%s
            - 家族病史：%s
            - 过敏史：%s

            请提供：
            1. 潜在的遗传病风险
            2. 需要注意的健康问题
            3. 预防建议

            请用简洁专业的语言回答。
            """,
            profileData.get("name"),
            profileData.get("age"),
            profileData.getOrDefault("gender", 1).equals(1) ? "男" : "女",
            profileData.getOrDefault("medicalHistory", "无"),
            profileData.getOrDefault("familyHistory", "无"),
            profileData.getOrDefault("allergies", "无")
        );
        return chat(prompt);
    }

    public String detectAbnormal(Map<String, Object> vitalSigns) {
        StringBuilder abnormalities = new StringBuilder();

        Object hr = vitalSigns.get("heartRate");
        if (hr != null) {
            int heartRate = ((Number) hr).intValue();
            if (heartRate < 60) abnormalities.append("心率过低(").append(heartRate).append("), ");
            else if (heartRate > 100) abnormalities.append("心率过快(").append(heartRate).append("), ");
        }

        Object sys = vitalSigns.get("systolicPressure");
        Object dia = vitalSigns.get("diastolicPressure");
        if (sys != null && dia != null) {
            int systolic = ((Number) sys).intValue();
            int diastolic = ((Number) dia).intValue();
            if (systolic > 140 || diastolic > 90)
                abnormalities.append("高血压(").append(systolic).append("/").append(diastolic).append("), ");
            else if (systolic < 90 || diastolic < 60)
                abnormalities.append("低血压(").append(systolic).append("/").append(diastolic).append("), ");
        }

        Object bs = vitalSigns.get("bloodSugar");
        if (bs != null) {
            double bloodSugar = ((Number) bs).doubleValue();
            if (bloodSugar > 6.1) abnormalities.append("血糖偏高(").append(bloodSugar).append("), ");
            else if (bloodSugar < 3.9) abnormalities.append("血糖偏低(").append(bloodSugar).append("), ");
        }

        if (abnormalities.length() == 0) {
            return "体征数据正常，请继续保持良好的生活习惯。";
        }

        String prompt = String.format("""
            你是一位专业的医疗顾问。用户出现以下体征异常：

            异常情况：%s

            请提供：
            1. 可能的原因
            2. 健康风险
            3. 应对建议（是否需要就医）

            请用简���专业的语言回答。
            """, abnormalities.toString());

        return chat(prompt);
    }

    @SuppressWarnings("unchecked")
    public String provideHealthAdvice(Map<String, Object> data) {
        Map<String, Object> vitalSigns = (Map<String, Object>) data.get("vitalSigns");
        if (vitalSigns == null) return "请先提供体征数据。";

        String prompt = String.format("""
            你是一位专业的健康顾问。根据用户的体征数据，提供个性化的健康建议。

            体征数据：
            - 心率：%s 次/分
            - 血压：%s/%s mmHg
            - 血糖：%s mmol/L
            - 体重：%s kg
            - 睡眠：%s 小时

            请提供具体的健康建议，包括饮食、运动、作息等方面。
            """,
            vitalSigns.getOrDefault("heartRate", "未记录"),
            vitalSigns.getOrDefault("systolicPressure", "-"),
            vitalSigns.getOrDefault("diastolicPressure", "-"),
            vitalSigns.getOrDefault("bloodSugar", "未记录"),
            vitalSigns.getOrDefault("weight", "未记录"),
            vitalSigns.getOrDefault("sleepHours", "未记录")
        );
        return chat(prompt);
    }

    public String queryKnowledge(String query) {
        String prompt = String.format("""
            你是一位专业的健康顾问。用户咨询：

            %s

            请提供专业、准确的健康信息，包括：
            1. 相关疾病或症状的解释
            2. 可能的原因
            3. 建议的处理方式
            4. 相关的健康知识

            注意：如果涉及严重症状，请建议用户及时就医。
            """, query);
        return chat(prompt);
    }

    public void streamChat(String prompt, Consumer<String> onChunk) throws IOException {
        JSONObject body = new JSONObject();
        body.put("model", getEffectiveModel());
        body.put("stream", true);

        JSONArray messages = new JSONArray();
        JSONObject message = new JSONObject();
        message.put("role", "user");
        message.put("content", prompt);
        messages.add(message);
        body.put("messages", messages);

        Request request = new Request.Builder()
            .url(getEffectiveBaseUrl() + "/chat/completions")
            .header("Authorization", "Bearer " + getEffectiveApiKey())
            .header("Content-Type", "application/json")
            .post(RequestBody.create(body.toJSONString(), MediaType.get("application/json")))
            .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                onChunk.accept("AI 服务暂时不可用，请稍后再试。");
                return;
            }

            BufferedReader reader = new BufferedReader(new InputStreamReader(response.body().byteStream()));
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("data: ")) {
                    String data = line.substring(6);
                    if ("[DONE]".equals(data)) break;

                    try {
                        JSONObject json = JSON.parseObject(data);
                        JSONArray choices = json.getJSONArray("choices");
                        if (choices != null && !choices.isEmpty()) {
                            JSONObject delta = choices.getJSONObject(0).getJSONObject("delta");
                            if (delta != null && delta.containsKey("content")) {
                                String content = delta.getString("content");
                                if (content != null) {
                                    onChunk.accept(content);
                                }
                            }
                        }
                    } catch (Exception e) {
                        // Skip invalid JSON
                    }
                }
            }
        }
    }

    public void streamQueryKnowledge(String query, Consumer<String> onChunk) throws IOException {
        String prompt = String.format("""
            你是一位专业的健康顾问。用户咨询：

            %s

            请提供专业、准确的健康信息，包括：
            1. 相关疾病或症状的解释
            2. 可能的原因
            3. 建议的处理方式
            4. 相关的健康知识

            注意：如果涉及严重症状，请建议用户及时就医。
            """, query);
        streamChat(prompt, onChunk);
    }
}
