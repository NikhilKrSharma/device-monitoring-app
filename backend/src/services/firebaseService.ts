import admin from 'firebase-admin';

// Initialize Firebase Admin SDK
// This requires a service account JSON file
if (process.env.FIREBASE_SERVICE_ACCOUNT_PATH) {
  try {
    const serviceAccount = require(process.env.FIREBASE_SERVICE_ACCOUNT_PATH);
    admin.initializeApp({
      credential: admin.credential.cert(serviceAccount),
    });
  } catch (error) {
    console.warn('Firebase Service Account not found or invalid. FCM features will be mocked.');
  }
}

export const sendSyncSignal = async (fcmToken: string) => {
  if (!admin.apps.length) {
    console.log(`Mocking FCM Sync Signal to token: ${fcmToken}`);
    return { success: true, messageId: 'mock-id' };
  }

  const message = {
    data: {
      action: 'SYNC_NOW',
    },
    token: fcmToken,
  };

  try {
    const response = await admin.messaging().send(message);
    return { success: true, messageId: response };
  } catch (error) {
    console.error('Error sending FCM message:', error);
    throw error;
  }
};

export const sendAlertNotification = async (fcmToken: string, title: string, body: string, data: any) => {
  if (!admin.apps.length) {
    console.log(`Mocking Alert Notification to token: ${fcmToken} - ${title}: ${body}`);
    return { success: true, messageId: 'mock-id' };
  }

  const message = {
    notification: { title, body },
    data: { ...data },
    token: fcmToken,
  };

  try {
    const response = await admin.messaging().send(message);
    return { success: true, messageId: response };
  } catch (error) {
    console.error('Error sending FCM notification:', error);
    throw error;
  }
};
