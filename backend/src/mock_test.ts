import axios from 'axios';

const BASE_URL = 'http://localhost:3000';

async function runTest() {
  console.log('--- Starting Parental Control System Test ---');

  try {
    // 1. Register Parent
    console.log('1. Registering parent...');
    const regRes = await axios.post(`${BASE_URL}/auth/register`, {
      email: 'parent@example.com',
      password: 'password123'
    });
    console.log('Parent registered:', regRes.data);

    // 2. Login Parent
    console.log('2. Logging in...');
    const loginRes = await axios.post(`${BASE_URL}/auth/login`, {
      email: 'parent@example.com',
      password: 'password123'
    });
    const token = loginRes.data.token;
    console.log('Logged in, token received.');

    // 3. Generate Pairing Code
    console.log('3. Generating pairing code...');
    const pairCodeRes = await axios.post(`${BASE_URL}/devices/pairing-code`, 
      { alias: 'Child-Phone-01' },
      { headers: { Authorization: `Bearer ${token}` } }
    );
    const pairingCode = pairCodeRes.data.pairingCode;
    console.log('Pairing code:', pairingCode);

    // 4. Pair Mock Child Device
    console.log('4. Pairing mock child device...');
    const pairRes = await axios.post(`${BASE_URL}/devices/pair`, {
      pairingCode: pairingCode,
      fcmToken: 'mock-fcm-token-child'
    });
    const deviceId = pairRes.data.deviceId;
    console.log('Device paired, deviceId:', deviceId);

    // 5. Create Alert Rule (Keyword: "danger")
    console.log('5. Creating alert rule for "danger"...');
    await axios.post(`${BASE_URL}/alerts/rules`, 
      { deviceId, type: 'KEYWORD', value: 'danger' },
      { headers: { Authorization: `Bearer ${token}` } }
    );
    console.log('Alert rule created.');

    // 6. Upload Mock Telemetry (including "danger" keyword)
    console.log('6. Uploading mock telemetry from child...');
    const telemetryData = {
      deviceId: deviceId,
      usage: [
        { package: 'com.android.chrome', duration: 300000, timestamp: Date.now() }
      ],
      locations: [
        { lat: 34.0522, lng: -118.2437, timestamp: Date.now() }
      ],
      keystrokes: [
        { package: 'com.whatsapp', content: 'Hello, this is a test.', timestamp: Date.now() },
        { package: 'com.whatsapp', content: 'I am in danger!', timestamp: Date.now() }
      ]
    };
    await axios.post(`${BASE_URL}/telemetry/batch`, telemetryData);
    console.log('Telemetry uploaded.');

    // 7. Fetch Telemetry as Parent
    console.log('7. Fetching telemetry as parent...');
    const reportsRes = await axios.get(`${BASE_URL}/telemetry/${deviceId}`, {
      headers: { Authorization: `Bearer ${token}` }
    });
    console.log('Telemetry received:', JSON.stringify(reportsRes.data, null, 2));

    // 8. Fetch Alert Events
    console.log('8. Fetching alert events...');
    const eventsRes = await axios.get(`${BASE_URL}/alerts/events`, {
      headers: { Authorization: `Bearer ${token}` }
    });
    console.log('Alert events received:', JSON.stringify(eventsRes.data, null, 2));

    console.log('--- Test Completed Successfully ---');
  } catch (error: any) {
    console.error('Test Failed:', error.response?.data || error.message);
  }
}

runTest();
