import { Platform } from 'react-native';

const localHost = Platform.OS === 'android' ? '10.0.2.2' : 'localhost';
export const API_BASE_URL = (
  process.env.EXPO_PUBLIC_API_URL || `http://${localHost}:8080`
).replace(/\/+$/, '');
export const RECOMMENDATION_URL = process.env.EXPO_PUBLIC_RECOMMENDATION_URL;
