const admin = require('firebase-admin');

if (!admin.apps.length) {
  admin.initializeApp({
    credential: admin.credential.cert({
      projectId: process.env.FIREBASE_PROJECT_ID,
      clientEmail: process.env.FIREBASE_CLIENT_EMAIL,
      privateKey: process.env.FIREBASE_PRIVATE_KEY?.replace(/\\n/g, '\n'),
    }),
  });
}

module.exports = async function handler(req, res) {
  res.setHeader('Access-Control-Allow-Origin', '*');
  if (req.method !== 'POST') return res.status(405).send('Use POST method');

  const { fcmToken, callerName, callerImage, roomName, callerId, type, isVideoCall, messageText } = req.body;

  if (!fcmToken) return res.status(400).json({ error: 'Missing fcmToken' });

  // Strictly check for the string "false"
  const isVideoStr = (isVideoCall === false || isVideoCall === 'false') ? "false" : "true";

  try {
    const message = {
      token: fcmToken,
      data: {
        type: type || 'incoming_call',
        callerName: callerName || "Someone",
        callerImage: callerImage || "",
        roomName: roomName || "",
        callerId: callerId || "",
        isVideoCall: isVideoStr,
        messageText: messageText || ""
      },
      android: { priority: 'high' }
    };

    const response = await admin.messaging().send(message);
    return res.status(200).json({ success: true, messageId: response });
  } catch (error) {
    return res.status(500).json({ error: error.toString() });
  }
};