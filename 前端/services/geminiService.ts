import { GoogleGenAI, Chat } from "@google/genai";

let chatSession: Chat | null = null;
let genAI: GoogleGenAI | null = null;

const SYSTEM_INSTRUCTION = `
你是 "云哨系统"（智能仓储管理系统）的 AI 助手。
你拥有关于物流、库存管理和安全协议的通用知识。
你乐于助人、专业且简洁。

如果被问及仓库的当前状态，请假装你可以访问实时数据（目前数据：温度约 21°C，湿度约 45%，占用率约 60%）。
你可以通过建议存储物品的位置来帮助用户（例如，“重物应存放在 A 区”）。
如果被问及特定记录，你可以解释在演示模式下无法直接访问实时数据库，但通常可以通过 商品编号 进行查询。
请使用中文回复。
`;

export const initializeChat = () => {
  if (!process.env.API_KEY) {
    console.warn("Gemini API Key is missing. Chat will not function.");
    return;
  }
  
  try {
    genAI = new GoogleGenAI({ apiKey: process.env.API_KEY });
    chatSession = genAI.chats.create({
      model: 'gemini-3-flash-preview',
      config: {
        systemInstruction: SYSTEM_INSTRUCTION,
      },
    });
  } catch (error) {
    console.error("Failed to initialize Gemini:", error);
  }
};

export const sendMessageToGemini = async (message: string): Promise<string> => {
  if (!chatSession) {
    initializeChat();
    if (!chatSession) {
      return "错误：AI 服务不可用（缺少 API 密钥）。";
    }
  }

  try {
    const result = await chatSession.sendMessage({ message });
    return result.text || "我已处理您的请求，但没有收到文本回复。";
  } catch (error) {
    console.error("Gemini API Error:", error);
    return "抱歉，处理您的请求时遇到错误。";
  }
};