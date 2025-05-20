import axios from '../axios';

// Type pour la réponse API
interface ApiResponse<T = any> {
  success: boolean;
  message: string;
  data?: T;
}

// Type pour les données utilisateur
export interface UserProfile {
  login: string;
  email: string;
  type: string;
  emailVerified: boolean;
}

// Récupérer le profil utilisateur
export const getUserProfile = async (userId: string): Promise<UserProfile> => {
  try {
    const response = await axios.get<ApiResponse<UserProfile>>(`/users/${userId}`);
    if (response.data.success && response.data.data) {
      return response.data.data;
    } else {
      throw new Error(response.data.message || 'Erreur lors de la récupération du profil');
    }
  } catch (error: any) {
    throw new Error(error.response?.data?.message || error.message || 'Erreur lors de la récupération du profil');
  }
};

// Mettre à jour l'email de l'utilisateur
export const updateUserEmail = async (userId: string, email: string): Promise<UserProfile> => {
  try {
    const response = await axios.put<ApiResponse<UserProfile>>(`/users/${userId}`, { email });
    if (response.data.success && response.data.data) {
      return response.data.data;
    } else {
      throw new Error(response.data.message || 'Erreur lors de la mise à jour de l\'email');
    }
  } catch (error: any) {
    throw new Error(error.response?.data?.message || error.message || 'Erreur lors de la mise à jour de l\'email');
  }
};

// Demander une réinitialisation de mot de passe
export const requestPasswordReset = async (email: string): Promise<void> => {
  try {
    const response = await axios.post<ApiResponse>('/users/reset-password', { email });
    if (!response.data.success) {
      throw new Error(response.data.message || 'Erreur lors de la demande de réinitialisation');
    }
  } catch (error: any) {
    throw new Error(error.response?.data?.message || error.message || 'Erreur lors de la demande de réinitialisation');
  }
};

// Vérifier l'OTP pour la mise à jour d'email
export const verifyEmailOtp = async (email: string, otp: string): Promise<void> => {
  try {
    const response = await axios.post<ApiResponse>('/users/verify-email', { email, otp });
    if (!response.data.success) {
      throw new Error(response.data.message || 'Code de vérification invalide');
    }
  } catch (error: any) {
    throw new Error(error.response?.data?.message || error.message || 'Erreur lors de la vérification du code');
  }
};
