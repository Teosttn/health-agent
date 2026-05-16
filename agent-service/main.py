from flask import Flask, request, jsonify
from flask_cors import CORS
from agents.health_analyzer import HealthAnalyzer
from agents.abnormal_detector import AbnormalDetector
from agents.knowledge_query import KnowledgeQueryAgent
from agents.chat_agent import ChatAgent
import os
import pymysql
from dotenv import load_dotenv
import logging

load_dotenv()

logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)

app = Flask(__name__)
CORS(app)

def load_config_from_db():
    """从数据库加载配置"""
    try:
        conn = pymysql.connect(
            host=os.getenv('DB_HOST', 'localhost'),
            user=os.getenv('DB_USER', 'health'),
            password=os.getenv('DB_PASSWORD', 'health123'),
            database=os.getenv('DB_NAME', 'health_agent'),
            charset='utf8mb4'
        )
        with conn.cursor() as cursor:
            cursor.execute("SELECT config_key, config_value FROM system_config WHERE config_key IN ('api_key','api_base_url','api_model')")
            rows = cursor.fetchall()
        conn.close()
        db_config = {row[0]: row[1] for row in rows}
        logger.info(f"Loaded config from DB: keys={list(db_config.keys())}")
        return db_config
    except Exception as e:
        logger.warning(f"Could not load config from DB: {e}")
        return {}

# 配置管理（优先读数据库，回退到环境变量）
db_cfg = load_config_from_db()
config = {
    'api_key': db_cfg.get('api_key') or os.getenv('OPENAI_API_KEY', ''),
    'api_base_url': db_cfg.get('api_base_url') or os.getenv('API_BASE_URL', 'https://api.openai.com/v1'),
    'model': db_cfg.get('api_model') or os.getenv('MODEL', ''),
}

def default_model(api_base_url):
    """根据 API 地址推断默认模型"""
    if 'anthropic' in api_base_url:
        return 'claude-3-5-sonnet-20241022'
    if 'dashscope' in api_base_url:
        return 'qwen-plus'
    return 'gpt-3.5-turbo'

# 初始化 Agents
health_analyzer = None
abnormal_detector = None
knowledge_agent = None
chat_agent = None

def init_agents():
    """初始化所有 agents"""
    global health_analyzer, abnormal_detector, knowledge_agent, chat_agent
    try:
        health_analyzer = HealthAnalyzer(
            api_key=config['api_key'],
            api_base=config['api_base_url'],
            model=config['model'] or default_model(config['api_base_url'])
        )
        abnormal_detector = AbnormalDetector(
            api_key=config['api_key'],
            api_base=config['api_base_url'],
            model=config['model'] or default_model(config['api_base_url'])
        )
        knowledge_agent = KnowledgeQueryAgent(
            api_key=config['api_key'],
            api_base=config['api_base_url'],
            model=config['model'] or default_model(config['api_base_url'])
        )
        chat_agent = ChatAgent(
            api_key=config['api_key'],
            api_base=config['api_base_url'],
            model=config['model'] or default_model(config['api_base_url'])
        )
        logger.info("Agents initialized successfully")
    except Exception as e:
        logger.error(f"Failed to initialize agents: {e}")

init_agents()

@app.route('/health', methods=['GET'])
def health_check():
    return jsonify({"status": "ok", "model": config['model']})

@app.route('/api/config', methods=['GET'])
def get_config():
    """获取配置（不返回完整 API key）"""
    return jsonify({
        'model': config['model'] or default_model(config['api_base_url']),
        'api_base_url': config['api_base_url'],
        'api_key_configured': bool(config['api_key'])
    })

@app.route('/api/config', methods=['POST'])
def update_config():
    """更新配置"""
    try:
        data = request.json
        if 'api_key' in data:
            config['api_key'] = data['api_key']
        if 'api_base_url' in data:
            config['api_base_url'] = data['api_base_url']
        if 'model' in data and data['model']:
            config['model'] = data['model']

        # 重新初始化 agents
        init_agents()

        return jsonify({
            'success': True,
            'message': '配置更新成功'
        })
    except Exception as e:
        logger.error(f"Config update failed: {e}")
        return jsonify({
            'success': False,
            'message': str(e)
        }), 500

@app.route('/api/agent/analyze-profile', methods=['POST'])
def analyze_profile():
    """分析健康档案"""
    try:
        data = request.json
        result = health_analyzer.analyze_profile(data)
        return jsonify(result)
    except Exception as e:
        logger.error(f"Profile analysis failed: {e}")
        return jsonify({'error': str(e)}), 500

@app.route('/api/agent/detect-abnormal', methods=['POST'])
def detect_abnormal():
    """检测体征异常"""
    try:
        data = request.json
        result = abnormal_detector.detect(data)
        return jsonify(result)
    except Exception as e:
        logger.error(f"Abnormal detection failed: {e}")
        return jsonify({'error': str(e)}), 500

@app.route('/api/agent/query-knowledge', methods=['POST'])
def query_knowledge():
    """查询健康知识"""
    try:
        data = request.json
        query = data.get('query', '')
        result = knowledge_agent.query(query)
        return jsonify(result)
    except Exception as e:
        logger.error(f"Knowledge query failed: {e}")
        return jsonify({'error': str(e)}), 500

@app.route('/api/agent/health-advice', methods=['POST'])
def health_advice():
    """提供健康建议"""
    try:
        data = request.json
        result = health_analyzer.provide_advice(data)
        return jsonify(result)
    except Exception as e:
        logger.error(f"Health advice failed: {e}")
        return jsonify({'error': str(e)}), 500

@app.route('/api/agent/chat', methods=['POST'])
def chat():
    """对话接口"""
    try:
        data = request.json
        message = data.get('message', '')
        session_id = data.get('session_id', 'default')
        result = chat_agent.chat(message, session_id)
        return jsonify(result)
    except Exception as e:
        logger.error(f"Chat failed: {e}")
        return jsonify({'error': str(e)}), 500

@app.route('/api/agent/chat/history/<session_id>', methods=['GET'])
def get_chat_history(session_id):
    """获取对话历史"""
    try:
        history = chat_agent.get_history(session_id)
        return jsonify({'history': history})
    except Exception as e:
        logger.error(f"Get history failed: {e}")
        return jsonify({'error': str(e)}), 500

@app.route('/api/agent/chat/clear/<session_id>', methods=['DELETE'])
def clear_chat_history(session_id):
    """清除对话历史"""
    try:
        chat_agent.clear_history(session_id)
        return jsonify({'success': True, 'message': '对话历史已清除'})
    except Exception as e:
        logger.error(f"Clear history failed: {e}")
        return jsonify({'error': str(e)}), 500

if __name__ == '__main__':
    app.run(host='0.0.0.0', port=5000, debug=True)
