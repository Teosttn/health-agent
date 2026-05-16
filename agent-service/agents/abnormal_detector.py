from langchain_openai import ChatOpenAI
from langchain.prompts import ChatPromptTemplate
from langchain.chains import LLMChain
import os
import logging

logger = logging.getLogger(__name__)

class AbnormalDetector:
    """异常检测 Agent"""

    def __init__(self, api_key=None, api_base=None, model='gpt-3.5-turbo'):
        self.llm = ChatOpenAI(
            model=model,
            temperature=0.3,
            api_key=api_key or os.getenv("OPENAI_API_KEY"),
            base_url=api_base or os.getenv("API_BASE_URL", "https://api.openai.com/v1")
        )

        # 正常范围参考值
        self.normal_ranges = {
            'heart_rate': (60, 100),
            'systolic_pressure': (90, 140),
            'diastolic_pressure': (60, 90),
            'blood_sugar': (3.9, 6.1),
            'temperature': (36.0, 37.3)
        }

    def detect(self, vital_signs):
        """检测体征异常"""
        try:
            abnormalities = []

            # 检查心率
            heart_rate = vital_signs.get('heartRate')
            if heart_rate:
                if heart_rate < self.normal_ranges['heart_rate'][0]:
                    abnormalities.append({
                        'type': '心率过低',
                        'value': heart_rate,
                        'severity': 2
                    })
                elif heart_rate > self.normal_ranges['heart_rate'][1]:
                    abnormalities.append({
                        'type': '心率过快',
                        'value': heart_rate,
                        'severity': 2
                    })

            # 检查血压
            systolic = vital_signs.get('systolicPressure')
            diastolic = vital_signs.get('diastolicPressure')
            if systolic and diastolic:
                if systolic > 140 or diastolic > 90:
                    abnormalities.append({
                        'type': '高血压',
                        'value': f"{systolic}/{diastolic}",
                        'severity': 3
                    })
                elif systolic < 90 or diastolic < 60:
                    abnormalities.append({
                        'type': '低血压',
                        'value': f"{systolic}/{diastolic}",
                        'severity': 2
                    })

            # 检查血糖
            blood_sugar = vital_signs.get('bloodSugar')
            if blood_sugar:
                if blood_sugar > 6.1:
                    abnormalities.append({
                        'type': '血糖偏高',
                        'value': blood_sugar,
                        'severity': 2 if blood_sugar < 7.0 else 3
                    })
                elif blood_sugar < 3.9:
                    abnormalities.append({
                        'type': '血糖偏低',
                        'value': blood_sugar,
                        'severity': 2
                    })

            # 如果有异常，使用 LLM 生成详细分析
            if abnormalities:
                analysis = self._analyze_abnormalities(abnormalities, vital_signs)
                return {
                    'has_abnormal': True,
                    'abnormalities': abnormalities,
                    'analysis': analysis
                }

            return {
                'has_abnormal': False,
                'message': '体征数据正常'
            }
        except Exception as e:
            logger.error(f"Abnormal detection failed: {e}")
            return {
                'has_abnormal': False,
                'error': str(e)
            }

    def _analyze_abnormalities(self, abnormalities, vital_signs):
        """使用 LLM 分析异常情况"""
        try:
            abnormal_desc = ', '.join([f"{a['type']}({a['value']})" for a in abnormalities])

            prompt = ChatPromptTemplate.from_template(
                """你是一位专业的医疗顾问。用户出现以下体征异常：

异常情况：{abnormalities}

请提供：
1. 可能的原因
2. 健康风险
3. 应对建议（是否需要就医）

请用简洁专业的语言回答。
"""
            )

            chain = LLMChain(llm=self.llm, prompt=prompt)
            result = chain.run(abnormalities=abnormal_desc)

            return result
        except Exception as e:
            logger.error(f"Abnormality analysis failed: {e}")
            return "分析异常情况时出现错误，请稍后重试。"
