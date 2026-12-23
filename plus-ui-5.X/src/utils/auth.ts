const TokenKey = 'token';
const UserEmailKey = 'userEmail';
const UserInfoKey = 'userInfo';

export const getToken = () => localStorage.getItem(TokenKey);

export const setToken = (access_token: string) => localStorage.setItem(TokenKey, access_token);

export const removeToken = () => localStorage.removeItem(TokenKey);

export const getUserEmail = () => localStorage.getItem(UserEmailKey);

export const setUserEmail = (email: string) => localStorage.setItem(UserEmailKey, email);

export const removeUserEmail = () => localStorage.removeItem(UserEmailKey);

export const getUserInfo = () => {
  const userInfo = localStorage.getItem(UserInfoKey);
  return userInfo ? JSON.parse(userInfo) : null;
};

export const setUserInfo = (userInfo: any) => localStorage.setItem(UserInfoKey, JSON.stringify(userInfo));

export const removeUserInfo = () => localStorage.removeItem(UserInfoKey);

export const clearAuth = () => {
  removeToken();
  removeUserEmail();
  removeUserInfo();
};
