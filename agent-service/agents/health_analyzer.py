from langchain_openai import ChatOpenAI
from langchain.prompts import ChatPromptTemplate
from langchain.chains import LLMChain
import os
import logging

logger = logging.getLogger(__name__)

class HealthAnalyzer:
    """健康分析 Agent"""

    def __init__(self, api_key=None, api_base=None, model='gpt-3.5-turbo'):
        self.llm = ChatOpenAI(
            model=model,
            temperature=0.7,
            api_key=api_key or os.getenv("OPENAI_API_KEY"),
            base_url=api_base or os.getenv("API_BASE_URL", "https://api.openai.com/v1")
        )

    def analyze_profile(self, profile_data):
        """分析健康档案，识别潜在风险"""
        try:
            prompt = ChatPromptTemplate.from_template(
                """你是一位专业的健康顾问。请分析以下用户的健康档案，识别可能的健康风险。

用户信息：
- 姓名：{name}
- 年龄：{age}
- 性别：{gender}
- 既往病史：{medical_history}
- 家族病史：{family_history}
- 过敏史：{allergies}

请提供：
1. 潜在的遗传病风险
2. 需要注意的健康问题
3. 预防建议

以JSON格式返回：
{{
    "genetic_risks": [],
    "health_concerns": [],
    "prevention_advice": []
}}
"""
            )

            chain = LLMChain(llm=self.llm, prompt=prompt)
            result = chain.run(
                name=profile_data.get('name', ''),
                age=profile_data.get('age', ''),
                gender='男' if profile_data.get('gender') == 1 else '女',
                medical_history=profile_data.get('medicalHistory', '无'),
                family_history=profile_data.get('familyHistory', '无'),
                allergies=profile_data.get('allergies', '无')
            )

            return {"analysis": result}
        except Exception as e:
            logger.error(f"Profile analysis failed: {e}")
            return {"error": str(e)}

    def provide_advice(self, data):
        """基于体征数据提供健康建议"""
        try:
            prompt = ChatPromptTemplate.from_template(
                """你是一位专业的健康顾问。根据用户的体征数据，提供个性化的健康建议。

体征数据：
- 心率：{heart_rate} 次/分
- 血压：{blood_pressure}
- 血糖：{blood_sugar} mmol/L
- 体重：{weight} kg
- 睡眠：{sleep_hours} 小时

请提供具体的健康建议，包括饮食、运动、作息等方面。
"""
            )

            chain = LLMChain(llm=self.llm, prompt=prompt)
            vital_signs = data.get('vitalSigns', {})

            result = chain.run(
                heart_rate=vital_signs.get('heartRate', '未记录'),
                blood_pressure=f"{vital_signs.get('systolicPressure', '-')}/{vital_signs.get('diastolicPressure', '-')} mmHg",
                blood_sugar=vital_signs.get('bloodSugar', '未记录'),
                weight=vital_signs.get('weight', '未记录'),
                sleep_hours=vital_signs.get('sleepHours', '未记录')
            )

            return {"advice": result}
        except Exception as e:
            logger.error(f"Health advice failed: {e}")
            return {"error": str(e)}
