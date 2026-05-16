from langchain_openai import ChatOpenAI
from langchain.schema import HumanMessage, AIMessage, SystemMessage
import logging

logger = logging.getLogger(__name__)

SYSTEM_PROMPT = """你是一位专业的健康顾问助手。你的职责是：
1. 回答用户关于健康、疾病、体征的问题
2. 提供专业的健康建议和指导
3. 解释医学术语和健康数据
4. 在必要时建议用户就医

请用友好、专业的语气回答，避免使用过于复杂的医学术语。
如果涉及严重症状或疾病，请务必建议用户及时就医。"""

class ChatAgent:
    """对话 Agent，支持上下文记忆"""

    def __init__(self, api_key=None, api_base=None, model='gpt-3.5-turbo'):
        self.llm = ChatOpenAI(
            model=model,
            temperature=0.7,
            api_key=api_key,
            base_url=api_base or "https://api.openai.com/v1"
        )
        self.sessions = {}

    def _get_history(self, session_id):
        return self.sessions.setdefault(session_id, [])

    def chat(self, message, session_id='default'):
        try:
            history = self._get_history(session_id)
            messages = [SystemMessage(content=SYSTEM_PROMPT)] + history + [HumanMessage(content=message)]
            response = self.llm.invoke(messages)
            answer = response.content
            history.append(HumanMessage(content=message))
            history.append(AIMessage(content=answer))
            return {'message': message, 'response': answer, 'session_id': session_id}
        except Exception as e:
            logger.error(f"Chat failed: {e}")
            return {'error': str(e), 'message': '抱歉，处理您的消息时出现错误，请稍后重试。'}

    def get_history(self, session_id='default'):
        history = self._get_history(session_id)
        return [{'role': 'user' if isinstance(m, HumanMessage) else 'assistant', 'content': m.content} for m in history]

    def clear_history(self, session_id='default'):
        self.sessions[session_id] = []
        logger.info(f"Cleared history for session: {session_id}")
