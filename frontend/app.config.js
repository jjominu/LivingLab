module.exports = ({ config }) => {
  const androidKey = process.env.GOOGLE_MAPS_ANDROID_API_KEY;
  const iosKey = process.env.GOOGLE_MAPS_IOS_API_KEY;

  if (androidKey) {
    config.android.config = { googleMaps: { apiKey: androidKey } };
  }
  if (iosKey) {
    config.ios.config = { googleMapsApiKey: iosKey };
  }
  return config;
};
