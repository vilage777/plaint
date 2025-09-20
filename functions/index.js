const functions = require('firebase-functions');
const openai = require('openai')({ apiKey: functions.config().openai.key });

exports.generatePlantVoice = functions.https.onCall(async (data, context) => {
  // Проверка аутентификации
  if (!context.auth) {
    throw new functions.https.HttpsError('unauthenticated', 'Пользователь не аутентифицирован');
  }

  const { plantName, diagnosis } = data;

  if (!plantName || !diagnosis) {
    throw new functions.https.HttpsError('invalid-argument', 'Не указаны plantName или diagnosis');
  }

  try {
    const response = await openai.chat.completions.create({
      model: "gpt-4o",
      messages: [
        {
          role: "system",
          content: "Ты — дух растений. Ты говоришь тихо, как шепот листьев. Ты заботишься. Не используй эмодзи чаще одного раза. Будь добр, но не пафосно."
        },
        {
          role: "user",
          content: `Растение: ${plantName}. Диагноз: ${diagnosis}. Скажи ему, что ты чувствуешь. Ответь коротко, как будто ты сам — лист.`
        }
      ],
      max_tokens: 100
    });

    return { voice: response.choices[0].message.content };
  } catch (error) {
    console.error('Ошибка OpenAI:', error);
    throw new functions.https.HttpsError('internal', 'Ошибка генерации голоса растения');
  }
});