from langchain_openai import ChatOpenAI
from langchain.prompts import ChatPromptTemplate
from langchain.chains import LLMChain
import os
import logging

logger = logging.getLogger(__name__)

class KnowledgeQueryAgent:
    """知识库查询 Agent"""

    def __init__(self, api_key=None, api_base=None, model='gpt-3.5-turbo'):
        self.llm = ChatOpenAI(
            model=model,
            temperature=0.5,
            api_key=api_key or os.getenv("OPENAI_API_KEY"),
            base_url=api_base or os.getenv("API_BASE_URL", "https://api.openai.com/v1")
        )

    def query(self, user_query):
        """处理用户的健康咨询"""
        try:
            prompt = ChatPromptTemplate.from_template(
                """你是一位专业的健康顾问。用户咨询：

{query}

请提供专业、准确的健康信息，包括：
1. 相关疾病或症状的解释
2. 可能的原因
3. 建议的处理方式
4. 相关的健康知识

注意：如果涉及严重症状，请建议用户及时就医。
"""
            )

            chain = LLMChain(llm=self.llm, prompt=prompt)
            result = chain.run(query=user_query)

            return {
                'query': user_query,
                'answer': result
            }
        except Exception as e:
            logger.error(f"Knowledge query failed: {e}")
            return {
                'query': user_query,
                'error': str(e)
            }

    def extract_disease_keywords(self, symptoms):
        """从症状描述中提取疾病关键词"""
        try:
            prompt = ChatPromptTemplate.from_template(
                """用户描述了以下症状：

{symptoms}

请提取可能相关的疾病名称，以逗号分隔的列表返回。
只返回疾病名称，不要其他解释。
"""
            )

            chain = LLMChain(llm=self.llm, prompt=prompt)
            result = chain.run(symptoms=symptoms)

            keywords = [k.strip() for k in result.split(',')]

            return {
                'keywords': keywords
            }
        except Exception as e:
            logger.error(f"Keyword extraction failed: {e}")
            return {
                'keywords': [],
                'error': str(e)
            }
