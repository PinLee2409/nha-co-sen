export const EMAIL_PATTERN = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

// BCrypt chỉ nhận tối đa 72 byte
export const isPasswordTooLong = (password) => new TextEncoder().encode(password).length > 72;
